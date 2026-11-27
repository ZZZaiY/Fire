const api = require('../../utils/api');
const echarts = require('../../components/ec-canvas/echarts');

Page({
  data: {
    ec: { lazyLoad: true },
    analysis: null,
    record: null,
    hasChart: false,
    loading: true
  },

  onLoad(options) {
    if (!getApp().requireLogin()) return;
    this.recordId = options.recordId || '';
    this.load();
  },

  onReady() {
    this.ready = true;
    this.renderChart();
  },

  onUnload() {
    if (this.chart) {
      this.chart.dispose();
      this.chart = null;
    }
  },

  load() {
    const idTask = this.recordId
      ? Promise.resolve(this.recordId)
      : api.getRecords(1, 1).then(page => (page.list[0] ? page.list[0].id : ''));

    idTask
      .then(id => {
        if (!id) {
          this.setData({ loading: false });
          return null;
        }
        this.recordId = id;
        return Promise.all([
          api.getAnalysis(id).catch(() => null),
          api.getRecordDetail(id).catch(() => null)
        ]).then(([analysis, record]) => {
          if (!analysis) {
            this.setData({ loading: false });
            return;
          }
          const finalRecord = record || analysis.record || null;
          this.setData(
            {
              analysis,
              record: finalRecord,
              hasChart: !!(finalRecord && finalRecord.items && finalRecord.items.length),
              loading: false
            },
            () => {
              this.renderChart();
            }
          );
        });
      })
      .catch(() => {
        this.setData({ loading: false });
      });
  },

  buildOption() {
    const items = (this.data.record && this.data.record.items) || [];
    return {
      radar: {
        center: ['50%', '54%'],
        radius: '64%',
        splitNumber: 4,
        indicator: items.map(item => ({ name: item.name, max: 100 })),
        axisName: { color: '#6b7783', fontSize: 10 },
        splitLine: { lineStyle: { color: '#e4eaf0' } },
        splitArea: { areaStyle: { color: ['#ffffff', '#f8fafb'] } },
        axisLine: { lineStyle: { color: '#e4eaf0' } }
      },
      series: [
        {
          type: 'radar',
          symbolSize: 4,
          data: [
            {
              value: items.map(item => item.score),
              name: '单项得分',
              lineStyle: { color: '#1f9e72', width: 2 },
              itemStyle: { color: '#1f9e72' },
              areaStyle: { color: 'rgba(31,158,114,0.22)' }
            }
          ]
        }
      ]
    };
  },

  renderChart() {
    if (!this.ready || !this.data.hasChart) return;
    if (!this.chartComponent) {
      this.chartComponent = this.selectComponent('#radar-chart');
    }
    if (!this.chartComponent || typeof this.chartComponent.init !== 'function') return;
    if (this.chart) {
      this.chart.setOption(this.buildOption(), true);
      return;
    }
    if (this.initializing) return;
    this.initializing = true;

    this.chartComponent.init((canvas, width, height, dpr) => {
      const chart = echarts.init(canvas, null, {
        width,
        height,
        devicePixelRatio: dpr
      });
      canvas.setChart(chart);
      chart.setOption(this.buildOption());
      this.chart = chart;
      this.initializing = false;
      return chart;
    });
  },

  goPlans() {
    wx.switchTab({ url: '/pages/plans/list/list' });
  }
});
