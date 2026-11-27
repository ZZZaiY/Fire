# 接口总览（后端 33 个接口）

> 对应执行书第 7 章，编号 #1–#33，按分组逐行实现，未增删、未合并。
> 全部接口已由后端在真实 MySQL 8 + Redis 环境验证（详见 `test-report.md`）。
> 在线文档：启动后端后访问 `http://localhost:8080/swagger-ui.html`，OpenAPI JSON 为 `/v3/api-docs`。

## 0. 通用约定

- Base URL：`http://localhost:8080`（端口由 `server.port` 决定）
- 认证：除 #1、#2、#3 外，其余接口均需请求头 `Authorization: Bearer <token>`（也兼容 `token` 头）
- 请求/响应编码：UTF-8；JSON 请求头 `Content-Type: application/json`
- 统一响应体：

```json
{ "code": 200, "msg": "成功", "data": {} }
```

- 分页响应 `data` 结构：

```json
{ "total": 60, "list": [], "pageNum": 1, "pageSize": 10 }
```

- 业务码与 HTTP 状态：

| code | 含义 | HTTP 状态 |
|---|---|---|
| 200 | 成功 | 200 |
| 400 | 参数/业务校验失败（含唯一键冲突） | **200**（业务码区分） |
| 401 | 未登录、Token 失效、版本号过期 | 401 |
| 403 | 角色无权限 / 越权访问他人数据 | 403 |
| 404 | 资源不存在 | 404 |
| 423 | 账号维度登录锁定 | 423 |
| 429 | IP 维度请求过于频繁 | 429 |
| 500 | 服务器内部错误 | 200 |

- 角色：`STUDENT`（学生端，`/api/student/**`）、`TEACHER`（教师端，`/api/admin/**`）。跨角色访问由 `JwtInterceptor` + `@RequireRole` 拦截。

---

## 1. 认证 `/api/auth`（#1–#6）

### #1 微信小程序登录
- `POST /api/auth/wx-login`
- 入参：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| code | string | 是 | `wx.login` 返回的临时 code |

- 返回 `LoginVO`：`token`、`tokenType`（Bearer）、`expiresIn`（毫秒，默认 7 天）、`userId`、`role`、`name`、`studentNo`、`avatar`、`grade`、`className`、`needBind`
- 说明：后端调用微信 `jscode2session` 换 openid（需配置 `WX_APPID` / `WX_SECRET`）。openid 未绑定学生时**不签发 Token**，返回 `needBind=true`；已绑定且 `status=1` 时签发 Token。
- 主要错误：微信配置缺失/换取失败 → 400；学生已停用 → 403。

### #2 学生绑定（直接绑定）
- `POST /api/auth/wx-bind`
- 入参：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| code | string | 是 | `wx.login` 返回的临时 code |
| studentNo | string | 是 | 学号 |
| name | string | 是 | 姓名 |

- 返回 `LoginVO`（同 #1，绑定成功即签发 Token）
- 规则：学号 + 姓名必须同时匹配；该微信已绑定则直接登录；学号已被其他 openid 占用时拒绝；无审核状态机。
- 主要错误：学号与姓名不匹配 → 400；账号停用 → 403；学号已被绑定 → 400。

### #3 教师登录
- `POST /api/auth/admin/login`
- 入参：`username`（必填）、`password`（必填）
- 返回 `LoginVO`（`role=TEACHER`）
- 防爆破（Redis 计数，失败同时计入 IP 与账号两个维度）：
  - IP：`fitness:login:fail:ip:{ip}`，1 分钟窗口，失败达到 10 次后**下一次请求**返回 429
  - 账号：`fitness:login:fail:user:{username}`，10 分钟窗口，失败达到 5 次后**下一次请求**返回 423
  - 登录成功只清除账号维度计数；IP 计数保留至自然过期
- 主要错误：用户名或密码错误 → 400；账号停用 → 403；锁定 → 423；频繁 → 429。

### #4 退出登录
- `POST /api/auth/logout`
- 认证：任意已登录角色；无请求体
- 行为：对应 `fitness:token:ver:{role}:{id}` 自增，当前及更早 Token 立即失效（再用返回 401）
- 返回：`data: null`

