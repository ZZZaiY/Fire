/**
 * 开发期 Mock 数据
 * 数据结构与后端第 7 章接口返回保持一致（驼峰命名）
 */

const student = {
  id: 1001,
  studentNo: '2023001',
  name: '张伟',
  gender: 1,
  grade: '大三',
  className: '软件工程2301',
  college: '计算机学院',
  avatar: ''
};

// 绑定校验用（仅演示学号，姓名需完全一致）
const students = [student];

/**
 * 5 次体测成绩：从不及格逐步提升到及格，便于演示趋势
 */
const records = [
  {
    id: 1,
    studentId: 1001,
    studentNo: '2023001',
    schoolYear: '2024-2025',
    semester: 1,
    testDate: '2024-11-15',
    grade: '大一',
    className: '软件工程2301',
    college: '计算机学院',
    gender: 1,
    height: 175,
    weight: 88.6,
    bmi: 28.9,
    bmiScore: 60,
    vitalCapacity: 3100,
    vitalScore: 60,
    run50m: 8.9,
    run50Score: 62,
    standingJump: 212,
    jumpScore: 62,
    sitReach: 5.1,
    sitReachScore: 62,
    strengthValue: 5,
    strengthScore: 60,
    enduranceRun: '4:50',
    enduranceSeconds: 290,
    enduranceScore: 50,
    totalScore: 58.8,
    gradeLevel: '不及格'
  },
  {
    id: 2,
    studentId: 1001,
    studentNo: '2023001',
    schoolYear: '2024-2025',
    semester: 2,
    testDate: '2025-05-16',
    grade: '大一',
    className: '软件工程2301',
    college: '计算机学院',
    gender: 1,
    height: 175,
    weight: 82.3,
    bmi: 26.9,
    bmiScore: 80,
    vitalCapacity: 3700,
    vitalScore: 70,
    run50m: 7.9,
    run50Score: 72,
    standingJump: 232,
    jumpScore: 72,
    sitReach: 13.4,
    sitReachScore: 72,
    strengthValue: 9,
    strengthScore: 68,
    enduranceRun: '4:55',
    enduranceSeconds: 295,
    enduranceScore: 50,
    totalScore: 68.1,
    gradeLevel: '及格'
  },
  {
    id: 3,
    studentId: 1001,
    studentNo: '2023001',
    schoolYear: '2025-2026',
    semester: 1,
    testDate: '2025-11-18',
    grade: '大二',
    className: '软件工程2301',
    college: '计算机学院',
    gender: 1,
    height: 176,
    weight: 76.5,
    bmi: 24.7,
    bmiScore: 80,
    vitalCapacity: 4300,
    vitalScore: 80,
    run50m: 7.7,
    run50Score: 74,
    standingJump: 240,
    jumpScore: 76,
    sitReach: 14.8,
    sitReachScore: 74,
    strengthValue: 11,
    strengthScore: 72,
    enduranceRun: '4:58',
    enduranceSeconds: 298,
    enduranceScore: 50,
    totalScore: 71.0,
    gradeLevel: '及格'
  },
  {
    id: 4,
    studentId: 1001,
    studentNo: '2023001',
    schoolYear: '2025-2026',
    semester: 2,
    testDate: '2026-05-20',
    grade: '大二',
    className: '软件工程2301',
    college: '计算机学院',
    gender: 1,
    height: 176,
    weight: 72.8,
    bmi: 23.5,
    bmiScore: 100,
    vitalCapacity: 4180,
    vitalScore: 78,
    run50m: 7.5,
    run50Score: 76,
    standingJump: 244,
    jumpScore: 78,
    sitReach: 16.5,
    sitReachScore: 78,
    strengthValue: 11,
    strengthScore: 72,
    enduranceRun: '4:52',
    enduranceSeconds: 292,
    enduranceScore: 50,
    totalScore: 74.7,
    gradeLevel: '及格'
  },
  {
    id: 5,
    studentId: 1001,
    studentNo: '2023001',
    schoolYear: '2026-2027',
    semester: 1,
    testDate: '2026-11-12',
    grade: '大三',
    className: '软件工程2301',
    college: '计算机学院',
    gender: 1,
    height: 176,
    weight: 70.2,
    bmi: 22.7,
    bmiScore: 100,
    vitalCapacity: 4320,
    vitalScore: 80,
    run50m: 7.3,
    run50Score: 78,
    standingJump: 252,
    jumpScore: 80,
    sitReach: 18.5,
    sitReachScore: 80,
    strengthValue: 13,
    strengthScore: 68,
    enduranceRun: '4:35',
    enduranceSeconds: 275,
    enduranceScore: 50,
    totalScore: 75.4,
    gradeLevel: '及格'
  }
];

