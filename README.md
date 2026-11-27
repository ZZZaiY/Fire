# 基于微信小程序的学生体测成绩统计与运动指导系统

面向高校体育教师的体测成绩管理与学生运动指导系统。教师通过管理后台维护学生与体测成绩、批量导入导出、查看统计；学生通过微信小程序查询成绩与趋势、查看体质分析、获取运动方案并打卡。

- 后端接口：**33/33 已实现并在真实 MySQL 8 + Redis 验证**
- 开发依据：`docs/开发执行书.md`（V2.4）
- 文档索引：[接口总览](docs/api-overview.md) · [系统设计](docs/系统设计.md) · [部署说明](docs/deploy.md) · [测试报告](docs/test-report.md) · [项目状态](PROJECT_STATE.md)

## 1. 三端结构

```
E:\fitness-system\
├── fitness-server\          后端（Spring Boot 3.5.16，33 个接口）
│   ├── src\main\java\com\fitness\
│   ├── src\main\resources\  application.yml、评分标准 JSON、Mapper XML
│   └── src\test\java\       4 个单元测试类 / 19 个用例
├── fitness-web\             管理后台（Vue 3 + Vite + TS + Element Plus + ECharts）
├── fitness-miniprogram\     微信小程序（原生小程序 + ec-canvas）
├── sql\                     建表脚本 + 初始化数据脚本（含存储过程）
├── docs\                    开发执行书、接口总览、系统设计、部署、测试报告
└── PROJECT_STATE.md         项目进度与自检记录
```

三端职责与边界：

| 端 | 使用者 | 主要能力 | 状态 |
|---|---|---|---|
| `fitness-server` | 两端共用 | 认证、评分、分析、方案、打卡、统计、导入导出 | 已完成并真库验证 |
| `fitness-web` | 教师 | 登录、学生管理、成绩录入/导入导出、统计图表、打卡数据 | 由管理后台会话实现，**待联调确认** |
| `fitness-miniprogram` | 学生 | 微信登录绑定、成绩、趋势、分析、方案、打卡 | 由小程序会话实现，**待联调确认** |

## 2. 技术栈

| 层 | 技术 |
|---|---|
| 后端 | JDK 17、Spring Boot 3.5.16、MyBatis-Plus 3.5.18.1、MySQL 8、Redis、jjwt 0.12.6、EasyExcel 3.3.2 + POI 5.2.3、Jackson 2.21.8、SpringDoc 2.10.0 |
| 管理后台 | Vue 3、Vite 6、TypeScript、Element Plus、ECharts、Pinia、Vue Router、Axios |
| 小程序 | 原生微信小程序、基础库 ≥2.9.0、ec-canvas（ECharts 5.3.3） |
| 数据 | 5 张表：学生、教师、体测成绩（含快照）、运动方案、打卡记录 |

> Spring Boot 3.5.16 的公网 OSS 支持已于 **2026-06-30** 结束；本项目按校内内网部署设计，公网部署需升级至 4.x。详见 [系统设计](docs/系统设计.md)。

## 3. 快速启动

### 3.1 初始化数据库

```powershell
mysql -uroot -p < E:\fitness-system\sql\fitness_schema.sql
mysql -uroot -p fitness_db < E:\fitness-system\sql\fitness_init_data.sql
```

导入后：学生 30、成绩 60、方案 8、打卡 225、教师 1。

### 3.2 启动后端

```powershell
cd E:\fitness-system\fitness-server
$env:DB_PASSWORD = '你的MySQL密码'
$env:JWT_SECRET = '至少32字节的随机密钥'
$env:REDIS_PASSWORD = ''        # Redis 设置了 requirepass 时填写
$env:WX_APPID = '你的小程序AppID'    # 仅微信登录需要
$env:WX_SECRET = '你的小程序Secret'
mvn spring-boot:run
```