### #5 修改密码
- `POST /api/auth/change-password`
- 入参：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| oldPassword | string | 是 | 旧密码 |
| newPassword | string | 是 | 6~20 位 |

- 权限：**仅教师账号**（学生无密码，走微信绑定）
- 行为：BCrypt 校验旧密码 → 更新密文 → Token 版本号自增（旧 Token 全部失效）
- 主要错误：旧密码错误 → 400；非教师 → 403。

### #6 当前登录用户信息
- `GET /api/auth/me`
- 返回 `UserInfoVO`：`userId`、`role`、`name`、`username`、`studentNo`、`gender`、`grade`、`className`、`college`、`avatar`、`phone`、`status`
- 说明：教师返回 `realName/username/phone`；学生返回学号、年级、班级、学院、头像等。

---

## 2. 学生端 `/api/student`（#7–#15，均需 `STUDENT`）

### #7 我的成绩列表
- `GET /api/student/records`
- Query：`schoolYear`（可选，如 `2025-2026`）、`semester`（可选 1/2）、`pageNum`（默认 1）、`pageSize`（默认 10，1~100）
- 返回：`PageResult<FitnessRecordVO>`，仅当前学生数据

`FitnessRecordVO` 主要字段：`id`、`studentId`、`studentNo`、`name`、`schoolYear`、`semester`、`testDate`、`grade`（快照）、`className`（快照）、`college`（快照）、`gender`、`height`、`weight`、`bmi`、`bmiScore`、`vitalCapacity`、`vitalScore`、`run50m`、`run50Score`、`standingJump`、`jumpScore`、`sitReach`、`sitReachScore`、`strengthValue`、`strengthScore`、`enduranceRun`、`enduranceSeconds`、`enduranceScore`、`totalScore`、`gradeLevel`、`createTime`

### #8 成绩详情
- `GET /api/student/records/{id}`
- 返回：`FitnessRecordVO`
- 越权：记录不属于当前学生 → 403；记录不存在 → 404

### #9 成绩趋势
- `GET /api/student/records/trend`
- 返回：`List<TrendVO>`，按学年、学期升序；字段 `id`、`schoolYear`、`semester`、`testDate`、`totalScore`、`gradeLevel`

### #10 体质分析
- `GET /api/student/analysis/{recordId}`
- 返回 `AnalysisVO`：
  - `recordId`、`studentNo`、`schoolYear`、`semester`、`totalScore`、`gradeLevel`
  - `items`：7 项固定顺序（BMI、肺活量、50 米、坐位体前屈、立定跳远、力量、耐力），每项 `key/name/score/level/weak/improve`
  - `weakItems`：单项 <60，按 `(60-score)` 降序
  - `improveItems`：60~70 的待提升项
  - `suggestions`：文字建议；`summary`：总结
- 缓存：`fitness:analysis:{recordId}`，TTL 60 分钟；成绩修改/删除时主动清理
- 越权：非本人记录 → 403

### #11 匹配运动方案
- `GET /api/student/plans`
- Query：`recordId`（可选；为空时取该学生最新一条成绩）
- 返回：`List<PlanVO>`（最多 3 条），字段 `id`、`title`、`targetTag`、`gender`、`minScore`、`maxScore`、`intensity`、`durationMin`、`tips`、`priority`、`reason`、`fallback`
- 规则：按薄弱项（<60）从低到高匹配方案，`priority` 1~3；无薄弱项或无标签匹配时降级返回「综合」方案（`fallback=true`）

### #12 运动方案详情
- `GET /api/student/plans/{id}`
- 返回 `PlanDetailVO`：在 `PlanVO` 基础上增加 `weeklyPlan`（周计划 JSON，按周一~周日组织，含每日任务项）
- 错误：方案不存在 → 404

### #13 运动打卡
- `POST /api/student/clock`
- 入参：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| planId | long | 是 | 运动方案 ID |
| clockDate | date | 否 | 默认今天，不能晚于今天 |
| duration | int | 否 | 运动时长（分钟），1~300 |
| feeling | int | 否 | 感受：1 轻松 2 适中 3 吃力 |
| content | string | 否 | ≤255 字 |

