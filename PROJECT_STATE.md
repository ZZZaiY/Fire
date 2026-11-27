# PROJECT_STATE

> 项目：《基于微信小程序的学生体测成绩统计与运动指导系统》
> 执行依据：`docs/开发执行书.md`（V2.4）
> 本文件由后端开发会话维护，每完成一个 Sprint 更新一次。

## 总体进度

| 项 | 状态 |
|---|---|
| 已实现接口 | **33/33** |
| 后端 Sprint | Sprint 1–7 全部已完成 |
| 后端文档（Sprint 10 文档部分） | 已完成（api-overview / 系统设计 / deploy / test-report / README） |
| 小程序端 | 学生端 #6–#15 已与真实后端（8080）联调通过；正式 AppID `wx065acc6b5109b677` 下 #1 微信登录、#2 学号绑定、#6 已实测通过；`#4/#5` 未实测 |
| 管理后台 | 已接真实后端联调完成；2026-11-21 完成一轮「以后端为主体」的契约对齐（见文末「契约对齐记录」） |

## 交付目录

```
E:\fitness-system\
├── PROJECT_STATE.md
├── sql\
│   ├── fitness_schema.sql          # 5 张表建表脚本
│   └── fitness_init_data.sql       # 初始化数据（存储过程批量插入）
├── README.md                       # 三端结构、启动方式、演示账号与主线
├── fitness-server\
│   ├── pom.xml
│   └── src\main\java\com\fitness\  # 后端源码
│       └── ..\resources\           # application.yml / 评分表 / StatMapper.xml
├── fitness-web\                    # 管理后台工程（其他会话）
├── fitness-miniprogram\            # 微信小程序工程（其他会话）
└── docs\
    ├── 开发执行书.md
    ├── api-overview.md             # 33 个接口总览
    ├── 系统设计.md                  # 架构/表/评分/缓存/防爆破/JWT
    ├── deploy.md                   # 从零部署
    └── test-report.md              # 真库验证与单元测试报告
```

## 技术栈（与执行书一致，不得替换）

- JDK 17 / Spring Boot 3.5.16 / Maven
- MyBatis-Plus 3.5.18.1（`mybatis-plus-spring-boot3-starter`）
- MySQL 8.0 / Redis 7.x（Lettuce）
- jjwt 0.12.6 / EasyExcel 3.3.2 / POI 5.2.3（排除 `poi-ooxml-schemas`）/ Jackson 2.21.8
- SpringDoc OpenAPI 2.10.0 / BCryptPasswordEncoder（仅 crypto，不引入 Security 过滤器链）
- JUnit 5 + Mockito

## Sprint 进度

| Sprint | 内容 | 接口 | 状态 |
|---|---|---|---|
| 1 | 基础设施（SQL、pom、yml、common/config） | - | 已完成 |
| 2 | 认证（#1–#6） | 6 | 已完成 |
| 3 | 评分与成绩（#7–#9、#22–#28） | 16 | 已完成 |
| 4 | 分析与方案（#10–#12） | 19 | 已完成 |
| 5 | 打卡（#13–#15、#32–#33） | 24 | 已完成 |
| 6 | 统计（#29–#31） | 27 | 已完成 |
| 7 | 教师端学生管理（#16–#21） | 33 | 已完成 |
| 10 | 文档（后端部分） | 33 | 已完成；三端联调待确认 |

## 接口实现清单（#1–#33）

