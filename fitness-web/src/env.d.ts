/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<Record<string, unknown>, Record<string, unknown>, unknown>
  export default component
}

interface ImportMetaEnv {
  /** 后端接口基地址，默认 /api（开发环境由 Vite 代理转发） */
  readonly VITE_API_BASE_URL?: string
  /** 请求超时时间（毫秒） */
  readonly VITE_API_TIMEOUT?: string
  /** 开发环境代理目标，仅 vite.config.ts 使用 */
  readonly VITE_PROXY_TARGET?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
