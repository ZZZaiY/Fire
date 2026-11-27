const api = require('../../utils/api');
const auth = require('../../utils/auth');
const config = require('../../config/index');
const mock = require('../../utils/mock/index');

const EMPTY_STAT = {
  totalDays: 0,
  continuousDays: 0,
  monthDays: 0,
  weekDays: 0,
  totalDurationText: '0 分钟',
  lastClockDate: ''
};

Page({
  data: {
    user: {},
    stat: EMPTY_STAT,
    useMock: config.useMock,
    version: config.version,
    showPassword: false,
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    submitting: false
  },

  onShow() {
    if (!getApp().requireLogin()) return;
    this.setData({ user: auth.getUser() || {}, useMock: config.useMock });

    api
      .getMe()
      .then(user => {
        if (user) {
          auth.setUser(user);
          this.setData({ user });
        }
      })
      .catch(() => {});

    api
      .getClockStat()
      .then(stat => {
        this.setData({ stat: stat || EMPTY_STAT });
      })
      .catch(() => {});
  },

  goClockRecords() {
    wx.navigateTo({ url: '/pages/clock/records' });
  },

  goTrend() {
    wx.navigateTo({ url: '/pages/records/trend/trend' });
  },

  togglePassword() {
    this.setData({ showPassword: !this.data.showPassword });
  },

  onOldInput(e) {
    this.setData({ oldPassword: e.detail.value });
  },

  onNewInput(e) {
    this.setData({ newPassword: e.detail.value });
  },

  onConfirmInput(e) {
    this.setData({ confirmPassword: e.detail.value });
  },

  submitPassword() {
    if (this.data.submitting) return;
    const oldPassword = String(this.data.oldPassword || '');
    const newPassword = String(this.data.newPassword || '');
    const confirmPassword = String(this.data.confirmPassword || '');

    if (!oldPassword) {
      wx.showToast({ title: '请输入原密码', icon: 'none' });
      return;
    }
    if (newPassword.length < 6) {
      wx.showToast({ title: '新密码至少 6 位', icon: 'none' });
      return;
    }
    if (newPassword !== confirmPassword) {
      wx.showToast({ title: '两次输入的新密码不一致', icon: 'none' });
      return;
    }
    if (newPassword === oldPassword) {
      wx.showToast({ title: '新密码不能与原密码相同', icon: 'none' });
      return;
    }

    this.setData({ submitting: true });
    api
      .changePassword(oldPassword, newPassword)
      .then(() => {
        wx.showToast({ title: '密码修改成功', icon: 'success' });
        this.setData({
          showPassword: false,
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        });
      })
      .catch(() => {})
      .then(() => {
        this.setData({ submitting: false });
      });
  },

  resetMock() {
    wx.showModal({
      title: '重置演示数据',
      content: '将清空本地打卡记录与绑定状态，恢复初始演示数据。',
      success: res => {
        if (!res.confirm) return;
        mock.resetDb();
        auth.clearAuth();
        wx.reLaunch({ url: '/pages/login/login' });
      }
    });
  },

  logout() {
    wx.showModal({
      title: '退出登录',
      content: '确定要退出当前账号吗？',
      success: res => {
        if (!res.confirm) return;
        api
          .logout()
          .catch(() => {})
          .then(() => {
            auth.clearAuth();
            const app = getApp();
            if (app) app.globalData.user = null;
            wx.reLaunch({ url: '/pages/login/login' });
          });
      }
    });
  }
});
