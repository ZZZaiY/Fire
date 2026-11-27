/**
 * 登录态本地存储：JWT Token + 学生信息
 */
const TOKEN_KEY = 'fitness_token';
const USER_KEY = 'fitness_user';

function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || '';
}

function setToken(token) {
  if (token) {
    wx.setStorageSync(TOKEN_KEY, token);
  }
}

function getUser() {
  return wx.getStorageSync(USER_KEY) || null;
}

function setUser(user) {
  if (user) {
    wx.setStorageSync(USER_KEY, user);
  }
}

function saveLogin(token, user) {
  setToken(token);
  setUser(user);
}

function clearAuth() {
  wx.removeStorageSync(TOKEN_KEY);
  wx.removeStorageSync(USER_KEY);
}

function isLoggedIn() {
  return !!getToken();
}

module.exports = {
  getToken,
  setToken,
  getUser,
  setUser,
  saveLogin,
  clearAuth,
  isLoggedIn
};