- 返回 `ClockRecordVO`：`id`、`planId`、`planTitle`、`clockDate`、`duration`、`feeling`、`content`、`createTime`
- 幂等：Redis `fitness:lock:clock:{studentId}:{planId}:{date}` SETNX（TTL 10 秒）+ 数据库唯一索引 `uk_student_plan_date` 兜底；同方案同日重复提交返回 400

### #14 打卡记录
- `GET /api/student/clock/records`
- Query：`startDate`、`endDate`（`yyyy-MM-dd`，可选）、`pageNum`、`pageSize`
- 返回：`PageResult<ClockRecordVO>`，按打卡日期倒序

### #15 打卡统计
- `GET /api/student/clock/stat`
- 返回 `ClockStatVO`：`totalDays`（按日期去重）、`totalCount`、`totalDuration`、`weekCount`、`monthCount`、`continuousDays`（今天未打卡则从昨天向前算）、`lastClockDate`

---

## 3. 教师端-学生管理 `/api/admin/students`（#16–#21，均需 `TEACHER`）

### #16 学生列表
- `GET /api/admin/students`
- Query：`keyword`（学号/姓名模糊）、`className`、`grade`、`pageNum`、`pageSize`（1~100）
- 返回：`PageResult<StudentVO>`；`StudentVO` 字段：`id`、`studentNo`、`name`、`gender`、`grade`、`className`、`college`、`status`、`openidBound`、`createTime`（不返回 openid 原值）

### #17 新增学生
- `POST /api/admin/students`
- 入参 `StudentDTO`：

| 字段 | 规则 |
|---|---|
| studentNo | 4~20 位字母或数字，唯一 |
| name | 2~20 字 |
| gender | 1 男 / 2 女 |
| grade | 大一/大二/大三/大四 |
| className | 非空，≤50 字 |
| college | 非空，≤50 字 |
| status | 0 停用 / 1 正常，默认 1 |

- 返回：`StudentVO`；学号重复 → 400

### #18 修改学生
- `PUT /api/admin/students/{id}`
- 入参同 #17
- 返回：`StudentVO`
- **硬约束**：只更新 `t_student`，**不回溯更新**历史成绩的 `grade/class_name/college` 快照
- 错误：学生不存在 → 404；学号被其他学生占用 → 400

### #19 删除学生
- `DELETE /api/admin/students/{id}`
- 返回：`data: null`
- 规则：存在体测成绩 → 400（提示先删除成绩）；存在打卡记录 → 400；无关联数据物理删除
- 错误：学生不存在 → 404

### #20 下载学生导入模板
- `GET /api/admin/students/template`
- 返回：xlsx 文件流（6 列：学号、姓名、性别（男/女）、年级（大一~大四）、班级、学院，含 1 行示例）
- 响应头：`Content-Disposition: attachment; filename*=UTF-8''...`

### #21 Excel 导入学生
- `POST /api/admin/students/import`
- 请求：`multipart/form-data`，字段名 `file`（xlsx）
- 返回 `ImportResultVO`（结构与执行书 6.7 对齐）：
  - `total`：数据行数（不含表头）
  - `success`：成功行数
  - `failed`：失败行数（等于 `errors` 条数）
  - `errors[]`：错误项字段 `row`（Excel 物理行号，含表头）、`studentNo`、`field`（**数据库字段名**，如 `student_no`/`name`/`gender`/`grade`/`class_name`/`college`）、`msg`（中文提示）
  - `warnings[]`：提示信息（执行书 6.7 未在返回结构中列出，为“空值跳过计分需提示”保留）
- 规则：逐行校验，**错误行收集后继续解析**；合法行正常入库（部分成功）；学号在文件内重复或库中已存在均记错误行
- 主要错误：文件为空 → 400；非模板格式解析失败 → 400

---

## 4. 教师端-成绩管理 `/api/admin/scores`（#22–#28，均需 `TEACHER`）

### #22 成绩列表
- `GET /api/admin/scores`
- Query：`pageNum`、`pageSize`（1~100）、`schoolYear`、`semester`、`className`、`grade`、`gradeLevel`、`studentNo`、`keyword`（姓名/学号模糊）
- 返回：`PageResult<FitnessRecordVO>`

