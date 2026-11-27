const api = require('../../../utils/api');

Page({
  data: {
    plan: null,
    loading: true
  },

  onLoad(options) {
    if (!getApp().requireLogin()) return;
    this.planId = options.id || '';
    if (!this.planId) {
      this.setData({ loading: false });
      return;
    }
    this.loadPlan();
  },

  loadPlan() {
    api
      .getPlanDetail(this.planId)
      .then(plan => {
        this.setData({ plan, loading: false });
      })
      .catch(() => {
        this.setData({ loading: false });
      });
  },

  goClock() {
    const plan = this.data.plan;
    if (!plan) return;
    wx.navigateTo({
      url: `/pages/clock/clock?planId=${plan.id}&planTitle=${encodeURIComponent(plan.title)}`
    });
  }
});
