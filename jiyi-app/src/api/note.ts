import { del, get, post, put } from '@/utils/request'
import type { PageResult } from '@/types/api'
import type { NoteBookItem, NoteItem } from '@/types/models'

/** ---------------- 笔记本 ---------------- */

export function listNotebooks() {
  return get<NoteBookItem[]>('/notebooks')
}

export function createNotebook(name: string) {
  return post<string>('/notebooks', { name })
}

export function updateNotebook(id: string, name: string) {
  return put<void>(`/notebooks/${id}`, { name })
}

export function deleteNotebook(id: string) {
  return del<void>(`/notebooks/${id}`)
}

/** ---------------- 笔记 ---------------- */

export interface NoteQuery {
  current?: number
  size?: number
  notebookId?: string
  keyword?: string
  status?: string
}

export interface NoteForm {
  notebookId?: string
  title: string
  content?: string
  tagIds?: string[]
  pinned?: number
}

export function pageNotes(query: NoteQuery) {
  return get<PageResult<NoteItem>>('/notes', query)
}

export function getNote(id: string) {
  return get<NoteItem>(`/notes/${id}`)
}

export function createNote(data: NoteForm) {
  return post<string>('/notes', data, '保存中')
}

export function updateNote(id: string, data: NoteForm) {
  return put<void>(`/notes/${id}`, data, '保存中')
}

export function deleteNote(id: string) {
  return del<void>(`/notes/${id}`)
}

export function pinNote(id: string, pinned: number) {
  return put<void>(`/notes/${id}/pin?pinned=${pinned}`)
}

export function publishNote(id: string, data: { syncToRecord?: boolean; growthValue?: number; mood?: number }) {
  return put<string>(`/notes/${id}/publish`, data, '发布中')
}
