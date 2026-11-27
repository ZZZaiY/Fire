const api = require('../../../utils/api');

Page({
  data: {
    list: [],
    total: 0,
    pageNum: 1,
    pageSize: 10,
    hasMore: false,
    loading: true
  },

  onShow() {
    if (!getApp().requireLogin()) return;
    this.loadFirst();
  },

  onPullDownRefresh() {
    this.loadFirst();
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.fetch(this.data.pageNum + 1, false);
    }
  },

  loadFirst() {
    this.fetch(1, true);
  },

  fetch(pageNum, reset) {
    if (this.fetching) return;
    this.fetching = true;
    this.setData({ loading: reset });

    api
      .getRecords(pageNum, this.data.pageSize)
      .then(page => {
        const list = reset ? page.list : this.data.list.concat(page.list);
        this.setData({
          list,
          total: page.total,
          pageNum,
          hasMore: list.length < page.total,
          loading: false
        });
      })
      .catch(() => {
        this.setData({ loading: false });
      })
      .then(() => {
        this.fetching = false;
        wx.stopPullDownRefresh();
      });
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id;
    if (!id) return;
    wx.navigateTo({ url: `/pages/records/detail/detail?id=${id}` });
  },

  goTrend() {
    wx.navigateTo({ url: '/pages/records/trend/trend' });
  }
});
