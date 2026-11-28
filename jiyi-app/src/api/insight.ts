import { apiBaseUrl, get, post, put, del } from '@/utils/request'
import type {
  BadgeItem,
  DaySnapshot,
  EmotionPoint,
  Overview,
  RecordItem,
  ReviewReport,
  SourceShare,
  TagAggregate,
  TagCloudItem,
  TagItem,
  TodoItem
} from '@/types/models'

/** ---------------- 统计 ---------------- */

export function getOverview() {
  return get<Overview>('/stats/overview')
}

export function emotionTrend(days = 30) {
  return get<EmotionPoint[]>('/stats/emotion-trend', { days })
}

export function growthSource() {
  return get<SourceShare[]>('/stats/growth-source')
}

export function getReport(period: 'week' | 'month') {
  return get<ReviewReport>('/stats/report', { period })
}

export function listBadges() {
  return get<BadgeItem[]>('/badges')
}

/** ---------------- 标签 ---------------- */

export function listTags() {
  return get<TagItem[]>('/tags')
}

export function tagCloud() {
  return get<TagCloudItem[]>('/tags/cloud')
}

export function tagAggregate(id: string) {
  return get<TagAggregate>(`/tags/${id}/aggregate`)
}

export function createTag(name: string, color: string) {
  return post<string>('/tags', { name, color })
}

export function updateTag(id: string, name: string, color: string) {
  return put<void>(`/tags/${id}`, { name, color })
}

export function deleteTag(id: string) {
  return del<void>(`/tags/${id}`)
}

/** ---------------- 时光机 ---------------- */

export function daySnapshot(date: string) {
  return get<DaySnapshot>('/timemachine/day', { date })
}

export function lastYearToday() {
  return get<RecordItem[]>('/timemachine/last-year-today')
}

/** ---------------- 数据管理 ---------------- */

export function exportBackup() {
  return get<any>('/data/export/json')
}

export function importBackup(backup: any) {
  return post<void>('/data/import', backup, '导入中')
}

export function clearAllData() {
  return del<void>('/data/all', undefined)
}

export function markdownExportUrl() {
  return `${apiBaseUrl()}/data/export/markdown`
}

export type { TodoItem }
