const api = require('../../../utils/api');

Page({
  data: {
    plans: [],
    loading: true
  },

  onShow() {
    if (!getApp().requireLogin()) return;
    this.loadPlans();
  },

  onPullDownRefresh() {
    this.loadPlans();
  },

  loadPlans() {
    api
      .getPlans()
      .then(plans => {
        const list = (plans || []).slice().sort((a, b) => a.priority - b.priority);
        this.setData({ plans: list, loading: false });
      })
      .catch(() => {
        this.setData({ loading: false });
      })
      .then(() => {
        wx.stopPullDownRefresh();
      });
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id;
    if (!id) return;
    wx.navigateTo({ url: `/pages/plans/detail/detail?id=${id}` });
  }
});
