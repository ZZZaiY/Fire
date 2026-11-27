/** 保存 Blob 为本地文件 */
export function saveBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

/** 执行下载请求并触发保存 */
export async function downloadAs(promise: Promise<Blob>, filename: string): Promise<void> {
  const blob = await promise
  saveBlob(blob, filename)
}

/** 生成带时间戳的文件名 */
export function withTimestamp(name: string, ext: string): string {
  const d = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  const stamp = `${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}${pad(d.getHours())}${pad(d.getMinutes())}`
  return `${name}_${stamp}.${ext}`
}
