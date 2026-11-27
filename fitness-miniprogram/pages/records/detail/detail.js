const api = require('../../../utils/api');

Page({
  data: {
    record: null,
    loading: true
  },

  onLoad(options) {
    if (!getApp().requireLogin()) return;
    this.recordId = options.id || '';
    if (!this.recordId) {
      this.setData({ loading: false });
      return;
    }
    this.loadRecord();
  },

  loadRecord() {
    api
      .getRecordDetail(this.recordId)
      .then(record => {
        this.setData({ record, loading: false });
        if (record) {
          wx.setNavigationBarTitle({ title: '成绩详情' });
        }
      })
      .catch(() => {
        this.setData({ loading: false });
      });
  },

  goTrend() {
    wx.navigateTo({ url: '/pages/records/trend/trend' });
  },

  goAnalysis() {
    if (!this.recordId) return;
    wx.navigateTo({ url: `/pages/analysis/analysis?recordId=${this.recordId}` });
  }
});