### #23 录入成绩
- `POST /api/admin/scores`
- 入参 `ScoreSaveDTO`：

| 字段 | 规则 |
|---|---|
| studentId | 与 studentNo 二选一；二者都传时必须指向同一学生，否则 400 |
| studentNo | 与 studentId 二选一；二者都传时必须指向同一学生，否则 400 |
| schoolYear | `^\d{4}-\d{4}$`，如 `2025-2026` |
| semester | 1 / 2 |
| testDate | 日期，默认今天 |
| height | 100~250 cm |
| weight | 25~200 kg |
| vitalCapacity | 500~9999 ml |
| run50m | 5~20 秒 |
| standingJump | 30~400 cm |
| sitReach | -30~40 cm |
| strengthValue | 0~100（男引体向上 / 女仰卧起坐） |
| enduranceRun | `^\d{1,2}:\d{2}$`，分钟≤30、秒≤59 |

- 行为：服务端按配置化评分表重算 7 项得分、总分（1 位小数）、等级；从学生表写入 `grade/class_name/college` 快照；同一学生同一学年学期唯一（重复 → 400）
- 学生解析：`studentId` / `studentNo` 至少传一个；都传必须一致；都不传 → 400「学号和学生ID不能同时为空」
- 返回：`FitnessRecordVO`
- 副作用：清理 `fitness:stat:*` 统计缓存

### #24 修改成绩
- `PUT /api/admin/scores/{id}`
- 入参同 #23；重新计算分数与等级
- 学生解析：`studentId` / `studentNo` 可省略（省略时沿用该成绩原学生）；传了但与成绩所属学生不一致 → 400「不允许修改成绩所属学生」
- **快照字段不变**（仍为首次录入时的年级/班级/学院）
- 返回：`FitnessRecordVO`；清理记录分析缓存与统计缓存

### #25 删除成绩
- `DELETE /api/admin/scores/{id}`
- 返回：`data: null`；清理分析缓存与统计缓存；不存在 → 404

### #26 下载成绩导入模板
- `GET /api/admin/scores/template`
- 返回：xlsx 文件流（13 列：学号、姓名、学年、学期、测试日期、身高、体重、肺活量、50 米跑、立定跳远、坐位体前屈、力量、耐力跑）

### #27 Excel 导入成绩
- `POST /api/admin/scores/import`
- 请求：`multipart/form-data`，字段名 `file`
- 返回：`ImportResultVO`（`total`/`success`/`failed`/`errors[]`/`warnings[]`，字段定义见 #21）
- 规则：
  - 错误行收集后继续解析；耐力跑格式 `mm:ss` 且分钟≤30、秒≤59
  - **存在任一错误行时整批不入库**（`success=0`，`failed` 为错误行数），返回全部错误明细
  - 全部合法时批量入库，`success=数据行数`、`failed=0`
  - 错误项 `field` 为数据库字段名：`student_no`/`name`/`school_year`/`semester`/`test_date`/`height`/`weight`/`vital_capacity`/`run_50m`/`standing_jump`/`sit_reach`/`strength_value`/`endurance_run`
  - 空值可选项目跳过计分，并通过 `warnings` 提示
- 说明：学生导入为「合法行入库」的部分成功策略；成绩导入为「整批原子」策略，两者按执行书要求实现，行为不同。

### #28 导出成绩
- `GET /api/admin/scores/export`
- Query 同 #22（分页参数不影响导出范围，按筛选条件全量导出）
- 返回：xlsx 文件流

---

## 5. 教师端-统计 `/api/admin/stat`（#29–#31，均需 `TEACHER`）

三个接口均按**成绩快照字段**统计，不使用学生表当前班级/年级。

### #29 全校概览
- `GET /api/admin/stat/overview?schoolYear=2025-2026`
- `schoolYear` 可省略，默认最新学年
- 返回 `OverviewVO`（**V2.4 执行书补充修正后的契约**，33 个端点不变）：

