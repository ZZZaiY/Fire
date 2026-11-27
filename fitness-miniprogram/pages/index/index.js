const api = require('../../utils/api');
const auth = require('../../utils/auth');
const { greeting } = require('../../utils/format');

const DEFAULT_STAT = {
  totalDays: 0,
  continuousDays: 0,
  monthDays: 0,
  weekDays: 0,
  totalDurationText: '0 分钟'
};

Page({
  data: {
    user: {},
    greeting: greeting(),
    latest: null,
    stat: DEFAULT_STAT,
    weakCount: 0,
    deltaText: '',
    trendUp: false,
    latestId: '',
    loading: true
  },

  onShow() {
    const app = getApp();
    if (!app.requireLogin()) return;
    this.setData({ user: auth.getUser() || {}, greeting: greeting() });
    this.loadData();
  },

  onPullDownRefresh() {
    this.loadData(true);
  },

  loadData(fromPullDown) {
    const recordsTask = api.getRecords(1, 2).catch(() => ({ total: 0, list: [] }));
    const statTask = api.getClockStat().catch(() => DEFAULT_STAT);
    const meTask = api.getMe().catch(() => null);

    Promise.all([recordsTask, statTask, meTask])
      .then(([page, stat, me]) => {
        const list = (page && page.list) || [];
        const latest = list[0] || null;
        const previous = list[1] || null;
        let deltaText = '';
        let trendUp = false;
        if (latest && previous) {
          const delta = Number((latest.totalScore - previous.totalScore).toFixed(1));
          if (delta > 0) {
            deltaText = `↑ ${delta.toFixed(1)} 分`;
            trendUp = true;
          } else if (delta < 0) {
            deltaText = `↓ ${Math.abs(delta).toFixed(1)} 分`;
            trendUp = false;
          } else {
            deltaText = '持平';
            trendUp = true;
          }
        }

        const weakCount = latest ? latest.items.filter(item => item.weak).length : 0;
        const user = me || auth.getUser() || {};
        if (me) auth.setUser(me);

        this.setData({
          latest,
          latestId: latest ? latest.id : '',
          stat,
          weakCount,
          deltaText,
          trendUp,
          user,
          loading: false
        });
      })
      .catch(() => {
        this.setData({ loading: false });
      })
      .then(() => {
        if (fromPullDown) wx.stopPullDownRefresh();
      });
  },

  goDetail() {
    if (!this.data.latestId) return;
    wx.navigateTo({ url: `/pages/records/detail/detail?id=${this.data.latestId}` });
  },

  goTrend() {
    wx.navigateTo({ url: '/pages/records/trend/trend' });
  },

  goAnalysis() {
    if (!this.data.latestId) {
      wx.showToast({ title: '暂无成绩记录', icon: 'none' });
      return;
    }
    wx.navigateTo({ url: `/pages/analysis/analysis?recordId=${this.data.latestId}` });
  },

  goPlans() {
    wx.switchTab({ url: '/pages/plans/list/list' });
  },

  goClock() {
    wx.navigateTo({ url: '/pages/clock/clock' });
  },

  goClockRecords() {
    wx.navigateTo({ url: '/pages/clock/records' });
  }
});
