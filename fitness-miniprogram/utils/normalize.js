/**
 * 响应数据归一化
 *
 * 后端字段约定见执行书第 3 章（下划线转驼峰），此处对常见别名做兼容，
 * 页面只消费归一化后的结构，后续接口字段微调时只需改本文件。
 */
const { ITEMS, levelOf, levelClass, tagTheme, WEEKDAY_NAMES } = require('./const');
const { formatDate, semesterText, semesterShort, numberText, durationText } = require('./format');

function pick(source, keys, fallback) {
  if (!source) return fallback;
  for (let i = 0; i < keys.length; i += 1) {
    const value = source[keys[i]];
    if (value !== undefined && value !== null && value !== '') return value;
  }
  return fallback;
}

function toArray(data) {
  if (!data) return [];
  if (Array.isArray(data)) return data;
  if (Array.isArray(data.list)) return data.list;
  if (Array.isArray(data.records)) return data.records;
  if (Array.isArray(data.rows)) return data.rows;
  return [];
}

function formatItemValue(meta, rawValue) {
  if (rawValue === '' || rawValue === undefined || rawValue === null) return '--';
  if (meta.key === 'enduranceRun') return String(rawValue);
  const num = Number(rawValue);
  if (isNaN(num)) return String(rawValue);
  return meta.decimals === 0 ? String(Math.round(num)) : num.toFixed(meta.decimals);
}

/**
 * 单条成绩记录
 */
function normalizeRecord(raw) {
  if (!raw) return null;
  const totalScore = Number(pick(raw, ['totalScore', 'total_score', 'total'], 0)) || 0;
  const level = pick(raw, ['gradeLevel', 'grade_level', 'level'], levelOf(totalScore).name);

  const items = ITEMS.map(meta => {
    const rawValue = pick(raw, meta.valueKeys, '');
    const score = Number(pick(raw, meta.scoreKeys, 0)) || 0;
    return {
      key: meta.key,
      name: meta.name,
      unit: meta.unit,
      value: formatItemValue(meta, rawValue),
      score,
      scoreText: numberText(score, 0),
      weak: score > 0 && score < 60,
      percent: Math.max(0, Math.min(100, score))
    };
  });

  // 后端若直接返回 items 数组，则以数组中的分数为准
  if (Array.isArray(raw.items)) {
    raw.items.forEach(entry => {
      const key = entry.key || entry.itemKey || entry.item;
      const target = items.filter(item => item.key === key || item.name === entry.itemName)[0];
      if (target) {
        const score = Number(pick(entry, ['score'], target.score)) || 0;
        target.score = score;
        target.scoreText = numberText(score, 0);
        target.weak = score > 0 && score < 60;
        target.percent = Math.max(0, Math.min(100, score));
        if (entry.value !== undefined && entry.value !== null && entry.value !== '') {
          target.value = String(entry.value);
        }
      }
    });
  }

  const schoolYear = pick(raw, ['schoolYear', 'school_year'], '');
  const semester = Number(pick(raw, ['semester'], 1));
  const bmi = pick(raw, ['bmi'], '');

  return {
    id: pick(raw, ['id', 'recordId'], ''),
    studentNo: pick(raw, ['studentNo', 'student_no'], ''),
    schoolYear,
    semester,
    semesterText: semesterText(schoolYear, semester),
    semesterShort: semesterShort(schoolYear, semester),
    testDate: formatDate(pick(raw, ['testDate', 'test_date'], '')),
    grade: pick(raw, ['grade'], ''),
    className: pick(raw, ['className', 'class_name'], ''),
    college: pick(raw, ['college'], ''),
    gender: Number(pick(raw, ['gender'], 0)),
    height: pick(raw, ['height'], '--'),
    weight: pick(raw, ['weight'], '--'),
    bmi: bmi === '' ? '--' : numberText(bmi, 1),
    totalScore,
    totalScoreText: totalScore.toFixed(1),
    level,
    levelClass: levelClass(level),
    weakCount: items.filter(item => item.weak).length,
    items
  };
}

/**
 * 分页数据 → { total, list }
 */
function normalizePage(data) {
  const list = toArray(data).map(normalizeRecord);
  const total = Number(pick(data, ['total', 'totalCount'], 0)) || list.length;
  return { total, list };
}

/**
 * 趋势：优先取记录数组；兼容后端按学年返回序列的结构
 */
