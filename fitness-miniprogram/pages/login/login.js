const config = require('../../config/index');
const api = require('../../utils/api');
const auth = require('../../utils/auth');

/**
 * 获取微信登录 code；Mock 模式下允许降级为占位 code，方便无小程序账号时调试
 */
function getWxCode() {
  return new Promise((resolve, reject) => {
    wx.login({
      success(res) {
        if (res.code) {
          resolve(res.code);
        } else if (config.useMock) {
          resolve('mock-code');
        } else {
          reject(new Error('微信登录失败，请重试'));
        }
      },
      fail() {
        if (config.useMock) {
          resolve('mock-code');
        } else {
          reject(new Error('微信登录失败，请重试'));
        }
      }
    });
  });
}

Page({
  data: {
    loading: false,
    needBind: false,
    studentNo: '',
    name: '',
    useMock: config.useMock
  },

  onLoad() {
    if (auth.getToken()) {
      wx.switchTab({ url: '/pages/index/index' });
    }
  },

  onStudentNoInput(e) {
    this.setData({ studentNo: e.detail.value });
  },

  onNameInput(e) {
    this.setData({ name: e.detail.value });
  },

  enterApp(token, user) {
    auth.saveLogin(token, user);
    const app = getApp();
    if (app) app.globalData.user = user;
    wx.showToast({ title: '登录成功', icon: 'success', duration: 800 });
    setTimeout(() => {
      wx.switchTab({ url: '/pages/index/index' });
    }, 400);
  },

  /**
   * 第一步：微信登录。已绑定过直接返回 token，否则进入绑定表单
   */
  handleWxLogin() {
    if (this.data.loading) return;
    this.setData({ loading: true });
    getWxCode()
      .then(code => api.wxLogin(code))
      .then(result => {
        const parsed = api.parseLoginResult(result);
        if (parsed.token) {
          this.enterApp(parsed.token, parsed.user);
        } else {
          this.setData({ needBind: true });
        }
      })
      .catch(() => {
        // 错误提示已由请求层统一处理
      })
      .then(() => {
        this.setData({ loading: false });
      });
  },

  /**
   * 第二步：学号 + 姓名绑定（重新获取 code，避免 code 过期）
   */
  handleBind() {
    if (this.data.loading) return;
    const studentNo = String(this.data.studentNo || '').trim();
    const name = String(this.data.name || '').trim();
    if (!studentNo) {
      wx.showToast({ title: '请输入学号', icon: 'none' });
      return;
    }
    if (!name) {
      wx.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }

    this.setData({ loading: true });
    getWxCode()
      .then(code => api.wxBind({ code, studentNo, name }))
      .then(result => {
        const parsed = api.parseLoginResult(result);
        if (!parsed.token) {
          throw new Error('绑定失败，请稍后重试');
        }
        this.enterApp(parsed.token, parsed.user);
      })
      .catch(() => {
        // 业务错误已由请求层统一 toast
      })
      .then(() => {
        this.setData({ loading: false });
      });
  }
});
