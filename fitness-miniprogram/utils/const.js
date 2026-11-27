/**
 * 业务常量：体测项目、等级、打卡感受、方案标签
 */

// 体测七项：key 与后端字段一一对应
const ITEMS = [
  {
    key: 'bmi',
    name: 'BMI',
    unit: '',
    valueKeys: ['bmi'],
    scoreKeys: ['bmiScore'],
    decimals: 1
  },
  {
    key: 'vitalCapacity',
    name: '肺活量',
    unit: 'ml',
    valueKeys: ['vitalCapacity'],
    scoreKeys: ['vitalScore', 'vitalCapacityScore'],
    decimals: 0
  },
  {
    key: 'run50m',
    name: '50 米跑',
    unit: '秒',
    valueKeys: ['run50m', 'run50'],
    scoreKeys: ['run50mScore', 'run50Score'],
    decimals: 1
  },
  {
    key: 'standingJump',
    name: '立定跳远',
    unit: 'cm',
    valueKeys: ['standingJump', 'jump'],
    scoreKeys: ['jumpScore', 'standingJumpScore'],
    decimals: 0
  },
  {
    key: 'sitReach',
    name: '坐位体前屈',
    unit: 'cm',
    valueKeys: ['sitReach'],
    scoreKeys: ['sitReachScore'],
    decimals: 1
  },
  {
    key: 'strength',
    name: '力量项目',
    unit: '个',
    valueKeys: ['strengthValue', 'strength'],
    scoreKeys: ['strengthScore'],
    decimals: 0
  },
  {
    key: 'enduranceRun',
    name: '耐力跑',
    unit: '',
    valueKeys: ['enduranceRun'],
    scoreKeys: ['enduranceScore'],
    decimals: 0
  }
];

// 等级区间（与执行书 0.2 术语一致）
const LEVELS = [
  { min: 90, name: '优秀', className: 'badge-excellent' },
  { min: 80, name: '良好', className: 'badge-good' },
  { min: 60, name: '及格', className: 'badge-pass' },
  { min: -1, name: '不及格', className: 'badge-fail' }
];

function levelOf(score) {
  const value = Number(score);
  if (isNaN(value)) return LEVELS[3];
  for (let i = 0; i < LEVELS.length; i += 1) {
    if (value >= LEVELS[i].min) return LEVELS[i];
  }
  return LEVELS[3];
}

function levelClass(levelName) {
  const matched = LEVELS.filter(item => item.name === levelName)[0];
  return matched ? matched.className : 'badge-pass';
}

// 打卡感受：1 轻松 / 2 适中 / 3 吃力
const FEELINGS = [
  { value: 1, label: '轻松' },
  { value: 2, label: '适中' },
  { value: 3, label: '吃力' }
];

const WEEKDAY_NAMES = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日'];

// 方案标签配色
const TAG_THEMES = {
  BMI: { bg: '#eaf7f2', color: '#1f9e72' },
  肺活量: { bg: '#eaf3fe', color: '#2d8cf0' },
  '50米': { bg: '#f0ecfe', color: '#6f4ef2' },
  立定跳远: { bg: '#fdf3e6', color: '#c9761a' },
  坐位体前屈: { bg: '#e6f7f9', color: '#0e8f9e' },
  力量: { bg: '#fdecea', color: '#d9482f' },
  耐力: { bg: '#fdefe6', color: '#d96716' },
  综合: { bg: '#eef7f3', color: '#1f9e72' }
};

function tagTheme(tag) {
  return TAG_THEMES[tag] || { bg: '#eef2f6', color: '#5b6672' };
}

module.exports = {
  ITEMS,
  LEVELS,
  levelOf,
  levelClass,
  FEELINGS,
  WEEKDAY_NAMES,
  TAG_THEMES,
  tagTheme
};
