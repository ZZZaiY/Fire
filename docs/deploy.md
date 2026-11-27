# 部署说明（从零部署）

> 适用对象：后端 `fitness-server` 的全新环境部署。
> 本文命令以 Windows PowerShell 为主，附 Linux 对照。示例中的密码均为占位符，禁止把真实密码提交到仓库。

## 1. 环境要求

| 组件 | 版本要求 | 说明 |
|---|---|---|
| JDK | 17 | `java -version` 确认 |
| Maven | 3.8+ | 构建与启动 |
| MySQL | 8.0 | 库名 `fitness_db`，utf8mb4 |
| Redis | 5.x / 6.x / 7.x | 本机验证使用 5.0.14，功能兼容 |
| 操作系统 | Windows / Linux | 端口默认 8080 |

检查端口占用（Windows）：

```powershell
netstat -ano | Select-String ':3306|:6379|:8080'
```

## 2. 初始化数据库

### 2.1 建表

```powershell
mysql -uroot -p < E:\fitness-system\sql\fitness_schema.sql
```

脚本会：

- 创建 `fitness_db`（utf8mb4 / InnoDB）；
- **删除并重建** 5 张表（`t_student`、`t_admin`、`t_fitness_record`、`t_action_plan`、`t_clock_record`）。

> 重复执行会清空数据，生产环境请先备份。

### 2.2 导入初始化数据

```powershell
mysql -uroot -p fitness_db < E:\fitness-system\sql\fitness_init_data.sql
```

初始化内容：

| 数据 | 数量 | 说明 |
|---|---|---|
| 教师账号 | 1 | `teacher / 123456`（BCrypt 密文入库） |
| 学生 | 30 | 学号 `2023001`~`2023030`，姓名 `学生01`~`学生30`，覆盖大一~大四、8 个班级、4 个学院 |
| 体测成绩 | 60 | 30 名学生 × 2 个学年，包含四档等级 |
| 运动方案 | 8 | 覆盖 7 个单项标签 + 综合方案 |
| 打卡记录 | 225 | 用于统计与打卡数据演示 |

初始化后可用以下 SQL 核对：

```sql
SELECT 'students', COUNT(*) FROM fitness_db.t_student
UNION ALL SELECT 'records', COUNT(*) FROM fitness_db.t_fitness_record
UNION ALL SELECT 'plans', COUNT(*) FROM fitness_db.t_action_plan
UNION ALL SELECT 'clocks', COUNT(*) FROM fitness_db.t_clock_record
UNION ALL SELECT 'admins', COUNT(*) FROM fitness_db.t_admin;
```

预期：`30 / 60 / 8 / 225 / 1`。

## 3. 准备 Redis

### 3.1 启动

```powershell
# Windows 示例（按实际安装路径调整）
E:\Redis\Redis-x64-5.0.14.1\redis-server.exe E:\Redis\Redis-x64-5.0.14.1\redis.windows.conf
```

```bash
# Linux 示例
redis-server /etc/redis/redis.conf
```

确认可用：

```powershell
redis-cli ping
# 返回 PONG
```

### 3.2 Redis `requirepass` 配置要求

生产/共享环境必须为 Redis 设置密码，避免未授权访问 Token 版本、登录计数与缓存数据。

1. 编辑 `redis.conf`（Windows 为 `redis.windows.conf`）：

```conf
requirepass 请替换为高强度密码
```

2. 重启 Redis 使配置生效。
3. 验证：

```powershell
redis-cli -a 请替换为高强度密码 ping
# 返回 PONG
```

4. 通过环境变量把同一密码注入后端（见第 4 节）：

```powershell
$env:REDIS_PASSWORD = '请替换为高强度密码'
```

说明：

- 未设置 `requirepass`（如本地开发）时，`REDIS_PASSWORD` 留空即可，默认配置就是空。
- `application.yml` 只使用 `${REDIS_PASSWORD:}` 占位，**不写入任何真实密码**。
- 密码错误时，后端启动仍可能成功（评分标准会回落 classpath），但登录、缓存、打卡会报 Redis 认证错误，需检查 `REDIS_PASSWORD`。
- 建议同时设置 `bind 127.0.0.1` 或防火墙白名单，禁止 Redis 直接暴露公网。

## 4. 配置环境变量

后端配置位于 `fitness-server/src/main/resources/application.yml`，敏感项全部走环境变量。

| 变量 | 默认值 | 是否必须 | 说明 |
|---|---|---|---|
| `DB_USERNAME` | `root` | 否 | MySQL 用户名 |
| `DB_PASSWORD` | 占位符（不可用） | **是** | MySQL 密码 |
| `JWT_SECRET` | 本地默认值 | 生产必须 | JWT 密钥，建议 ≥32 字节随机串 |
| `REDIS_HOST` | `localhost` | 否 | Redis 地址 |
| `REDIS_PORT` | `6379` | 否 | Redis 端口 |
| `REDIS_PASSWORD` | 空 | 有密码时必填 | Redis `requirepass` |
| `REDIS_DB` | `0` | 否 | Redis 库号 |
| `WX_APPID` | `your_appid` | 微信登录必须 | 小程序 AppID |
| `WX_SECRET` | `your_secret` | 微信登录必须 | 小程序 Secret |

Windows PowerShell：

