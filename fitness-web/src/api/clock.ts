import { get } from './request'
import type { ClockQuery, ClockRecord, ClockStat, PageResult } from './types'

/** #32 GET /api/admin/clock 打卡记录分页列表 */
export function getClockRecordsApi(params: ClockQuery): Promise<PageResult<ClockRecord>> {
  return get<PageResult<ClockRecord>>('/admin/clock', params as unknown as Record<string, unknown>)
}

/** #33 GET /api/admin/clock/stat 打卡统计 */
export function getClockStatApi(): Promise<ClockStat> {
  return get<ClockStat>('/admin/clock/stat')
}
