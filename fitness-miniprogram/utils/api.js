/**
 * 学生端接口封装
 * 路径严格对应执行书第 7 章：#1、#2、#4–#15
 */
const { get, post } = require('./request');
const normalize = require('./normalize');

/* ========== 认证 /api/auth ========== */

// #1 微信登录
function wxLogin(code) {
  return post('/api/auth/wx-login', { code }, { auth: false });
}

// #2 学号姓名直接绑定
function wxBind(payload) {
  return post('/api/auth/wx-bind', payload, { auth: false });
}

// #4 退出登录
function logout() {
  return post('/api/auth/logout', {});
}

// #5 修改密码
function changePassword(oldPassword, newPassword) {
  return post('/api/auth/change-password', { oldPassword, newPassword });
}

// #6 当前登录学生信息
function getMe() {
  return get('/api/auth/me').then(normalize.normalizeUser);
}

/* ========== 学生端 /api/student ========== */

// #7 成绩列表（分页）
function getRecords(pageNum, pageSize) {
  return get('/api/student/records', {
    pageNum: pageNum || 1,
    pageSize: pageSize || 10
  }).then(normalize.normalizePage);
}

// #8 成绩详情
function getRecordDetail(id) {
  return get(`/api/student/records/${id}`).then(normalize.normalizeRecord);
}

// #9 成绩趋势
function getTrend() {
  return get('/api/student/records/trend').then(normalize.normalizeTrend);
}

// #10 体质分析
function getAnalysis(recordId, fallbackRecord) {
  return get(`/api/student/analysis/${recordId}`).then(data =>
    normalize.normalizeAnalysis(data, fallbackRecord)
  );
}

// #11 运动方案列表
function getPlans() {
  return get('/api/student/plans').then(normalize.normalizePlanList);
}

// #12 运动方案详情
function getPlanDetail(id) {
  return get(`/api/student/plans/${id}`).then(normalize.normalizePlan);
}

// #13 打卡
function clock(payload) {
  return post('/api/student/clock', payload);
}

// #14 打卡记录（分页）
function getClockRecords(pageNum, pageSize) {
  return get('/api/student/clock/records', {
    pageNum: pageNum || 1,
    pageSize: pageSize || 10
  }).then(normalize.normalizeClockPage);
}

// #15 打卡统计
function getClockStat() {
  return get('/api/student/clock/stat').then(normalize.normalizeClockStat);
}

/**
 * 解析登录 / 绑定接口返回值
 */
function parseLoginResult(data) {
  const source = data || {};
  // 后端 LoginVO 为平铺结构（token/name/studentNo/...），同时兼容嵌套 user 的返回
  const user = source.user || source.student || source.studentInfo || (source.token ? source : null);
  return {
    token: source.token || source.accessToken || '',
    user: normalize.normalizeUser(user),
    needBind: source.needBind === true || source.need_bind === true
  };
}

module.exports = {
  wxLogin,
  wxBind,
  logout,
  changePassword,
  getMe,
  getRecords,
  getRecordDetail,
  getTrend,
  getAnalysis,
  getPlans,
  getPlanDetail,
  clock,
  getClockRecords,
  getClockStat,
  parseLoginResult
};