| # | 方法 | 路径 | 状态 |
|---|---|---|---|
| 1 | POST | /api/auth/wx-login | 已实现 |
| 2 | POST | /api/auth/wx-bind | 已实现 |
| 3 | POST | /api/auth/admin/login | 已实现 |
| 4 | POST | /api/auth/logout | 已实现 |
| 5 | POST | /api/auth/change-password | 已实现 |
| 6 | GET | /api/auth/me | 已实现 |
| 7 | GET | /api/student/records | 已实现 |
| 8 | GET | /api/student/records/{id} | 已实现 |
| 9 | GET | /api/student/records/trend | 已实现 |
| 10 | GET | /api/student/analysis/{recordId} | 已实现 |
| 11 | GET | /api/student/plans | 已实现 |
| 12 | GET | /api/student/plans/{id} | 已实现 |
| 13 | POST | /api/student/clock | 已实现 |
| 14 | GET | /api/student/clock/records | 已实现 |
| 15 | GET | /api/student/clock/stat | 已实现 |
| 16 | GET | /api/admin/students | 已实现 |
| 17 | POST | /api/admin/students | 已实现 |
| 18 | PUT | /api/admin/students/{id} | 已实现 |
| 19 | DELETE | /api/admin/students/{id} | 已实现 |
| 20 | GET | /api/admin/students/template | 已实现 |
| 21 | POST | /api/admin/students/import | 已实现 |
| 22 | GET | /api/admin/scores | 已实现 |
| 23 | POST | /api/admin/scores | 已实现 |
| 24 | PUT | /api/admin/scores/{id} | 已实现 |
| 25 | DELETE | /api/admin/scores/{id} | 已实现 |
| 26 | GET | /api/admin/scores/template | 已实现 |
| 27 | POST | /api/admin/scores/import | 已实现 |
| 28 | GET | /api/admin/scores/export | 已实现 |
| 29 | GET | /api/admin/stat/overview | 已实现 |
| 30 | GET | /api/admin/stat/class | 已实现 |
| 31 | GET | /api/admin/stat/grade | 已实现 |
| 32 | GET | /api/admin/clock | 已实现 |
| 33 | GET | /api/admin/clock/stat | 已实现 |

## 自检记录