const plans = [
  {
    id: 1,
    title: '耐力提升 · 校园慢跑计划',
    targetTag: '耐力',
    gender: '男',
    minScore: 0,
    maxScore: 59,
    priority: 1,
    intensity: '中等',
    durationMin: 30,
    tips: '跑前热身 5 分钟、跑后拉伸 10 分钟；如出现胸闷、头晕请立即停止并告知老师。',
    weeklyPlan: {
      weekDays: [
        {
          day: 1,
          title: '有氧基础',
          items: [
            { name: '慢跑', duration: 20, sets: '1 组' },
            { name: '拉伸放松', duration: 10, sets: '1 组' }
          ]
        },
        {
          day: 3,
          title: '间歇训练',
          items: [
            { name: '快走 2 分钟 + 慢跑 3 分钟', duration: 25, sets: '5 组' },
            { name: '核心训练', duration: 10, sets: '2 组' }
          ]
        },
        {
          day: 5,
          title: '耐力巩固',
          items: [{ name: '匀速慢跑', duration: 30, sets: '1 组' }]
        },
        {
          day: 7,
          title: '主动恢复',
          items: [
            { name: '快走', duration: 20, sets: '1 组' },
            { name: '下肢拉伸', duration: 10, sets: '1 组' }
          ]
        }
      ]
    }
  },
  {
    id: 2,
    title: '力量强化 · 核心与下肢',
    targetTag: '力量',
    gender: '男',
    minScore: 0,
    maxScore: 69,
    priority: 2,
    intensity: '中等偏上',
    durationMin: 25,
    tips: '动作宁慢勿快，保持呼吸节奏；每组之间休息 60 秒，隔天训练给肌肉恢复时间。',
    weeklyPlan: {
      weekDays: [
        {
          day: 2,
          title: '下肢力量',
          items: [
            { name: '深蹲', duration: 15, sets: '4 组 × 12 次' },
            { name: '弓步蹲', duration: 10, sets: '3 组 × 10 次' }
          ]
        },
        {
          day: 4,
          title: '核心稳定',
          items: [
            { name: '平板支撑', duration: 10, sets: '3 组 × 40 秒' },
            { name: '仰卧举腿', duration: 10, sets: '3 组 × 12 次' }
          ]
        },
        {
          day: 6,
          title: '爆发力',
          items: [
            { name: '深蹲跳', duration: 12, sets: '3 组 × 10 次' },
            { name: '提踵', duration: 8, sets: '3 组 × 15 次' }
          ]
        }
      ]
    }
  },
  {
    id: 3,
    title: '保持型综合方案',
    targetTag: '综合',
    gender: 'ALL',
    minScore: 60,
    maxScore: 100,
    priority: 3,
    intensity: '中等',
    durationMin: 30,
    tips: '当前各项均已达标，保持每周 3 次运动的节奏，注意劳逸结合与规律作息。',
    weeklyPlan: {
      weekDays: [
        {
          day: 1,
          title: '有氧 + 柔韧',
          items: [
            { name: '慢跑', duration: 20, sets: '1 组' },
            { name: '全身拉伸', duration: 10, sets: '1 组' }
          ]
        },
        {
          day: 3,
          title: '力量维持',
          items: [
            { name: '自重深蹲', duration: 12, sets: '3 组 × 15 次' },
            { name: '俯卧撑', duration: 10, sets: '3 组 × 12 次' }
          ]
        },
        {
          day: 5,
          title: '兴趣运动',
          items: [{ name: '羽毛球 / 篮球等球类运动', duration: 40, sets: '1 组' }]
        }
      ]
    }
  }
];

const ADVICE = {
  bmi: '控制体重在 17.9~23.9 的正常区间，每周至少 3 次有氧运动，每次 30 分钟以上。',
  vitalCapacity: '每周 3 次游泳、跳绳或深呼吸训练，逐步提高肺通气效率。',
  run50m: '加入 30 米冲刺与起跑反应练习，每周 2~3 组，提高下肢爆发力。',
  standingJump: '深蹲跳、跳箱练习每周 3 组，每组 8~12 次，注意落地缓冲。',
  sitReach: '每天睡前做 3 组静态拉伸，每组保持 30 秒，改善腘绳肌柔韧性。',
  strength: '引体向上 / 仰卧起坐循序渐进，每周 3 次，隔天训练给肌肉恢复时间。',
  enduranceRun: '采用「慢跑 + 快走」间歇训练，每周 3 次，从 20 分钟起步逐步加到 30 分钟。'
};

