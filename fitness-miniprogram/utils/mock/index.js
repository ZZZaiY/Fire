/**
 * Mock 请求路由（仅在 config.useMock = true 时启用）
 * 覆盖学生端全部接口：#1、#2、#4–#15
 */
const seed = require('./data');
const config = require('../../config/index');
const { todayString } = require('../format');

const STORAGE_KEY = 'fitness_mock_db';

function loadDb() {
  let db = null;
  try {
    db = wx.getStorageSync(STORAGE_KEY);
  } catch (e) {
    db = null;
  }
  if (!db || !Array.isArray(db.records)) {
    db = seed.createSeed();
    wx.setStorageSync(STORAGE_KEY, db);
  }
  return db;
}

function saveDb(db) {
  wx.setStorageSync(STORAGE_KEY, db);
}

function resetDb() {
  const db = seed.createSeed();
  wx.setStorageSync(STORAGE_KEY, db);
  return db;
}

function bizError(message) {
  const error = new Error(message);
  error.code = 400;
  return error;
}

function authError(message) {
  const error = new Error(message);
  error.code = 401;
  return error;
}

function requireLogin(db) {
  if (!db.bound) throw authError('请先登录');
}

function loginPayload() {
  return {
    token: `mock-jwt-${Date.now()}`,
    user: seed.student
  };
}

function sortRecordsDesc(list) {
  return list.slice().sort((a, b) => (a.testDate < b.testDate ? 1 : -1));
}

function paginate(list, data) {
  const pageNum = Number(data.pageNum) || 1;
  const pageSize = Number(data.pageSize) || 10;
  const start = (pageNum - 1) * pageSize;
  return {
    total: list.length,
    pageNum,
    pageSize,
    list: list.slice(start, start + pageSize)
  };
}

function pad2(value) {
  return value < 10 ? `0${value}` : `${value}`;
}

