import { defineStore } from 'pinia'
import { getMeApi, loginApi, logoutApi } from '@/api/auth'
import { clearAuthStorage, getToken } from '@/api/request'
import { TEACHER_ROLE, TOKEN_KEY, USER_KEY } from '@/config'
import type { LoginForm, LoginResult, TeacherInfo } from '@/api/types'

interface UserState {
  token: string
  info: TeacherInfo | null
  role: string
}

function readCachedInfo(): TeacherInfo | null {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null') as TeacherInfo | null
  } catch {
    return null
  }
}

const cached = readCachedInfo()

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: getToken(),
    info: cached,
    role: cached?.role || (getToken() ? TEACHER_ROLE : '')
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isTeacher: (state) => !state.role || state.role === TEACHER_ROLE,
    displayName: (state) => state.info?.name || state.info?.username || '教师',
    username: (state) => state.info?.username || '',
    userId: (state) => state.info?.id ?? state.info?.userId ?? null
  },

  actions: {
    /** 教师登录：保存 token 后调用 /auth/me 校准用户信息 */
    async login(form: LoginForm) {
      const res = (await loginApi(form)) as unknown as LoginResult | string
      const token = typeof res === 'string' ? res : res?.token || res?.accessToken
      if (!token) {
        throw new Error('登录响应缺少 token，请检查后端登录接口返回结构')
      }
      this.setToken(token)
      if (typeof res === 'object' && res) {
        this.setInfo({
          userId: res.userId,
          username: res.username,
          name: res.name,
          role: res.role
        })
      }
      await this.fetchMe()
    },

    /** 拉取当前登录教师信息（接口 #6） */
    async fetchMe() {
      const info = await getMeApi()
      this.setInfo(info)
    },

    setToken(token: string) {
      this.token = token
      localStorage.setItem(TOKEN_KEY, token)
    },

    setInfo(info: TeacherInfo) {
      this.info = { ...(this.info || {}), ...info }
      this.role = this.info?.role || TEACHER_ROLE
      localStorage.setItem(USER_KEY, JSON.stringify(this.info))
    },

    /** 退出登录：通知后端使 token 版本号自增，本地立即清理 */
    async logout() {
      try {
        if (this.token) await logoutApi()
      } catch {
        // 退出接口失败不阻塞本地清理
      } finally {
        this.clear()
      }
    },

    clear() {
      this.token = ''
      this.info = null
      this.role = ''
      clearAuthStorage()
    }
  }
})