- 服务地址：`http://localhost:8080`
- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI：`http://localhost:8080/v3/api-docs`
- 打包运行：`mvn clean package -DskipTests` 后执行 `java -jar target\fitness-server-1.0.0.jar`
- 完整环境变量、Redis `requirepass`、Linux 部署与排错见 [deploy.md](docs/deploy.md)

### 3.3 启动管理后台

```powershell
cd E:\fitness-system\fitness-web
npm install
npm run dev
```

开发环境 `/api` 由 Vite 代理到 `http://localhost:8080`（见 `.env.development`）；生产构建 `npm run build`。页面清单与路由以该端实现为准（**待联调确认**）。

### 3.4 运行微信小程序

1. 微信开发者工具 → 导入项目 → 目录选择 `E:\fitness-system\fitness-miniprogram`。
2. 基础库选择 2.9.0 及以上。
3. `config/index.js` 默认 `useMock: true`，无后端也可浏览全部页面。
4. 与真实后端联调时：关闭 Mock，并把接口地址指向本机后端（字段以该文件为准）。
5. 真实微信登录需在后端配置 `WX_APPID` / `WX_SECRET`，并在 `project.config.json` 填入可用 AppID。

## 4. 演示账号

| 端 | 账号 | 密码 | 说明 |
|---|---|---|---|
| 管理后台 | `teacher` | `123456` | 初始化学工账号，登录后建议立即修改 |
| 微信小程序 | 学号 `2023001` | 无密码 | 姓名 `学生01`，通过微信一键登录 + 学号姓名绑定 |

学生数据范围：学号 `2023001`~`2023030`，姓名 `学生01`~`学生30`，覆盖大一~大四、8 个班级、4 个学院。

> 小程序端 Mock 数据中的演示姓名为“张伟”，与后端初始化的“学生01”不同；接真实后端时以数据库为准（**待联调确认**）。

## 5. 演示主线

### 5.1 教师端

1. 登录管理后台（`teacher / 123456`）。
2. 学生管理：查看/新增/修改学生，下载模板并导入学生 Excel。
3. 成绩管理：录入或导入体测成绩，查看自动计算的 7 项得分、总分与等级；导出成绩。
4. 数据统计：查看全校概览、班级统计、年级统计（按录入时的年级/班级快照统计）。
5. 打卡管理：查看学生打卡记录与打卡统计。

### 5.2 学生端

1. 微信登录 → 学号 `2023001` + 姓名 `学生01` 绑定。
2. 查看成绩列表、成绩详情与趋势图。
3. 查看体质分析（7 项雷达与薄弱项建议）。
4. 获取运动方案并查看周计划。
5. 完成运动打卡，查看打卡记录与连续天数。

### 5.3 接口演示（可选）

```powershell
# 教师登录
curl.exe -X POST http://localhost:8080/api/auth/admin/login -H "Content-Type: application/json" -d '{\"username\":\"teacher\",\"password\":\"123456\"}'
```

其余 32 个接口的方法、路径、入参与返回结构见 [api-overview.md](docs/api-overview.md)。

## 6. 已验证内容

- 单元测试：`mvn clean test`，4 个测试类 / 19 个用例全部通过。
- 真库接口：33 个接口在 MySQL 8 + Redis 上完成链路验证，包括登录/退出/改密的 Token 失效、IP 与账号双维度防爆破、成绩重算与快照稳定、导入错误行、并发打卡幂等、统计缓存清理。
- 详细断言、数据量与未覆盖项见 [test-report.md](docs/test-report.md)。

## 7. 注意事项

- 仓库内不保存真实密码：数据库密码走 `DB_PASSWORD`，Redis 密码走 `REDIS_PASSWORD`，JWT 密钥走 `JWT_SECRET`。
- 首次部署后请修改默认教师密码、更换 JWT 密钥，并为 Redis 配置 `requirepass`。
- 管理后台与小程序的页面细节、联调地址、Mock 切换由各自会话负责，本文未描述其内部实现；涉及字段或路径不一致时，以 `docs/api-overview.md` 和后端实际响应为准。
