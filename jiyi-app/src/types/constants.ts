/**
 * 后端错误码，前端按需要做特殊处理。
 * 大部分情况直接弹 message 就够了，只有 40101 要踢回登录页。
 */
export const ERR = {
  UNAUTHORIZED: 40101,
  LOGIN_FAILED: 40104,
  USER_NOT_FOUND: 40401,
  USERNAME_EXISTS: 40901,
  PARAM_INVALID: 40001
} as const

export const TOKEN_KEY = 'jiyi_token'
export const USER_KEY = 'jiyi_user'

export const PRIORITY_LABEL: Record<string, string> = {
  high: '高',
  medium: '中',
  low: '低'
}

export const SOURCE_LABEL: Record<string, string> = {
  record: '成长记录',
  todo: '完成任务',
  note: '写笔记'
}
