/**
 * 全局配置
 *
 * 联调步骤：
 * 1. 把 useMock 改为 false；
 * 2. 把 baseUrl 改为后端地址（微信开发者工具需勾选「不校验合法域名」）。
 */
module.exports = {
  // 开发期 Mock 开关：没有后端时保持 true，全部页面均可跑通
  useMock: false,

  // 后端服务地址（不要以 / 结尾）
  baseUrl: 'http://localhost:8080',

  // Mock 模拟网络延迟（毫秒）
  mockDelay: 260,

  // 真实请求超时（毫秒）
  requestTimeout: 15000,

  appName: '学生体测与运动指导',
  version: '1.0.0'
};