| Sprint | 自检项 | 结果 |
|---|---|---|
| 1 | `mvn clean compile` | 通过 |
| 1 | 依赖树：jjwt 0.12.6 / Jackson 2.21.8 / POI 5.2.3 / 无 poi-ooxml-schemas | 通过 |
| 1 | 初始化数据（MySQL 8 实跑） | 学生 30 / 成绩 60 / 方案 8 / 打卡 225 / 教师 1 |
| 2 | `mvn clean compile` | 通过 |
| 2 | BCrypt 初始密码 123456 | 已用 BCrypt.checkpw 校验通过 |
| 2 | 登录/`/me`/退出/改密/429/423 运行验证 | 真实 MySQL+Redis 通过（旧 token 401） |
| 3 | 单元测试 | 11 个全部通过（评分表 7 + 算分 4） |
| 3 | 真实链路集成脚本 20 项 | 全部 PASS（录入/重算/快照/重复拒绝/筛选/模板/导出/删除） |
| 3 | Excel 导入 | 含错误行文件：total=3、failed=1、整批不入库；无错误文件：2 条成功入库 |
| 4 | 单元测试 PlanMatchServiceTest | 4 个通过（耐力 55 → 耐力方案 priority=1、无薄弱项综合、降级综合、最多 3 条） |
| 4 | #10 体质分析（真库 recordId=58） | 6 项薄弱按 (60-score) 降序，summary 指向力量（30 分），缓存 TTL=3600s |
| 4 | #11 方案匹配 / #12 详情 | 薄弱 top3 → 力量/立定跳远/肺活量 priority 1~3；无薄弱项返回综合保持方案；越权分析返回 403 |
| 5 | 单元测试 ClockServiceTest | 4 个通过（锁拦截、唯一索引转业务错误、成功入库并释放锁、连续天数） |
| 5 | 并发 10 次打卡同方案同日 | 1 次 200 + 9 次 400，数据库仅 1 条 |
| 5 | #14/#15/#32/#33 真库验证 | 记录分页与日期筛选、统计 totalDays/continuousDays、教师按学号筛选、班级维度汇总均正常 |
| 6 | #29–#31 真库验证 | 2025-2026：30 人/30 条、均分 68.6、优秀 3/良好 8/及格 15/不及格 4；8 个班级、4 个学院；缓存 TTL=600s |
| 6 | **四档之和 = testedCount**（补充修正自检） | `levelDistribution` 3+8+15+4 = 30 = `testedCount`；`untestedCount = studentTotal - testedCount = 0`；无数据学年四档全 0、比率 0.0 |
| 6 | 成绩修改后缓存清理 | PUT 后 `fitness:stat:*` 全部清空（SCAN），下次查询重新计算 |
| 6 | 初始化数据与评分标准一致性 | 用同一评分引擎重算 60 条并回填 SQL；从零重建后 mismatches=0，分布 优秀8/良好16/及格28/不及格8 |
| 7 | `mvn test` | 19 个单元测试全部通过（4+7+4+4） |
| 7 | #16–#21 真库验证（19 项断言） | 全 PASS：分页/关键字/年级筛选、新增与学号重复拒绝、修改后成绩快照 grade/class_name 不回溯、有成绩学生删除被拒、无数据学生可删、模板下载（PK/xlsx 3747B）、导入 4 行 → 成功 2/失败 2 且错误行定位到第 3/4 行 |
| 7 | 导入后数据校正 | 清理测试数据后学生总数恢复 30，成绩 60、方案 8、打卡 225、管理员 1 |
| 10 | `mvn clean test`（Sprint 7 后复跑） | BUILD SUCCESS，19 个用例通过 |
| 10 | OpenAPI 契核 | `/v3/api-docs` operations=33，与实际接口一致 |
| 10 | 文档交付 | 完成 `docs/api-overview.md`、`docs/系统设计.md`、`docs/deploy.md`、`docs/test-report.md`、根目录 `README.md` |
| 10 | 文档与实现一致性 | 33 个接口路径/入参/返回、缓存 Key、防爆破阈值、JWT 版本号、5 张表与快照规则均按代码与真库验证结果编写；未验证项已在 test-report 第 8 节列明 |
| 10 | 三端联调 | 小程序学生端 2026-11-21 完成 #6–#15 真实联调（签发令牌方式）：成绩/趋势/分析/方案/打卡/记录全链路通过，重复打卡返回业务 400；随后正式 AppID 下 #1 登录、#2 绑定、#6 实测通过；#4/#5 未测 |
| 对齐 | 导入返回结构（执行书 6.7） | 已改为 `total/success/failed/errors[{row,studentNo,field,msg}]`；真库实测学生导入 `2/1/1`、成绩导入 `3/0/2`（整批不入库）、合法文件 `1/1/0` |
| 对齐 | #29 概览 | 新增 `gradeDistribution[{grade,count,rate}]`、`clockTotal`；真库实测 `clockTotal=225`、分布 大二8/大三8/大四14 |
| 对齐 | #29 补充修正（V2.4 用户下发） | 重命名 `studentCount`→`studentTotal`、`clockCount`→`clockTotal`；新增 `testedCount`、`untestedCount`、`levelDistribution{excellent,good,pass,fail}`；#29 比率改 0~1；真库实测 3+8+15+4=30=`testedCount`、`untestedCount=0`、空学年四档全 0 |
| 对齐 | #32 打卡列表 | 新增 `keyword`（学号/姓名模糊，与 studentNo/className AND）；真库实测 keyword=2023001 → 6 条、keyword=学生01 → 6 条、studentNo+className → 7 条 |
| 对齐 | #33 打卡统计 | 新增 `dailyTrend[{date,count}]`（近 7 天补 0）、`planDistribution[{planId,planTitle,count}]`（降序）；真库实测 7 天趋势与 8 个方案分布正常 |
| 对齐 | #23/#24 学生标识 | 新增 `studentId`，与 `studentNo` 二选一/一致校验；真库实测 studentId 录入成功、冲突 400「学号与学生ID不匹配」、都不传 400、改他人 400「不允许修改成绩所属学生」 |
| 对齐 | `mvn clean test` | BUILD SUCCESS，19 个用例通过（4+7+4+4） |

## 契约对齐记录（2026-11-21）

原则：**以设计方案为准，谁不一样改谁**；后端为主体修改，前端不迁就后端。依据：执行书第 3 章表结构、6.7 导入、第 7 章接口契约。