| 字段 | 说明 |
|---|---|
| schoolYear | 学年 |
| studentTotal | 学生总数（`t_student` 全量） |
| testedCount | 已体测学生数（该学年有成绩的不同 `student_id` 数） |
| untestedCount | 未体测学生数 = `studentTotal - testedCount` |
| recordCount | 该学年成绩记录数 |
| classCount / collegeCount | 该学年成绩快照中的班级数 / 学院数 |
| avgScore / maxScore / minScore | 该学年总分平均 / 最高 / 最低 |
| excellentCount / goodCount / passCount / failCount | 四档人数（按成绩记录统计，附加字段） |
| excellentRate / goodRate / passRate / failRate | **0~1 小数，保留 2 位**，分母为 `testedCount` |
| levelDistribution | `{excellent, good, pass, fail}`，四档人数，**之和 = testedCount** |
| gradeDistribution | `[{grade, count, rate}]`，年级分布；`rate` 为 0~1 小数 |
| clockTotal | 全部打卡记录数（实时查询，不使用缓存值） |

- `levelDistribution` 口径：按 `t_fitness_record.grade_level` **直接 COUNT，不重算**；只统计已体测学生；同一学生同一学年多条成绩时取最新一条（`MAX(id)`）去重；无数据时四档全 0。
- 比率口径：`excellentRate = excellent/testedCount`；`passRate = (excellent+good+pass)/testedCount`（及格及以上）；`failRate = fail/testedCount`。
- `gradeDistribution` 项：`grade`、`count`（该年级成绩条数）、`rate`（占 `testedCount` 的比例，0~1）；仅返回实际有成绩数据的年级，按 大一→大二→大三→大四 排序。
- 缓存：`fitness:stat:overview:{year}`，TTL 10 分钟（旧缓存缺 `levelDistribution` 时视为未命中重算）
- 说明：
  - `levelDistribution`、`studentTotal`、`testedCount`、`untestedCount`、`clockTotal` 及 0~1 比率口径来自**用户下发的 V2.4 执行书补充修正**，非原执行书第 7 章内容；
  - `gradeDistribution` 仍保留（元素结构为本次契约定义值），Dashboard 等级饼图应使用 `levelDistribution`；
  - `#30/#31` 保持 0~100 百分比口径不变，与 #29 不同，前端注意区分。

### #30 班级统计
- `GET /api/admin/stat/class?schoolYear=2025-2026`
- 返回：`List<ClassStatVO>`，按快照 `class_name`（含 `college`）分组；字段：`className`、`college`、`studentCount`、`recordCount`、`avgScore`、`maxScore`、`minScore`、四档人数与比率
- 缓存：`fitness:stat:class:{year}:ALL`

### #31 年级统计
- `GET /api/admin/stat/grade?schoolYear=2025-2026`
- 返回：`List<GradeStatVO>`，按快照 `grade` 分组；字段：`grade`、`studentCount`、`recordCount`、`avgScore`、`maxScore`、`minScore`、四档人数与比率
- 缓存：`fitness:stat:grade:{year}:ALL`

---

## 6. 教师端-打卡 `/api/admin/clock`（#32–#33，均需 `TEACHER`）

### #32 打卡记录
- `GET /api/admin/clock`
- Query：`keyword`（学号/姓名模糊）、`studentNo`、`className`、`startDate`、`endDate`（`yyyy-MM-dd`）、`pageNum`、`pageSize`（1~100）；`keyword` 与 `studentNo`/`className` 为 AND 关系
- 返回：`PageResult<AdminClockVO>`，字段在 `ClockRecordVO` 基础上增加 `studentId`、`studentNo`、`name`、`className`（取自学生当前班级）

### #33 打卡统计
- `GET /api/admin/clock/stat`
- 返回 `AdminClockStatVO`：`totalRecords`、`studentCount`、`totalDuration`、`avgDuration`（1 位小数）、`todayRecords`、`classStats[]`、`dailyTrend[]`、`planDistribution[]`
- `classStats` 项 `ClassClockStatVO`：`className`、`clockCount`、`studentCount`、`totalDuration`，按打卡次数降序
- `dailyTrend` 项 `DailyTrendVO`：`date`（`yyyy-MM-dd`）、`count`；固定返回最近 7 天（含今天，升序），无记录补 0
- `planDistribution` 项 `PlanDistributionVO`：`planId`、`planTitle`、`count`，按打卡次数降序
- 说明：执行书第 7 章未给出 `dailyTrend`/`planDistribution` 的元素结构，以上结构为本次契约定义值

