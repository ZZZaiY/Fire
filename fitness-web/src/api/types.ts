/**
 * 与后端约定的数据类型。
 * 字段依据《开发执行书》第 3 章表结构（下划线转驼峰）与第 7 章接口清单推导；
 * 后端如有个别字段差异，只需调整本文件与 src/api/*.ts，页面无需改动。
 */

/** 统一响应体 {code,msg,data} */
export interface ApiResult<T = unknown> {
  code: number
  msg: string
  data: T
}

/** 统一分页体 {total,list,pageNum,pageSize} */
export interface PageResult<T> {
  total: number
  list: T[]
  pageNum: number
  pageSize: number
}

/** 通用分页查询参数 */
export interface PageQuery {
  pageNum: number
  pageSize: number
  /** 学号 / 姓名模糊搜索 */
  keyword?: string
}

/** 登录请求体（接口 #3） */
export interface LoginForm {
  username: string
  password: string
}

/** 登录返回（接口 #3，实测：{token,tokenType,expiresIn,userId,role,name,...}） */
export interface LoginResult {
  token?: string
  accessToken?: string
  tokenType?: string
  expiresIn?: number
  userId?: number
  username?: string
  name?: string
  role?: string
  studentNo?: string | null
  needBind?: boolean
}

/** 当前登录教师信息（接口 #6，实测姓名字段为 name） */
export interface TeacherInfo {
  id?: number
  userId?: number
  username?: string
  name?: string
  phone?: string
  role?: string
  avatar?: string | null
  status?: number
}

/** 学生（t_student） */
export interface Student {
  id: number
  studentNo: string
  name: string
  gender: 1 | 2
  grade: string
  className: string
  college?: string | null
  /** 是否已绑定微信（后端只返回布尔值，不返回 openid） */
  openidBound?: boolean
  status: number
  createTime?: string
}

/** 学生新增 / 编辑表单（接口 #17 / #18） */
export interface StudentForm {
  id?: number
  studentNo: string
  name: string
  gender: 1 | 2
  grade: string
  className: string
  college?: string
  status: number
}

export interface StudentQuery extends PageQuery {
  grade?: string
  className?: string
  college?: string
  status?: number | ''
}

/** 体测成绩记录（t_fitness_record，快照字段 grade/className/college 录入后不变） */
export interface FitnessRecord {
  id: number
  studentId: number
  studentNo: string
  /** 后端返回姓名用 name，不是 studentName */
  name: string
  schoolYear: string
  semester: 1 | 2
  testDate?: string
  /** 快照字段 */
  grade: string
  /** 快照字段 */
  className: string
  /** 快照字段 */
  college?: string
  gender?: 1 | 2

  height?: number
  weight?: number
  bmi?: number
  bmiScore?: number

  vitalCapacity?: number
  vitalScore?: number
  run50m?: number
  run50Score?: number
  standingJump?: number
  jumpScore?: number
  sitReach?: number
  sitReachScore?: number
  strengthValue?: number
  strengthScore?: number
  /** 耐力跑，格式 mm:ss */
  enduranceRun?: string
  enduranceSeconds?: number
  enduranceScore?: number

  totalScore?: number
  gradeLevel?: string
  recorderId?: number
  createTime?: string
}

/** 成绩录入 / 修改表单（接口 #23 / #24），分值由后端按评分表计算 */
export interface ScoreForm {
  id?: number
  studentId?: number
  /** 后端以学号定位学生，新增/修改必填（实测缺省会返回“学号不能为空”） */
  studentNo: string
  schoolYear: string
  semester: 1 | 2
  testDate?: string
  height?: number
  weight?: number
  vitalCapacity?: number
  run50m?: number
  standingJump?: number
  sitReach?: number
  strengthValue?: number
  enduranceRun?: string
}

export interface ScoreQuery extends PageQuery {
  schoolYear?: string
  semester?: number | ''
  grade?: string
  className?: string
}