| 项 | 设计稿怎么写 | 原实现 | 改后 |
|---|---|---|---|
| 导入返回结构（#21/#27） | 6.7：`total/success/failed/errors[{row,studentNo,field,msg}]`，field 为数据库字段名 | `total/successCount/failCount/errors[{row,field,value,message}]`，field 为中文列名 | 按 6.7 输出；成绩导入 field 用 `student_no`/`endurance_run` 等数据库字段名，学生导入用 `student_no`/`name`/`gender`/`grade`/`class_name`/`college` |
| 学生姓名 / 教师姓名 / 微信标识 | 第 3 章表结构：`t_student.name`、`t_admin.real_name`、`t_student.openid`；第 7 章未定义 VO 字段名 | 对外 `name`、`openidBound`（未暴露 openid） | **保持不变**：姓名 `name`、绑定状态 `openidBound`；不使用 `studentName`/`openid` 作为对外字段 |
| #29 概览（第一次对齐） | 第 7 章仅路径，无字段结构 | 缺 `gradeDistribution`、`clockCount` | 新增 `gradeDistribution[{grade,count,rate}]`（按快照 grade 分组、按大一→大四排序、仅含有数据年级）、`clockTotal`（实时统计） |
| #29 概览（第二次对齐，V2.4 补充修正） | 用户补充修正：新增 `levelDistribution`；示例字段 `studentTotal/testedCount/untestedCount/passRate/excellentRate/clockTotal`，比率 0~1；四档只统计已体测学生、之和 = `testedCount`；按 `grade_level` 直接 COUNT | `studentCount/clockCount` 命名、0~100 比率、无等级分布对象 | `studentCount`→`studentTotal`、`clockCount`→`clockTotal`；新增 `testedCount`、`untestedCount`、`levelDistribution{excellent,good,pass,fail}`；#29 全部比率改 0~1（2 位小数，分母 testedCount）；四档按 `grade_level` COUNT 且按学生取最新一条去重，保证四档之和 = `testedCount`；#30/#31 保持 0~100 不动 |
| #33 打卡统计 | 第 7 章仅路径，无字段结构 | 缺 `dailyTrend`、`planDistribution` | 新增 `dailyTrend[{date,count}]`（最近 7 天升序补 0）、`planDistribution[{planId,planTitle,count}]`（降序） |
| #30/#31 | 7.4 仅定义路径，无“对象包裹”要求 | 返回数组 | **保持数组** `List<ClassStatVO>` / `List<GradeStatVO>` |
| #32 打卡列表 | 需支持关键字/姓名检索 | 仅 studentNo/className/startDate/endDate | 新增 `keyword`（学号/姓名模糊，与学号、班级条件 AND） |
| #23/#24 学生标识 | 录入需能定位学生 | 仅 `studentNo` 必填，传 studentId 报「学号不能为空」 | `studentId` 与 `studentNo` 二选一；都传必须一致；修改时不允许换学生 |
| 百分比口径 | 第 7 章未定义；V2.4 补充修正示例 0~1 | 0~100，1 位小数 | **#29 改 0~1（2 位小数）**；`#30/#31` 保持 0~100（用户要求不动），文档已标注两者不同 |

### 设计歧义（标注，不自行发挥）

1. 6.7 正文「全通过才落库，否则整体回滚」与示例 `success=98/failed=2` 矛盾：成绩导入按**整批原子**（有错 `success=0`），学生导入按**部分成功**（合法行入库）；已在 api-overview 第 8.5 节标注。
2. 6.7 返回结构未列 `warnings`，但正文要求空值跳过需提示，故保留 `warnings[]`。
3. `gradeDistribution`/`dailyTrend`/`planDistribution` 的元素结构、`gradeDistribution` 是否补零年级，设计稿未给出；当前为本契约定义值，设计稿后续补充则以设计稿为准。
4. V2.4 补充修正要求“四档只统计已体测学生、之和 = testedCount”，但表结构允许同一学生同一学年有学期 1/2 两条成绩；实现取每个学生该学年最新一条（`MAX(id)`）参与四档计数以保证等式成立，此去重规则为补充文档未明示处的契约定义值。
5. 第 7 章未定义任何 VO 字段名，故全部以第 3 章表结构命名，不臆造 `studentName` 等别名。
