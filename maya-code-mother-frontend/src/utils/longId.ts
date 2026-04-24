/**
 * 后端 Long / 雪花 ID：超过 Number.MAX_SAFE_INTEGER 时，JSON.number 与 Number() 会丢精度。
 * 请求参数、路由、展示一律用字符串；与登录用户 id 比较时用字符串化后再比。
 */
export function longIdToString(id: unknown): string {
  if (id === null || id === undefined) return ''
  if (typeof id === 'bigint') return id.toString()
  if (typeof id === 'number') {
    if (!Number.isFinite(id)) return ''
    return String(Math.trunc(id))
  }
  return String(id).trim()
}

export function sameLongId(a: unknown, b: unknown): boolean {
  const sa = longIdToString(a)
  const sb = longIdToString(b)
  return sa !== '' && sa === sb
}

/** 接口返回的 Long 字段（经 json-bigint 解析后可能已是 string） */
export function apiLongField(value: unknown): string {
  return longIdToString(value)
}