function normalizeTrend(data) {
  const records = toArray(data).map(normalizeRecord);
  if (records.length) return records;

  if (data && Array.isArray(data.totalScores)) {
    const years = data.schoolYears || data.labels || [];
    return data.totalScores.map((score, index) => {
      const label = years[index] || `第 ${index + 1} 次`;
      const matched = /^(\d{4}-\d{4})/.exec(label);
      return {
        id: `trend-${index}`,
        schoolYear: matched ? matched[1] : label,
        semester: 1,
        semesterText: label,
        semesterShort: label,
        testDate: '',
        totalScore: Number(score) || 0,
        totalScoreText: (Number(score) || 0).toFixed(1),
        level: levelOf(score).name,
        levelClass: levelClass(levelOf(score).name),
        items: []
      };
    });
  }
  return [];
}

function normalizeAnalysisItem(entry, fallbackScore) {
  const score = Number(pick(entry, ['score', 'itemScore'], fallbackScore)) || 0;
  const name = pick(entry, ['itemName', 'name', 'item'], '待提升项');
  return {
    key: pick(entry, ['key', 'itemKey'], ''),
    name,
    score,
    scoreText: numberText(score, 0),
    gap: score < 60 ? Number((60 - score).toFixed(1)) : 0,
    advice: pick(entry, ['advice', 'suggestion', 'tips'], ''),
    value: pick(entry, ['value'], '')
  };
}

/**
 * 体质分析结果
 */
function normalizeAnalysis(raw, record) {
  const source = raw || {};
  const normalizedRecord = normalizeRecord(source.record) || record || null;
  const poweredItems = normalizedRecord ? normalizedRecord.items : [];

  let weakItems = [];
  if (Array.isArray(source.weakItems)) {
    weakItems = source.weakItems.map(entry => normalizeAnalysisItem(entry));
  } else if (Array.isArray(source.items)) {
    weakItems = source.items
      .filter(entry => Number(pick(entry, ['score', 'itemScore'], 100)) < 60)
      .map(entry => normalizeAnalysisItem(entry));
  } else {
    weakItems = poweredItems
      .filter(item => item.score > 0 && item.score < 60)
      .map(item => ({
        key: item.key,
        name: item.name,
        score: item.score,
        scoreText: item.scoreText,
        gap: Number((60 - item.score).toFixed(1)),
        advice: '',
        value: item.value
      }));
  }

  const improveItems = poweredItems.filter(item => item.score >= 60 && item.score < 70);

  let suggestions = [];
  if (Array.isArray(source.suggestions)) {
    suggestions = source.suggestions.filter(Boolean);
  } else if (Array.isArray(source.adviceList)) {
    suggestions = source.adviceList.filter(Boolean);
  } else if (typeof source.advice === 'string' && source.advice) {
    suggestions = [source.advice];
  }
  weakItems.forEach(item => {
    if (!item.advice) return;
    const duplicated = suggestions.some(text => text.indexOf(item.advice) !== -1);
    if (!duplicated) {
      suggestions.push(`${item.name}：${item.advice}`);
    }
  });

  const totalScore = Number(pick(source, ['totalScore', 'total'], normalizedRecord ? normalizedRecord.totalScore : 0)) || 0;
  const level = pick(source, ['gradeLevel', 'level'], levelOf(totalScore).name);

  return {
    recordId: pick(source, ['recordId', 'record_id'], normalizedRecord ? normalizedRecord.id : ''),
    totalScore,
    totalScoreText: totalScore.toFixed(1),
    level,
    levelClass: levelClass(level),
    weakItems,
    improveItems,
    suggestions,
    summary: pick(source, ['summary', 'conclusion', 'desc'], ''),
    record: normalizedRecord
  };
}

function normalizeWeeklyPlan(weeklyPlan) {
  let plan = weeklyPlan;
  if (typeof plan === 'string') {
    try {
      plan = JSON.parse(plan);
    } catch (e) {
      return [];
    }
  }
  if (!plan) return [];
  const weekDays = plan.weekDays || plan.week_days || [];
  if (!Array.isArray(weekDays)) return [];
  return weekDays.map(day => ({
    day: Number(day.day) || 0,
    dayName: WEEKDAY_NAMES[Number(day.day)] || `第 ${Number(day.day) || 1} 天`,
    title: day.title || '训练安排',
    items: (Array.isArray(day.items) ? day.items : []).map(item => ({
      name: item.name || '',
      duration: Number(item.duration) || 0,
      sets: item.sets || ''
    }))
  }));
}

