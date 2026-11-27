/**
 * 展示层格式化工具
 */

function pad2(value) {
  return value < 10 ? `0${value}` : `${value}`;
}

/**
 * 任意日期值 → YYYY-MM-DD
 */
function formatDate(value) {
  if (!value) return '';
  if (typeof value === 'string') return value.slice(0, 10).replace(/\//g, '-');
  const date = new Date(value);
  if (isNaN(date.getTime())) return '';
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`;
}

function todayString() {
  return formatDate(new Date());
}

/**
 * 2025-2026 + 1 → 2025-2026 学年 第 1 学期
 */
function semesterText(schoolYear, semester) {
  if (!schoolYear) return '';
  const term = Number(semester) === 2 ? '第 2 学期' : '第 1 学期';
  return `${schoolYear} 学年 ${term}`;
}

/**
 * 2025-2026 + 1 → 25-26-1（图表横轴用，尽量短）
 */
function semesterShort(schoolYear, semester) {
  if (!schoolYear) return '';
  const parts = String(schoolYear).split('-');
  const short = parts.length === 2 ? `${parts[0].slice(2)}-${parts[1].slice(2)}` : String(schoolYear);
  return `${short}-${Number(semester) === 2 ? 2 : 1}`;
}

/**
 * 数值展示：去掉多余小数位
 */
function numberText(value, decimals) {
  const num = Number(value);
  if (isNaN(num)) return '--';
  if (decimals === undefined || decimals === null) {
    return Number.isInteger(num) ? String(num) : num.toFixed(1);
  }
  return num.toFixed(decimals);
}

function durationText(minutes) {
  const value = Number(minutes) || 0;
  if (value < 60) return `${value} 分钟`;
  const hour = Math.floor(value / 60);
  const rest = value % 60;
  return rest ? `${hour} 小时 ${rest} 分` : `${hour} 小时`;
}

function greeting() {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 11) return '早上好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  return '晚上好';
}

module.exports = {
  pad2,
  formatDate,
  todayString,
  semesterText,
  semesterShort,
  numberText,
  durationText,
  greeting
};