```powershell
$env:DB_USERNAME = 'root'
$env:DB_PASSWORD = '你的MySQL密码'
$env:JWT_SECRET = '请替换为至少32字节的随机密钥'
$env:REDIS_HOST = 'localhost'
$env:REDIS_PORT = '6379'
$env:REDIS_PASSWORD = ''          # 有 requirepass 时填写
$env:WX_APPID = '你的小程序AppID'
$env:WX_SECRET = '你的小程序Secret'
```

Linux：

```bash
export DB_USERNAME=root
export DB_PASSWORD='你的MySQL密码'
export JWT_SECRET='请替换为至少32字节的随机密钥'
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=''
export WX_APPID='你的小程序AppID'
export WX_SECRET='你的小程序Secret'
```

> 环境变量只对当前终端会话生效；生产环境请写入 systemd、Docker Compose 或密钥管理服务，不要写入仓库文件。
> 微信登录未配置 `WX_APPID` / `WX_SECRET` 时，#1/#2 会返回明确错误，其余接口不受影响。

## 5. 启动后端

### 5.1 开发模式

```powershell
cd E:\fitness-system\fitness-server
mvn spring-boot:run
```

### 5.2 打包运行

```powershell
cd E:\fitness-system\fitness-server
mvn clean package -DskipTests
java -jar target\fitness-server-1.0.0.jar
```

Linux：

```bash
cd /opt/fitness-system/fitness-server
mvn clean package -DskipTests
java -jar target/fitness-server-1.0.0.jar
```

启动成功标志：日志出现 `Tomcat started on port 8080` 与 `Started FitnessApplication`。

## 6. 启动后验证

### 6.1 接口文档

浏览器打开：

- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`（应包含 33 个 operation）

### 6.2 教师登录

```powershell
curl.exe -X POST http://localhost:8080/api/auth/admin/login `
  -H "Content-Type: application/json" `
  -d '{\"username\":\"teacher\",\"password\":\"123456\"}'
```

预期返回 `code=200` 且 `data.token` 非空。

### 6.3 携带 Token 查询

```powershell
curl.exe http://localhost:8080/api/auth/me -H "Authorization: Bearer <上一步的token>"
```

### 6.4 数据库与缓存联动

- 登录后 Redis 出现 `fitness:token:ver:TEACHER:1`。
- 退出登录或改密后该值自增，旧 Token 再请求返回 401。
- 调用统计接口后出现 `fitness:stat:*`，TTL 600 秒；修改成绩后应被清理。

## 7. 默认账号与演示数据

| 端 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 教师（管理后台） | `teacher` | `123456` | 初始化脚本写入，BCrypt 加密 |
| 学生（小程序） | 学号 `2023001` | 无密码 | 姓名 `学生01`，通过微信绑定登录 |

> **首次部署后必须修改教师默认密码**（#5 修改密码），并更换 `JWT_SECRET`。
> 小程序 Mock 数据中的演示姓名可能为“张伟”，与后端初始化的“学生01”不同，联调时以数据库为准（**待联调确认**）。

## 8. 前端部署（边界说明）

- 管理后台：`fitness-web`，开发 `npm run dev`，构建 `npm run build`；开发环境通过 Vite 代理 `/api` 到 `http://localhost:8080`，生产环境由 Nginx 同域转发。具体以该端 README/配置为准（**待联调确认**）。
- 小程序：`fitness-miniprogram`，微信开发者工具导入目录，基础库 ≥2.9.0；`config/index.js` 中 `useMock: false` 并填写后端地址后联调。具体以该端 README 为准（**待联调确认**）。
- 后端不负责静态资源托管，三端可分别部署。

## 9. 常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| 启动报数据库连接失败 | `DB_PASSWORD` 未设置或错误 | 检查环境变量与 MySQL 端口 3306 |
| 登录返回 500 / Redis 认证失败 | `REDIS_PASSWORD` 与 `requirepass` 不一致 | 用 `redis-cli -a` 验证并同步环境变量 |
| 登录返回 423 | 账号维度连续失败 5 次 | 等待 10 分钟，或清理 `fitness:login:fail:user:teacher` |
| 登录返回 429 | IP 维度 1 分钟内失败 10 次 | 等待 1 分钟，或清理 `fitness:login:fail:ip:{ip}` |
| 所有请求 401 | Token 过期/已退出/改密/版本号不一致 | 重新登录 |
| 启动报 `WeakKeyException` | `JWT_SECRET` 过短 | 使用 ≥32 字节密钥（代码也会做 SHA-256 派生兜底） |
| 8080 端口被占用 | 已有实例在运行 | 停止旧进程或修改 `server.port` |
| Excel 导入中文乱码 | 文件非 UTF-8/xlsx | 使用系统模板重新填写 |
| 微信登录报 appid 未配置 | 未设置 `WX_APPID` / `WX_SECRET` | 配置环境变量后重启 |

## 10. 安全与运维提示

- 不外泄：`DB_PASSWORD`、`REDIS_PASSWORD`、`JWT_SECRET`、`WX_SECRET` 只通过环境变量注入；日志不输出 Token/密码/session_key。
- 首次上线：修改教师默认密码、更换 JWT 密钥、为 Redis 设置 `requirepass`、限制 3306/6379 来源。
- 备份：定期备份 `fitness_db`；Redis 仅存缓存/计数/版本号，丢失后重新登录即可恢复，不影响业务数据。
- **Spring Boot 3.5.16 的 OSS 支持已于 2026-06-30 结束**，本项目按校内内网部署设计；如需公网部署，应升级至 Spring Boot 4.x（核心业务代码不变）。