function dateOffset(offset) {
  const date = new Date();
  date.setDate(date.getDate() - offset);
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`;
}

/**
 * 打卡统计：累计天数 / 累计时长 / 连续天数 / 本月 / 近 7 天
 */
function computeClockStat(records) {
  const dateSet = {};
  let totalDuration = 0;
  records.forEach(item => {
    dateSet[item.clockDate] = true;
    totalDuration += Number(item.duration) || 0;
  });
  const dates = Object.keys(dateSet).sort().reverse();
  const today = todayString();
  const monthPrefix = today.slice(0, 7);

  let continuousDays = 0;
  let cursor = 0;
  if (!dateSet[today]) cursor = 1;
  while (dateSet[dateOffset(cursor)]) {
    continuousDays += 1;
    cursor += 1;
  }

  // 与后端一致：本周从周一开始计算
  const weekDate = new Date(today + 'T00:00:00');
  const weekOffset = (weekDate.getDay() + 6) % 7;
  const weekDates = [];
  for (let i = 0; i <= weekOffset; i += 1) weekDates.push(dateOffset(i));

  return {
    totalDays: dates.length,
    totalDuration,
    continuousDays,
    monthDays: dates.filter(date => date.slice(0, 7) === monthPrefix).length,
    weekDays: weekDates.filter(date => dateSet[date]).length,
    lastClockDate: dates[0] || ''
  };
}

function route(path, method, data) {
  const db = loadDb();

  /* ========== 认证 ========== */

  // #1 微信登录
  if (path === '/api/auth/wx-login' && method === 'POST') {
    if (!data.code) throw bizError('缺少微信登录凭证 code');
    if (db.bound) return loginPayload();
    return { needBind: true };
  }

  // #2 学号 + 姓名直接绑定
  if (path === '/api/auth/wx-bind' && method === 'POST') {
    const studentNo = String(data.studentNo || '').trim();
    const name = String(data.name || '').trim();
    if (!studentNo || !name) throw bizError('请填写学号和姓名');
    const matched = seed.students.filter(item => item.studentNo === studentNo)[0];
    if (!matched || matched.name !== name) {
      throw bizError('学号与姓名不匹配，请核对后重试');
    }
    db.bound = true;
    saveDb(db);
    return loginPayload();
  }

  // #4 退出登录
  if (path === '/api/auth/logout' && method === 'POST') {
    return { success: true };
  }

  // #5 修改密码
  if (path === '/api/auth/change-password' && method === 'POST') {
    requireLogin(db);
    if (!data.oldPassword || !data.newPassword) throw bizError('请填写原密码与新密码');
    if (String(data.newPassword).length < 6) throw bizError('新密码长度不能少于 6 位');
    return { success: true };
  }

  // #6 当前学生信息
  if (path === '/api/auth/me' && method === 'GET') {
    requireLogin(db);
    return seed.student;
  }

  /* ========== 成绩 ========== */

  // #9 成绩趋势（须在 #8 之前匹配）
  if (path === '/api/student/records/trend' && method === 'GET') {
    requireLogin(db);
    const list = sortRecordsDesc(db.records).reverse();
    return { total: list.length, list };
  }

  // #7 成绩列表
  if (path === '/api/student/records' && method === 'GET') {
    requireLogin(db);
    return paginate(sortRecordsDesc(db.records), data);
  }

  // #8 成绩详情
  const recordMatch = /^\/api\/student\/records\/([^/]+)$/.exec(path);
  if (recordMatch && method === 'GET') {
    requireLogin(db);
    const record = db.records.filter(item => String(item.id) === recordMatch[1])[0];
    if (!record) throw bizError('成绩记录不存在');
    return record;
  }

  // #10 体质分析
  const analysisMatch = /^\/api\/student\/analysis\/([^/]+)$/.exec(path);
  if (analysisMatch && method === 'GET') {
    requireLogin(db);
    const record = db.records.filter(item => String(item.id) === analysisMatch[1])[0];
    if (!record) throw bizError('成绩记录不存在，无法分析');
    return seed.buildAnalysis(record);
  }

  /* ========== 方案 ========== */

  // #11 方案列表
  if (path === '/api/student/plans' && method === 'GET') {
    requireLogin(db);
    return { total: seed.plans.length, list: seed.plans };
  }

  // #12 方案详情
  const planMatch = /^\/api\/student\/plans\/([^/]+)$/.exec(path);
  if (planMatch && method === 'GET') {
    requireLogin(db);
    const plan = seed.plans.filter(item => String(item.id) === planMatch[1])[0];
    if (!plan) throw bizError('运动方案不存在');
    return plan;
  }

  /* ========== 打卡 ========== */

  // #13 打卡（同一方案同一天幂等）
  if (path === '/api/student/clock' && method === 'POST') {
    requireLogin(db);
    const planId = data.planId;
    const duration = Number(data.duration);
    const feeling = Number(data.feeling);
    if (!planId) throw bizError('请选择运动方案');
    if (!duration || duration <= 0 || duration > 300) throw bizError('运动时长应在 1~300 分钟之间');
    if (![1, 2, 3].includes(feeling)) throw bizError('请选择运动感受');

    const plan = seed.plans.filter(item => String(item.id) === String(planId))[0];
    if (!plan) throw bizError('运动方案不存在');

    const today = todayString();
    const duplicated = db.clockRecords.filter(
      item => String(item.planId) === String(planId) && item.clockDate === today
    )[0];
    if (duplicated) throw bizError('今日已完成该方案打卡，请明天再来');

    const record = {
      id: db.nextClockId,
      planId: plan.id,
      planTitle: plan.title,
      clockDate: today,
      duration,
      feeling,
      content: data.content || ''
    };
    db.nextClockId += 1;
    db.clockRecords.push(record);
    saveDb(db);
    return record;
  }

  // #14 打卡记录
  if (path === '/api/student/clock/records' && method === 'GET') {
    requireLogin(db);
    const sorted = db.clockRecords.slice().sort((a, b) => {
      if (a.clockDate === b.clockDate) return b.id - a.id;
      return a.clockDate < b.clockDate ? 1 : -1;
    });
    return paginate(sorted, data);
  }

  // #15 打卡统计
  if (path === '/api/student/clock/stat' && method === 'GET') {
    requireLogin(db);
    return computeClockStat(db.clockRecords);
  }

  throw bizError(`Mock 未实现该接口：${method} ${path}`);
}

/**
 * 统一 Mock 入口，返回 Promise 以模拟异步请求
 */
function handle(options) {
  const path = String(options.url || '').split('?')[0];
  const method = String(options.method || 'GET').toUpperCase();

  return new Promise((resolve, reject) => {
    setTimeout(() => {
      try {
        resolve(route(path, method, options.data || {}));
      } catch (error) {
        reject(error);
      }
    }, config.mockDelay || 260);
  });
}

module.exports = {
  handle,
  resetDb
};
