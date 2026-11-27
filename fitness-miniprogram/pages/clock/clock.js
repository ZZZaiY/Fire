const api = require('../../utils/api');
const { todayString } = require('../../utils/format');
const { FEELINGS } = require('../../utils/const');

function clamp(value, min, max) {
  const num = Number(value) || 0;
  if (num < min) return min;
  if (num > max) return max;
  return Math.round(num);
}

Page({
  data: {
    today: todayString(),
    plans: [],
    planNames: [],
    planIndex: 0,
    selectedPlan: null,
    planTitle: '',
    duration: 30,
    quickDurations: [15, 20, 30, 45],
    feelings: FEELINGS,
    feeling: 2,
    content: '',
    submitting: false
  },

  onLoad(options) {
    if (!getApp().requireLogin()) return;
    this.presetId = options.planId || '';
    const title = options.planTitle ? decodeURIComponent(options.planTitle) : '';
    this.setData({ planTitle: title, today: todayString() });
    this.loadPlans();
  },

  loadPlans() {
    api
      .getPlans()
      .then(plans => {
        const list = (plans || []).slice().sort((a, b) => a.priority - b.priority);
        let index = 0;
        if (this.presetId) {
          for (let i = 0; i < list.length; i += 1) {
            if (String(list[i].id) === String(this.presetId)) {
              index = i;
              break;
            }
          }
        }
        const selected = list[index] || null;
        const duration = selected && selected.durationMin ? selected.durationMin : this.data.duration;
        this.setData({
          plans: list,
          planNames: list.map(item => item.title),
          planIndex: index,
          selectedPlan: selected,
          duration
        });
      })
      .catch(() => {
        // 方案列表不可用时，仍允许按传入的方案打卡
        if (this.presetId) {
          this.setData({
            selectedPlan: { id: this.presetId, title: this.data.planTitle || '运动方案' }
          });
        }
      });
  },

  onPlanChange(e) {
    const index = Number(e.detail.value) || 0;
    const selected = this.data.plans[index] || null;
    this.setData({
      planIndex: index,
      selectedPlan: selected,
      duration: selected && selected.durationMin ? selected.durationMin : this.data.duration
    });
  },

  minus() {
    this.setData({ duration: clamp(this.data.duration - 5, 1, 300) });
  },

  plus() {
    this.setData({ duration: clamp(this.data.duration + 5, 1, 300) });
  },

  onDurationInput(e) {
    const raw = e.detail.value;
    this.setData({ duration: raw === '' ? '' : Number(raw) });
  },

  pickDuration(e) {
    this.setData({ duration: Number(e.currentTarget.dataset.value) || 0 });
  },

  pickFeeling(e) {
    this.setData({ feeling: Number(e.currentTarget.dataset.value) || 2 });
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value });
  },

  submit() {
    if (this.data.submitting) return;
    const plan = this.data.selectedPlan;
    if (!plan || !plan.id) {
      wx.showToast({ title: '请选择运动方案', icon: 'none' });
      return;
    }
    const duration = clamp(this.data.duration, 1, 300);
    if (!duration) {
      wx.showToast({ title: '请填写运动时长', icon: 'none' });
      return;
    }

    this.setData({ submitting: true, duration });
    api
      .clock({
        planId: plan.id,
        duration,
        feeling: this.data.feeling,
        content: this.data.content
      })
      .then(() => {
        wx.showToast({ title: '打卡成功', icon: 'success', duration: 900 });
        setTimeout(() => {
          wx.redirectTo({ url: '/pages/clock/records' });
        }, 800);
      })
      .catch(() => {
        this.setData({ submitting: false });
      });
  }
});