/**
 * Excel 导入错误行（#21 / #27 权威契约，docs/api-overview.md 8.4）。
 * row 为 Excel 物理行号；studentNo 可能为 null；field 为数据库字段名（需前端映射中文列名）；msg 为错误原因。
 */
export interface ImportErrorRow {
  row: number
  studentNo?: string | null
  field: string
  msg: string
}

/**
 * Excel 导入结果。
 * #21 学生导入为部分成功（合法行入库）；#27 成绩导入为整批原子（有错时 success=0）。
 */
export interface ImportResult {
  total: number
  success: number
  failed: number
  errors: ImportErrorRow[]
  warnings?: string[]
}

/** 统计：年级分布项（#29 gradeDistribution，rate 为 0~1 两位小数） */
export interface GradeDistributionItem {
  grade: string
  count: number
  rate: number
}

/** 统计：成绩等级四档人数（#29 levelDistribution） */
export interface LevelDistribution {
  excellent: number
  good: number
  pass: number
  fail: number
}

/** 统计：总览（接口 #29 最终契约；rate 字段为 0~1 两位小数） */
export interface OverviewStat {
  schoolYear?: string
  studentTotal?: number
  testedCount?: number
  untestedCount?: number
  recordCount?: number
  classCount?: number
  collegeCount?: number
  avgScore?: number
  maxScore?: number
  minScore?: number
  excellentCount?: number
  goodCount?: number
  passCount?: number
  failCount?: number
  /** 0~1，两位小数（与 #30/#31 的 0~100 口径不同） */
  excellentRate?: number
  goodRate?: number
  passRate?: number
  failRate?: number
  /** 成绩等级四档人数，用于等级饼图 */
  levelDistribution?: LevelDistribution
  /** 年级分布（按成绩快照 grade 分组，rate 为 0~1） */
  gradeDistribution?: GradeDistributionItem[]
  /** 全部打卡记录数（实时查询） */
  clockTotal?: number
  [key: string]: unknown
}

/** 统计：班级维度（接口 #30，契约返回 List<ClassStatVO>） */
export interface ClassStatItem {
  className: string
  college?: string
  grade?: string
  studentCount?: number
  recordCount?: number
  avgScore?: number
  maxScore?: number
  minScore?: number
  passRate?: number
  excellentRate?: number
  excellentCount?: number
  goodCount?: number
  passCount?: number
  failCount?: number
  [key: string]: unknown
}

/** 统计：年级维度（接口 #31） */
export interface GradeStatItem {
  grade: string
  studentCount?: number
  recordCount?: number
  avgScore?: number
  maxScore?: number
  minScore?: number
  passRate?: number
  excellentRate?: number
  excellentCount?: number
  goodCount?: number
  passCount?: number
  failCount?: number
  [key: string]: unknown
}

/** 打卡记录（t_clock_record，教师端接口 #32，实测姓名字段为 name） */
export interface ClockRecord {
  id: number
  studentId: number
  planId: number
  studentNo?: string
  name?: string
  className?: string
  planTitle?: string
  clockDate: string
  duration?: number
  /** 1 轻松 2 适中 3 吃力 */
  feeling?: number
  content?: string
  createTime?: string
}

export interface ClockQuery extends PageQuery {
  className?: string
  startDate?: string
  endDate?: string
}

/** 打卡统计（接口 #33） */
export interface ClockClassStat {
  className: string
  clockCount: number
  studentCount: number
  totalDuration: number
}

/** 近 7 天打卡趋势项（含今天、缺日补 0、升序） */
export interface ClockDailyTrendItem {
  date: string
  count: number
}

/** 运动方案打卡分布项（按打卡次数降序） */
export interface ClockPlanDistributionItem {
  planId: number
  planTitle: string
  count: number
}

export interface ClockStat {
  totalRecords?: number
  studentCount?: number
  avgDuration?: number
  totalDuration?: number
  todayRecords?: number
  classStats?: ClockClassStat[]
  dailyTrend?: ClockDailyTrendItem[]
  planDistribution?: ClockPlanDistributionItem[]
  [key: string]: unknown
}
