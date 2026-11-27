import type { StatListResponse } from '@/api/stat'

export const GRADE_OPTIONS = ['大一', '大二', '大三', '大四']

export const SEMESTER_OPTIONS = [
  { label: '第一学期', value: 1 },
  { label: '第二学期', value: 2 }
]

/** 等级标签配色 */
export const GRADE_LEVEL_COLORS: Record<string, string> = {
  优秀: '#36b37e',
  良好: '#2f6bff',
  及格: '#ffab00',
  不及格: '#f04e4e'
}

export const GRADE_LEVEL_TAG: Record<string, 'success' | 'primary' | 'warning' | 'danger'> = {
  优秀: 'success',
  良好: 'primary',
  及格: 'warning',
  不及格: 'danger'
}

/** 打卡感受文案 */
export const FEELING_TEXT: Record<number, string> = {
  1: '轻松',
  2: '适中',
  3: '吃力'
}

/** 当前学年，如 2026-2027（9 月及以后进入新学年） */
export function currentSchoolYear(): string {
  const now = new Date()
  const year = now.getFullYear()
  return now.getMonth() + 1 >= 9 ? `${year}-${year + 1}` : `${year - 1}-${year}`
}

/** 最近 n 个学年，倒序 */
export function schoolYearOptions(n = 5): string[] {
  const now = new Date()
  const endYear = now.getMonth() + 1 >= 9 ? now.getFullYear() + 1 : now.getFullYear()
  return Array.from({ length: n }, (_, i) => {
    const start = endYear - i
    return `${start}-${start + 1}`
  })
}

/** 数字保留 1 位小数，空值返回占位符 */
export function formatScore(value?: number | string | null): string {
  if (value === null || value === undefined || value === '') return '--'
  const num = Number(value)
  return Number.isNaN(num) ? '--' : num.toFixed(1)
}

/**
 * 百分比格式化：后端所有 *Rate / rate 统一为 0~100 的百分数（1 位小数），直接输出 xx.x%
 */
export function formatPercent(value?: number | string | null): string {
  if (value === null || value === undefined || value === '') return '--'
  const num = Number(value)
  if (Number.isNaN(num)) return '--'
  return `${num.toFixed(1)}%`
}

/** 百分比数值（用于图表），#30/#31 已是 0~100，直接保留 1 位小数 */
export function toPercentNumber(value?: number | string | null): number {
  const num = Number(value)
  if (value === null || value === undefined || value === '' || Number.isNaN(num)) return 0
  return Number(num.toFixed(1))
}

/**
 * 比率格式化：#29 概览的 *Rate 为 0~1 两位小数，展示时乘 100 加百分号。
 * 不要与 #30/#31（0~100）的 formatPercent / toPercentNumber 混用。
 */
export function formatRatioPercent(value?: number | string | null): string {
  if (value === null || value === undefined || value === '') return '--'
  const num = Number(value)
  if (Number.isNaN(num)) return '--'
  return `${(num * 100).toFixed(1)}%`
}

/** 性别文案 */
export function genderText(gender?: number | null): string {
  return gender === 2 ? '女' : gender === 1 ? '男' : '--'
}

/** 打卡感受文案 */
export function feelingText(feeling?: number | null): string {
  return feeling ? FEELING_TEXT[feeling] || '--' : '--'
}

/**
 * 统计接口返回结构归一化：兼容数组 / {list} / {classes} / {grades} / {items}
 */
export function toStatList<T>(res: StatListResponse<T> | T[] | null | undefined): T[] {
  if (!res) return []
  if (Array.isArray(res)) return res
  const obj = res as Record<string, unknown>
  const candidate = obj.list ?? obj.classes ?? obj.grades ?? obj.items ?? obj.data
  return Array.isArray(candidate) ? (candidate as T[]) : []
}
