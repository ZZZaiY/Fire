import { get } from './request'
import type { ClassStatItem, GradeStatItem, OverviewStat } from './types'

/**
 * 统计接口契约（docs/api-overview.md #29–#31）：
 * - #29 返回 OverviewVO 对象，schoolYear 可省略，默认最新学年
 * - #30 / #31 返回 List<ClassStatVO> / List<GradeStatVO>（直接是数组）
 * 这里保留一层包裹形态兼容，仅作防御，页面统一用 toStatList() 归一化。
 */
export type StatListResponse<T> = T[] | { list?: T[]; classes?: T[]; grades?: T[]; items?: T[] }

/** #29 GET /api/admin/stat/overview 总览统计；schoolYear 省略时后端取最新学年 */
export function getOverviewApi(schoolYear?: string): Promise<OverviewStat> {
  return get<OverviewStat>('/admin/stat/overview', schoolYear ? { schoolYear } : undefined)
}

/** #30 GET /api/admin/stat/class 班级统计（按快照字段 GROUP BY） */
export function getClassStatApi(schoolYear: string): Promise<StatListResponse<ClassStatItem>> {
  return get<StatListResponse<ClassStatItem>>('/admin/stat/class', { schoolYear })
}

/** #31 GET /api/admin/stat/grade 年级统计（按快照字段 GROUP BY） */
export function getGradeStatApi(schoolYear: string): Promise<StatListResponse<GradeStatItem>> {
  return get<StatListResponse<GradeStatItem>>('/admin/stat/grade', { schoolYear })
}
