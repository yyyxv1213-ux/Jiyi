import { del, get, post, put } from '@/utils/request'
import type { PageResult } from '@/types/api'
import type { HeatCell, RecordForm, RecordItem } from '@/types/models'

export interface RecordQuery {
  current?: number
  size?: number
  tagId?: string
  moodMin?: number
  moodMax?: number
  month?: string
}

export function pageRecords(query: RecordQuery) {
  return get<PageResult<RecordItem>>('/records', query)
}

export function createRecord(data: RecordForm) {
  return post<string>('/records', data, '保存中')
}

export function getRecord(id: string) {
  return get<RecordItem>(`/records/${id}`)
}

export function updateRecord(id: string, data: RecordForm) {
  return put<void>(`/records/${id}`, data, '保存中')
}

export function deleteRecord(id: string) {
  return del<void>(`/records/${id}`)
}

export function getHeatmap() {
  return get<HeatCell[]>('/records/heatmap')
}
