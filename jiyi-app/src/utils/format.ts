/**
 * 时间格式化。
 * 后端统一返回 "yyyy-MM-dd HH:mm:ss" 和 "yyyy-MM-dd"，
 * 这里按场景取需要的部分，别在页面里到处 split。
 */

const WEEK = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

export function pad2(n: number): string {
  return n < 10 ? `0${n}` : `${n}`
}

/** Date -> yyyy-MM-dd */
export function toDateOnly(date: Date): string {
  return `${date.getFullYear()}-${pad2(date.getMonth() + 1)}-${pad2(date.getDate())}`
}

/** Date -> yyyy-MM-dd HH:mm:ss */
export function toDateTime(date: Date): string {
  return `${toDateOnly(date)} ${pad2(date.getHours())}:${pad2(date.getMinutes())}:${pad2(date.getSeconds())}`
}

/** '2026-11-20 21:30:00' -> '11-20' */
export function monthDay(value?: string): string {
  if (!value) {
    return ''
  }
  const part = value.substring(0, 10)
  return part.substring(5)
}

/** 取日期部分 */
export function datePart(value?: string): string {
  return value ? value.substring(0, 10) : ''
}

/** 取时分 */
export function timePart(value?: string): string {
  if (!value || value.length < 16) {
    return ''
  }
  return value.substring(11, 16)
}

/** '2026-11-20' -> '周五' */
export function weekday(value?: string): string {
  if (!value) {
    return ''
  }
  const d = new Date(`${datePart(value)}T00:00:00`)
  if (isNaN(d.getTime())) {
    return ''
  }
  return WEEK[d.getDay()]
}

/** 今天 / 昨天 / 11-19 这种，列表上用来分组更自然 */
export function friendlyDay(value?: string): string {
  if (!value) {
    return ''
  }
  const target = datePart(value)
  const today = toDateOnly(new Date())
  const yesterday = toDateOnly(new Date(Date.now() - 86400000))
  if (target === today) {
    return '今天'
  }
  if (target === yesterday) {
    return '昨天'
  }
  return target
}

/** 距离截止还有多久，一句话说清楚 */
export function deadlineText(deadline?: string, done?: number): string {
  if (!deadline) {
    return '不限时间'
  }
  if (done === 1) {
    return '已完成'
  }
  const time = new Date(deadline.replace(/-/g, '/')).getTime()
  const diff = time - Date.now()
  if (diff < 0) {
    return '已逾期'
  }
  const hours = Math.floor(diff / 3600000)
  if (hours < 1) {
    return '不到 1 小时'
  }
  if (hours < 24) {
    return `还有 ${hours} 小时`
  }
  return `还有 ${Math.floor(hours / 24)} 天`
}

/** 情绪值翻译成一句人话 */
export function moodText(mood: number): string {
  if (mood >= 4) {
    return '状态很好'
  }
  if (mood >= 2) {
    return '还不错'
  }
  if (mood >= 0) {
    return '一般'
  }
  if (mood >= -3) {
    return '有点低'
  }
  return '很不好'
}
