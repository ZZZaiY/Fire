import { get, post } from './request'
import type { LoginForm, LoginResult, TeacherInfo } from './types'

/** #3 POST /api/auth/admin/login 教师登录 */
export function loginApi(data: LoginForm): Promise<LoginResult> {
  return post<LoginResult>('/auth/admin/login', data)
}

/** #4 POST /api/auth/logout 退出登录（token 版本号自增，旧 token 失效） */
export function logoutApi(): Promise<void> {
  return post<void>('/auth/logout')
}

/** #5 POST /api/auth/change-password 修改密码 */
export function changePasswordApi(data: { oldPassword: string; newPassword: string }): Promise<void> {
  return post<void>('/auth/change-password', data)
}

/** #6 GET /api/auth/me 当前登录用户信息 */
export function getMeApi(): Promise<TeacherInfo> {
  return get<TeacherInfo>('/auth/me')
}
