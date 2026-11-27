const auth = require('./utils/auth');

App({
  globalData: {
    user: null
  },

  onLaunch() {
    this.globalData.user = auth.getUser();
  },

  /**
   * 页面 onShow 中调用：未登录则跳转登录页
   * @returns {boolean} 是否已登录
   */
  requireLogin() {
    if (auth.getToken()) return true;
    wx.reLaunch({ url: '/pages/login/login' });
    return false;
  }
});
