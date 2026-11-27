/**
 * 全局配置：后端地址、超时、本地存储键。
 * 接口基地址集中在环境变量 VITE_API_BASE_URL，默认 /api（开发环境由 Vite 代理转发到 8080）。
 * 后端接口契约见《开发执行书》第 7 章，路径定义在 src/api/*.ts，修改接口地址无需改动页面代码。
 */
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api'

export const REQUEST_TIMEOUT = Number(import.meta.env.VITE_API_TIMEOUT || 20000)

export const TOKEN_KEY = 'fitness_web_token'
export const USER_KEY = 'fitness_web_user'

export const APP_TITLE = '学生体测成绩统计与运动指导系统'

/** 教师角色标识（执行书 0.1：不区分 ADMIN 与 TEACHER） */
export const TEACHER_ROLE = 'TEACHER'