const ITEM_NAME = {
  bmi: 'BMI',
  vitalCapacity: '肺活量',
  run50m: '50 米跑',
  standingJump: '立定跳远',
  sitReach: '坐位体前屈',
  strength: '力量项目',
  enduranceRun: '耐力跑'
};

/**
 * 依据成绩记录生成分析结果（模拟后端 AnalysisService）
 */
function buildAnalysis(record) {
  const weakItems = [];
  const items = [
    { key: 'bmi', score: record.bmiScore, value: record.bmi },
    { key: 'vitalCapacity', score: record.vitalScore, value: `${record.vitalCapacity} ml` },
    { key: 'run50m', score: record.run50Score, value: `${record.run50m} 秒` },
    { key: 'standingJump', score: record.jumpScore, value: `${record.standingJump} cm` },
    { key: 'sitReach', score: record.sitReachScore, value: `${record.sitReach} cm` },
    { key: 'strength', score: record.strengthScore, value: `${record.strengthValue} 个` },
    { key: 'enduranceRun', score: record.enduranceScore, value: record.enduranceRun }
  ];

  items
    .filter(item => item.score > 0 && item.score < 60)
    .sort((a, b) => a.score - b.score)
    .forEach(item => {
      weakItems.push({
        itemKey: item.key,
        itemName: ITEM_NAME[item.key],
        score: item.score,
        value: item.value,
        advice: ADVICE[item.key]
      });
    });

  const suggestions = weakItems.map(item => `${item.itemName}：${item.advice}`);
  if (!weakItems.length) {
    suggestions.push('各项成绩均已达标，保持每周 3 次运动的节奏即可。');
    suggestions.push('可尝试球类、游泳等兴趣项目，提升运动乐趣与持续性。');
  } else {
    suggestions.push('薄弱项建议每周安排 2~3 次针对性训练，坚持 6 周后复测。');
  }

  return {
    recordId: record.id,
    totalScore: record.totalScore,
    gradeLevel: record.gradeLevel,
    weakItems,
    suggestions,
    summary: weakItems.length
      ? `本次体测总分 ${record.totalScore} 分，有 ${weakItems.length} 项未达标，优先改善${weakItems[0].itemName}。`
      : `本次体测总分 ${record.totalScore} 分，各项均已达标，继续保持。`,
    record
  };
}

function pad2(value) {
  return value < 10 ? `0${value}` : `${value}`;
}

function daysAgo(offset) {
  const date = new Date();
  date.setDate(date.getDate() - offset);
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`;
}

/**
 * 生成一份全新的演示数据（首次启动 / 重置时调用）
 */
function createSeed() {
  const clockRecords = [
    { id: 1, planId: 1, planTitle: plans[0].title, clockDate: daysAgo(16), duration: 30, feeling: 2, content: '操场慢跑 3 公里，配速比上周稳定' },
    { id: 2, planId: 2, planTitle: plans[1].title, clockDate: daysAgo(13), duration: 25, feeling: 2, content: '深蹲 4 组 + 平板支撑 3 组' },
    { id: 3, planId: 1, planTitle: plans[0].title, clockDate: daysAgo(10), duration: 25, feeling: 3, content: '间歇跑 5 组，最后一组有点吃力' },
    { id: 4, planId: 2, planTitle: plans[1].title, clockDate: daysAgo(8), duration: 20, feeling: 1, content: '力量训练，状态不错' },
    { id: 5, planId: 1, planTitle: plans[0].title, clockDate: daysAgo(6), duration: 30, feeling: 2, content: '匀速慢跑 30 分钟' },
    { id: 6, planId: 1, planTitle: plans[0].title, clockDate: daysAgo(4), duration: 30, feeling: 2, content: '慢跑 3.2 公里' },
    { id: 7, planId: 2, planTitle: plans[1].title, clockDate: daysAgo(2), duration: 22, feeling: 2, content: '核心训练 3 组' },
    { id: 8, planId: 1, planTitle: plans[0].title, clockDate: daysAgo(1), duration: 30, feeling: 2, content: '慢跑 + 拉伸，感觉轻松' },
    { id: 9, planId: 2, planTitle: plans[1].title, clockDate: daysAgo(0), duration: 18, feeling: 1, content: '今天状态轻松，完成基础组数' }
  ];

  return {
    bound: false,
    records: JSON.parse(JSON.stringify(records)),
    clockRecords,
    nextClockId: 10
  };
}

module.exports = {
  student,
  students,
  records,
  plans,
  buildAnalysis,
  createSeed,
  daysAgo
};
