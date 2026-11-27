import { del, download, get, post, put, upload } from './request'
import type { FitnessRecord, ImportResult, PageResult, ScoreForm, ScoreQuery } from './types'

/** #22 GET /api/admin/scores 成绩分页列表 */
export function getScoresApi(params: ScoreQuery): Promise<PageResult<FitnessRecord>> {
  return get<PageResult<FitnessRecord>>('/admin/scores', params as unknown as Record<string, unknown>)
}

/** #23 POST /api/admin/scores 录入成绩（快照字段由后端从学生表写入） */
export function createScoreApi(data: ScoreForm): Promise<void> {
  return post<void>('/admin/scores', data)
}

/** #24 PUT /api/admin/scores/{id} 修改成绩 */
export function updateScoreApi(data: ScoreForm): Promise<void> {
  const { id, ...body } = data
  return put<void>(`/admin/scores/${id}`, body)
}

/** #25 DELETE /api/admin/scores/{id} 删除成绩 */
export function deleteScoreApi(id: number): Promise<void> {
  return del<void>(`/admin/scores/${id}`)
}

/** #26 GET /api/admin/scores/template 下载成绩导入模板 */
export function downloadScoreTemplateApi(): Promise<Blob> {
  return download('/admin/scores/template')
}

/** #27 POST /api/admin/scores/import 成绩 Excel 导入（实测错误行：row/field/value/message） */
export function importScoresApi(file: File): Promise<ImportResult> {
  return upload<ImportResult>('/admin/scores/import', file)
}

/** #28 GET /api/admin/scores/export 导出成绩（按当前筛选条件导出全部数据） */
export function exportScoresApi(params: Omit<ScoreQuery, 'pageNum' | 'pageSize'>): Promise<Blob> {
  return download('/admin/scores/export', params as unknown as Record<string, unknown>)
}