function normalizePlan(raw, index) {
  if (!raw) return null;
  const targetTag = pick(raw, ['targetTag', 'target_tag'], '综合');
  const theme = tagTheme(targetTag);
  return {
    id: pick(raw, ['id', 'planId'], ''),
    title: pick(raw, ['title', 'name'], '运动方案'),
    targetTag,
    theme,
    gender: pick(raw, ['gender'], 'ALL'),
    priority: Number(pick(raw, ['priority'], (index || 0) + 1)),
    reason: pick(raw, ['reason', 'matchReason', 'match_reason'], ''),
    intensity: pick(raw, ['intensity'], '中等'),
    durationMin: Number(pick(raw, ['durationMin', 'duration_min'], 0)) || 0,
    tips: pick(raw, ['tips', 'tip'], ''),
    weeklyPlan: normalizeWeeklyPlan(pick(raw, ['weeklyPlan', 'weekly_plan'], null))
  };
}

function normalizePlanList(data) {
  return toArray(data).map((item, index) => normalizePlan(item, index));
}

const FEELING_TEXT = { 1: '轻松', 2: '适中', 3: '吃力' };

function normalizeClockRecord(raw) {
  if (!raw) return null;
  const feelingValue = pick(raw, ['feeling'], '');
  const feelingText = typeof feelingValue === 'number' || /^\d$/.test(feelingValue)
    ? FEELING_TEXT[Number(feelingValue)] || '适中'
    : feelingValue;
  const clockDate = formatDate(pick(raw, ['clockDate', 'clock_date', 'date'], ''));
  return {
    id: pick(raw, ['id'], ''),
    planId: pick(raw, ['planId', 'plan_id'], ''),
    planTitle: pick(raw, ['planTitle', 'planName', 'plan_title'], '运动方案'),
    clockDate,
    duration: Number(pick(raw, ['duration'], 0)) || 0,
    feeling: Number(feelingValue) || 2,
    feelingText: feelingText || '适中',
    content: pick(raw, ['content'], ''),
    createTime: pick(raw, ['createTime', 'create_time'], '')
  };
}

function normalizeClockPage(data) {
  const list = toArray(data).map(normalizeClockRecord);
  const total = Number(pick(data, ['total', 'totalCount'], 0)) || list.length;
  return { total, list };
}

function normalizeClockStat(raw) {
  const source = raw || {};
  const totalDays = Number(pick(source, ['totalDays', 'totalClockDays', 'clockDays'], 0)) || 0;
  const totalDuration = Number(pick(source, ['totalDuration', 'totalMinutes'], 0)) || 0;
  return {
    totalDays,
    totalDuration,
    totalDurationText: durationText(totalDuration),
    continuousDays: Number(pick(source, ['continuousDays', 'continueDays', 'streakDays'], 0)) || 0,
    monthDays: Number(pick(source, ['monthDays', 'currentMonthDays', 'monthCount'], 0)) || 0,
    weekDays: Number(pick(source, ['weekDays', 'weekCount', 'last7Days'], 0)) || 0,
    lastClockDate: formatDate(pick(source, ['lastClockDate', 'lastDate'], '')),
    avgDuration: totalDays ? Math.round(totalDuration / totalDays) : 0
  };
}

function normalizeUser(raw) {
  if (!raw) return null;
  const name = pick(raw, ['name', 'realName', 'studentName'], '同学');
  const gender = Number(pick(raw, ['gender'], 0));
  return {
    id: pick(raw, ['id', 'studentId', 'userId'], ''),
    studentNo: pick(raw, ['studentNo', 'student_no'], ''),
    name,
    grade: pick(raw, ['grade'], ''),
    className: pick(raw, ['className', 'class_name'], ''),
    college: pick(raw, ['college'], ''),
    avatar: pick(raw, ['avatar'], ''),
    gender,
    genderText: gender === 1 ? '男' : gender === 2 ? '女' : '',
    initial: name ? name.slice(0, 1) : '体'
  };
}

module.exports = {
  pick,
  toArray,
  normalizeRecord,
  normalizePage,
  normalizeTrend,
  normalizeAnalysis,
  normalizePlan,
  normalizePlanList,
  normalizeClockRecord,
  normalizeClockPage,
  normalizeClockStat,
  normalizeUser
};
