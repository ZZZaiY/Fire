const api = require('../../../utils/api');
const echarts = require('../../../components/ec-canvas/echarts');
const { ITEMS, levelOf, levelClass } = require('../../../utils/const');

function sortKey(record) {
  return `${record.schoolYear || ''}-${record.semester || 1}`;
}

Page({
  data: {
    ec: { lazyLoad: true },
    itemOptions: [{ key: 'total', name: '总分' }].concat(
      ITEMS.map(item => ({ key: item.key, name: item.name }))
    ),
    activeKey: 'total',
    activeName: '总分',
    records: [],
    detailList: [],
    deltaText: '',
    deltaUp: false,
    hasData: false,
    loading: true
  },

  onLoad() {
    if (!getApp().requireLogin()) return;
    this.loadTrend();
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
    this.chart = null;
  },

  loadTrend() {
    api
      .getTrend()
      .then(list => {
        // 后端若只返回总分序列，则用成绩列表补齐单项分数，保证可切换查看单项趋势
        if (list.length && list[0].items && list[0].items.length) return list;
        return api
          .getRecords(1, 50)
          .then(page => (page.list.length ? page.list : list))
          .catch(() => list);
      })
      .then(list => {
        const records = (list || []).slice().sort((a, b) => {
          if (sortKey(a) === sortKey(b)) return 0;
          return sortKey(a) > sortKey(b) ? 1 : -1;
        });
        this.setData({ records, hasData: records.length > 0, loading: false }, () => {
          this.refreshComputed();
        });
      })
      .catch(() => {
        this.setData({ loading: false });
      });
  },

  valuesOf(records) {
    const key = this.data.activeKey;
    return records.map(record => {
      if (key === 'total') return record.totalScore;
      const item = (record.items || []).filter(entry => entry.key === key)[0];
      return item ? item.score : 0;
    });
  },

  refreshComputed() {
    const records = this.data.records;
    if (!records.length) {
      this.setData({ detailList: [], deltaText: '' });
      return;
    }
    const values = this.valuesOf(records);
    const detailList = records.map((record, index) => {
      const value = Number(values[index].toFixed(1));
      const level = levelOf(value);
      return {
        label: record.semesterText || record.semesterShort || `第 ${index + 1} 次`,
        value: value.toFixed(1),
        level: level.name,
        levelClass: levelClass(level.name)
      };
    });

    let deltaText = '';
    let deltaUp = false;
    if (values.length > 1) {
      const delta = Number((values[values.length - 1] - values[values.length - 2]).toFixed(1));
      if (delta > 0) {
        deltaText = `↑ ${delta.toFixed(1)} 分`;
        deltaUp = true;
      } else if (delta < 0) {
        deltaText = `↓ ${Math.abs(delta).toFixed(1)} 分`;
        deltaUp = false;
      } else {
        deltaText = '持平';
        deltaUp = true;
      }
    }

    this.setData({ detailList, deltaText, deltaUp }, () => {
      this.renderChart();
    });
  },

  buildOption() {
    const records = this.data.records;
    const values = this.valuesOf(records);
    const labels = records.map(record => record.semesterShort || record.semesterText);

    return {
      color: ['#1f9e72'],
      grid: { left: 44, right: 22, top: 26, bottom: 34 },
      tooltip: {
        trigger: 'axis',
        confine: true,
        backgroundColor: 'rgba(26,31,36,0.88)',
        borderWidth: 0,
        textStyle: { color: '#ffffff', fontSize: 11 },
        formatter(params) {
          const item = params[0] || {};
          return `${item.axisValue}<br/>得分：${item.data} 分`;
        }
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: labels,
        axisLine: { lineStyle: { color: '#e2e8ee' } },
        axisTick: { show: false },
        axisLabel: { color: '#8a96a3', fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: 100,
        splitLine: { lineStyle: { color: '#eef2f6' } },
        axisLabel: { color: '#8a96a3', fontSize: 10 }
      },
      series: [
        {
          type: 'line',
          data: values,
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          lineStyle: { width: 3, color: '#1f9e72' },
          itemStyle: { color: '#1f9e72', borderColor: '#ffffff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(31,158,114,0.30)' },
              { offset: 1, color: 'rgba(31,158,114,0.02)' }
            ])
          },
          markLine: {
            silent: true,
            symbol: 'none',
            label: { formatter: '达标线 60', color: '#c9761a', fontSize: 10, position: 'insideEndTop' },
            lineStyle: { color: '#e8912a', type: 'dashed', width: 1 },
            data: [{ yAxis: 60 }]
          }
        }
      ]
    };
  },

  renderChart() {
    if (!this.ready || !this.data.hasData) return;
    if (!this.chartComponent) {
      this.chartComponent = this.selectComponent('#trend-chart');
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

  switchItem(e) {
    const key = e.currentTarget.dataset.key;
    if (!key || key === this.data.activeKey) return;
    const option = this.data.itemOptions.filter(item => item.key === key)[0];
    this.setData(
      {
        activeKey: key,
        activeName: option ? option.name : '总分'
      },
      () => {
        this.refreshComputed();
      }
    );
  }
});
