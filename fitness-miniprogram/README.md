# 学生体测成绩统计与运动指导系统 · 微信小程序端

原生微信小程序（未使用 uni-app / Taro），基础库最低 2.9.0。

## 1. 快速开始

1. 微信开发者工具 → 导入项目，目录选择 `E:\fitness-system\fitness-miniprogram`。
2. AppID 可先用测试号或游客模式；正式联调时替换 `project.config.json` 中的 `appid`。
3. 基础库选择 **2.9.0 及以上**（`project.config.json` 已设置为 2.9.0）。
4. 直接编译即可运行：`config/index.js` 默认 `useMock: true`，**没有后端也能浏览全部页面并完成打卡**。
5. 演示账号：学号 `2023001`，姓名 `张伟`。
6. 操作路径：微信一键登录 → 绑定学号姓名 → 首页 / 成绩 / 方案 / 我的。

## 2. 目录结构

```
fitness-miniprogram/
├── app.js / app.json / app.wxss      全局入口与设计规范
├── config/index.js                   接口地址 + Mock 开关（唯一需要改的配置）
├── package.json                      echarts / echarts-for-weixin 依赖声明
├── project.config.json               开发者工具项目配置（libVersion 2.9.0）
├── components/ec-canvas/             图表组件（含 echarts.js 5.3.3）
├── utils/
│   ├── request.js                    请求封装：JWT、401 跳登录、错误提示
│   ├── api.js                        第 7 章学生端接口（#1、#2、#4–#15）
│   ├── auth.js                       Token / 学生信息本地存储
│   ├── normalize.js                  后端字段 → 页面结构归一化
│   ├── const.js                      体测七项、等级、标签等常量
│   ├── format.js                     日期 / 学期 / 时长格式化
│   └── mock/                         开发期 Mock 数据与路由
└── pages/
    ├── login/                        登录 + 学号姓名绑定
    ├── index/                        首页
    ├── records/list/                 成绩列表（tab）
    ├── records/detail/               成绩详情
    ├── records/trend/                成绩趋势（echarts 折线）
    ├── analysis/                     体质分析（echarts 雷达）
    ├── plans/list/                   方案列表（tab）
    ├── plans/detail/                 方案详情
    ├── clock/clock                   运动打卡
    ├── clock/records                 打卡记录
    └── mine/                         我的（tab）
```

## 3. echarts-for-weixin（ec-canvas）集成说明

按执行书 1.3 的四步执行：

1. **package.json**：已声明 `echarts` 与 `echarts-for-weixin` 依赖。
2. **ec-canvas 目录**：已内置官方 `ec-canvas` 组件到 `components/ec-canvas/`，包含 `ec-canvas.js`、`wx-canvas.js`、`echarts.js`（echarts 5.3.3），可直接运行。
3. **页面注册组件**：
   - `pages/records/trend/trend.json`、`pages/analysis/analysis.json` 中
     `"ec-canvas": "/components/ec-canvas/ec-canvas"`；
   - wxml 使用 `<ec-canvas id="xxx" canvas-id="xxx" ec="{{ec}}"></ec-canvas>`；
   - js 中 `ec: { lazyLoad: true }`，`onReady` 后通过 `selectComponent(...).init(callback)` 初始化。
4. **构建 npm（说明）**：
   - 当前内置的 `ec-canvas` 自带 echarts 包，**无需构建 npm 即可运行**，导入开发者工具后可直接编译。
   - 如团队要求统一走 npm：`npm install` → 开发者工具菜单「工具 → 构建 npm」→ 生成 `miniprogram_npm`。注意 npm 上的 `echarts-for-weixin@1.x` 是另一个组件封装（`miniprogram_dist/index`），与本项目使用的官方 `ec-canvas` 目录结构不同，二者选其一，不要混用。
   - 建议保持现状（内置 ec-canvas），避免重复打包 echarts。

## 4. 后端联调

修改 `config/index.js`：

```js
module.exports = {
  useMock: false,                    // 关闭 Mock
  baseUrl: 'http://192.168.x.x:8080', // 后端地址，不要以 / 结尾
  ...
};
```

- 开发者工具需勾选「不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书」。
- 请求头自动携带 `Authorization: Bearer <token>`。
- 统一按 `{ code, msg, data }` 解包：`code` 为 `0 / 200` 视为成功；HTTP 401 或 `code = 401` 时清除本地 Token 并 `reLaunch` 到登录页。
- 若后端字段命名与执行书略有差异，只需改 `utils/normalize.js` 中的别名列表，页面无需改动。

## 5. 已接入接口（执行书第 7 章，学生端）

| # | 方法 | 路径 | 使用页面 |
| --- | --- | --- | --- |
| 1 | POST | `/api/auth/wx-login` | 登录 |
| 2 | POST | `/api/auth/wx-bind` | 登录（学号姓名绑定） |
| 4 | POST | `/api/auth/logout` | 我的 |
| 5 | POST | `/api/auth/change-password` | 我的 |
| 6 | GET | `/api/auth/me` | 首页、我的 |
| 7 | GET | `/api/student/records?pageNum=&pageSize=` | 成绩列表、首页 |
| 8 | GET | `/api/student/records/{id}` | 成绩详情 |
| 9 | GET | `/api/student/records/trend` | 成绩趋势 |
| 10 | GET | `/api/student/analysis/{recordId}` | 体质分析 |
| 11 | GET | `/api/student/plans` | 方案列表、打卡 |
| 12 | GET | `/api/student/plans/{id}` | 方案详情 |
| 13 | POST | `/api/student/clock` | 运动打卡 |
| 14 | GET | `/api/student/clock/records?pageNum=&pageSize=` | 打卡记录 |
| 15 | GET | `/api/student/clock/stat` | 首页、打卡记录、我的 |

请求体（#2 / #13）：

```json
// wx-bind
{ "code": "wx.login 返回的 code", "studentNo": "2023001", "name": "张伟" }

// clock
{ "planId": 1, "duration": 30, "feeling": 2, "content": "慢跑 3 公里" }
```

`feeling` 约定：1 轻松 / 2 适中 / 3 吃力。

## 6. 开发期 Mock 说明

- `useMock: true` 时所有请求由 `utils/mock/index.js` 接管，模拟约 260ms 网络延迟。
- 首次启动自动生成：5 次体测成绩（含一次不及格，便于看趋势）、3 套运动方案、9 条打卡记录。
- Mock 数据保存在本地存储 `fitness_mock_db`；在「我的 → 重置演示数据」可恢复初始状态并回到未绑定。
- 同一方案同一天重复打卡会返回业务错误，用于演示幂等校验。

## 7. 说明

- 主包体积约 1.2MB（echarts 占主要部分），低于 2MB 主包上限；如后续继续增大，可将图表页放入分包或改为按需构建 echarts。
- 本工程只包含学生端，不含教师端与管理后台；未调用 #3、#16–#33 接口。
- 首页、成绩列表、方案列表、我的为 tabBar 页面，打卡与图表页通过 `navigateTo` 进入。