---

## 7. 计数核验

认证 6 + 学生端 9 + 学生管理 6 + 成绩管理 7 + 统计 3 + 打卡 2 = **33**。
代码实现与 OpenAPI 文档 `operations=33` 一致。

---

## 8. 契约对齐说明（前端对齐必读）

本节记录本次「以后端为主体、以设计方案为准」契约对齐后的确定口径，两个前端按此对齐。

### 8.1 已确认与设计稿一致的命名

| 场景 | 字段 | 依据 |
|---|---|---|
| 学生姓名 | `name` | 第 3 章 `t_student.name` |
| 教师姓名 | `realName` | 第 3 章 `t_admin.real_name` |
| 微信绑定状态 | `openidBound`（布尔） | 第 3 章 `t_student.openid` 不对外暴露原值，仅暴露是否已绑定 |

第 7 章未定义任何 VO 字段名，因此以上命名以第 3 章表结构为准，**不使用** `studentName`/`openid` 作为对外字段名。

### 8.2 统计接口结构

- #29 概览为**对象**（`OverviewVO`），字段见上文表格；包含 `studentTotal`、`testedCount`、`untestedCount`、`levelDistribution`、`gradeDistribution[]`、`clockTotal` 等。
- #30 班级统计、#31 年级统计返回**数组**（`List<ClassStatVO>`、`List<GradeStatVO>`），不包对象；第 7.4 仅定义路径，无对象包裹要求。
- #33 打卡统计为**对象**（`AdminClockStatVO`），新增 `dailyTrend[]`、`planDistribution[]`。

### 8.3 百分比口径（#29 与 #30/#31 不同，前端注意）

- **#29 `overview`**：`excellentRate/goodRate/passRate/failRate` 与 `gradeDistribution[].rate` 均为 **0~1 小数**（保留 2 位，如 `0.75` 表示 75%）。依据：用户下发的 V2.4 执行书补充修正示例 `passRate: 0.75`、`excellentRate: 0.18`。
- **#30 `class` / #31 `grade`**：`*Rate` 保持 **0~100 百分数**、1 位小数不变（本次要求“#30/#31 保持现状不动”）。
- 原 #29 的 0~100 口径已废弃，不存在第二套同义字段。

### 8.4 导入返回结构

两个导入接口（#21、#27）统一返回：

```json
{
  "total": 3,
  "success": 1,
  "failed": 2,
  "errors": [
    { "row": 3, "studentNo": "2023002", "field": "endurance_run", "msg": "格式应为 mm:ss，且分钟≤30、秒≤59" }
  ],
  "warnings": []
}
```

`row` 为 Excel 物理行号（表头为第 1 行）；`field` 为数据库字段名；`msg` 为中文提示。

### 8.5 设计稿歧义标注（不自行发挥，按以下取舍实现）

1. 执行书 6.7 正文写“全通过才落库，否则整体回滚”，但示例给出 `success=98 / failed=2`，二者矛盾。当前实现：**成绩导入整批原子**（有错误则 `success=0`）；**学生导入部分成功**（合法行入库、错误行返回）。
2. 执行书 6.7 的返回结构未包含 `warnings`，但正文要求“空值跳过计分需提示”，故保留 `warnings[]`。
3. 第 7 章未给出 `gradeDistribution`/`clockTotal`/`dailyTrend`/`planDistribution` 的元素结构、`gradeDistribution` 是否补零年级；`clockTotal`、`studentTotal`、`testedCount`、`untestedCount`、`levelDistribution` 及 #29 的 0~1 比率口径来自用户下发的 V2.4 执行书补充修正。以上按本契约实现，若正式设计稿后续补充，以设计稿为准再调整。
4. 补充修正要求“四档只统计已体测学生、之和 = testedCount”，但同一学生同一学年在表结构上允许学期 1/2 两条成绩；实现取每个学生该学年最新一条（`MAX(id)`）参与四档计数，保证等式成立。此去重规则为补充文档未明示处的契约定义值。
