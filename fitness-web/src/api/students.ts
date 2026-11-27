import { del, download, get, post, put, upload } from './request'
import type { ImportResult, PageResult, Student, StudentForm, StudentQuery } from './types'

/** #16 GET /api/admin/students 学生分页列表 */
export function getStudentsApi(params: StudentQuery): Promise<PageResult<Student>> {
  return get<PageResult<Student>>('/admin/students', params as unknown as Record<string, unknown>)
}

/** #17 POST /api/admin/students 新增学生 */
export function createStudentApi(data: StudentForm): Promise<void> {
  return post<void>('/admin/students', data)
}

/** #18 PUT /api/admin/students/{id} 修改学生（不回溯更新成绩快照字段） */
export function updateStudentApi(data: StudentForm): Promise<void> {
  const { id, ...body } = data
  return put<void>(`/admin/students/${id}`, body)
}

/** #19 DELETE /api/admin/students/{id} 删除学生 */
export function deleteStudentApi(id: number): Promise<void> {
  return del<void>(`/admin/students/${id}`)
}

/** #20 GET /api/admin/students/template 下载学生导入模板 */
export function downloadStudentTemplateApi(): Promise<Blob> {
  return download('/admin/students/template')
}

/** #21 POST /api/admin/students/import 学生 Excel 导入 */
export function importStudentsApi(file: File): Promise<ImportResult> {
  return upload<ImportResult>('/admin/students/import', file)
}
