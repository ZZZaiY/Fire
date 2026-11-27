/**
 * 网络请求封装
 * - 自动附加 JWT（Authorization: Bearer xxx）
 * - 统一解包 {code,msg,data}
 * - 401 清除登录态并跳转登录页
 * - 开发期可通过 config.useMock 走本地 Mock
 */
const config = require('../config/index');
const authStore = require('./auth');
const mock = require('./mock/index');

let redirecting = false;

function redirectToLogin() {
  if (redirecting) return;
  redirecting = true;
  authStore.clearAuth();
  wx.reLaunch({
    url: '/pages/login/login',
    complete() {
      setTimeout(() => {
        redirecting = false;
      }, 800);
    }
  });
}

/**
 * @param {object} options
 * @param {string} options.url      以 / 开头的接口路径
 * @param {string} [options.method] 默认 GET
 * @param {object} [options.data]   请求体或查询参数
 * @param {boolean} [options.auth]  是否携带 Token，默认 true
 * @param {boolean} [options.loading] 是否显示 loading
 * @param {string} [options.loadingText]
 * @param {boolean} [options.silent] 失败时不弹 toast
 */
function request(options) {
  const opt = options || {};
  const method = (opt.method || 'GET').toUpperCase();
  const data = opt.data || {};
  const needAuth = opt.auth !== false;
  const showLoading = !!opt.loading;
  const loadingText = opt.loadingText || '加载中';
  const silent = !!opt.silent;

  if (showLoading) {
    wx.showLoading({ title: loadingText, mask: true });
  }

  const finish = () => {
    if (showLoading) wx.hideLoading();
  };

  const rejectWith = (message, isAuthError, reject) => {
    finish();
    if (isAuthError) {
      redirectToLogin();
    } else if (!silent) {
      wx.showToast({ title: message || '请求失败', icon: 'none' });
    }
    reject(new Error(message || '请求失败'));
  };

  if (config.useMock) {
    return mock
      .handle({ url: opt.url, method, data })
      .then(result => {
        finish();
        return result;
      })
      .catch(error => new Promise((resolve, reject) => {
        const isAuthError = error && error.code === 401;
        rejectWith(isAuthError ? '登录已失效，请重新登录' : error.message, isAuthError, reject);
      }));
  }

  return new Promise((resolve, reject) => {
    const header = { 'content-type': 'application/json' };
    const token = authStore.getToken();
    if (needAuth && token) {
      header.Authorization = `Bearer ${token}`;
    }

    wx.request({
      url: config.baseUrl + opt.url,
      method,
      data,
      header,
      timeout: config.requestTimeout,
      success(res) {
        finish();
        const body = res.data || {};
        const isAuthError = res.statusCode === 401 || body.code === 401;
        if (isAuthError) {
          authStore.clearAuth();
          redirectToLogin();
          reject(new Error('登录已失效，请重新登录'));
          return;
        }
        const statusOk = res.statusCode >= 200 && res.statusCode < 300;
        const codeOk = body.code === undefined || body.code === 0 || body.code === 200 || body.code === '0';
        if (statusOk && codeOk) {
          resolve(body.data !== undefined ? body.data : body);
          return;
        }
        let message = body.msg || body.message;
        if (!message) {
          message = res.statusCode === 403 ? '无权访问该数据' : `请求失败(${res.statusCode})`;
        }
        if (!silent) {
          wx.showToast({ title: message, icon: 'none' });
        }
        reject(new Error(message));
      },
      fail() {
        finish();
        const message = '网络异常，请确认后端服务已启动';
        if (!silent) {
          wx.showToast({ title: message, icon: 'none' });
        }
        reject(new Error(message));
      }
    });
  });
}

function get(url, data, extra) {
  return request(Object.assign({ url, method: 'GET', data }, extra || {}));
}

function post(url, data, extra) {
  return request(Object.assign({ url, method: 'POST', data }, extra || {}));
}

module.exports = {
  request,
  get,
  post
};
