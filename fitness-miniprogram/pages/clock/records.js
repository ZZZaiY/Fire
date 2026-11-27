const api = require('../../utils/api');

const FEELING_CLASS = ['', 'feeling-easy', 'feeling-mid', 'feeling-hard'];

function decorate(record) {
  return Object.assign({}, record, {
    shortDate: record.clockDate ? record.clockDate.slice(5) : '--',
    yearText: record.clockDate ? record.clockDate.slice(0, 4) : '',
    feelingClass: FEELING_CLASS[record.feeling] || 'feeling-mid'
  });
}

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
    stat: EMPTY_STAT,
    list: [],
    total: 0,
    pageNum: 1,
    pageSize: 10,
    hasMore: false,
    loading: true
  },

  onShow() {
    if (!getApp().requireLogin()) return;
    this.loadStat();
    this.fetch(1, true);
  },

  onPullDownRefresh() {
    this.loadStat();
    this.fetch(1, true);
  },

  onReachBottom() {
    if (this.data.hasMore) {
      this.fetch(this.data.pageNum + 1, false);
    }
  },

  loadStat() {
    api
      .getClockStat()
      .then(stat => {
        this.setData({ stat: stat || EMPTY_STAT });
      })
      .catch(() => {});
  },

  fetch(pageNum, reset) {
    if (this.fetching) return;
    this.fetching = true;
    if (reset) this.setData({ loading: true });

    api
      .getClockRecords(pageNum, this.data.pageSize)
      .then(page => {
        const incoming = (page.list || []).map(decorate);
        const list = reset ? incoming : this.data.list.concat(incoming);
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
  }
});
