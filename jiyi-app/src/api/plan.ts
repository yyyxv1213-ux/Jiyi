import { del, get, post, put } from '@/utils/request'
import type { PageResult } from '@/types/api'
import type { GoalDetail, GoalForm, GoalItem, MilestoneItem, TodoForm, TodoItem } from '@/types/models'

/** ---------------- 待办 ---------------- */

export interface TodoQuery {
  current?: number
  size?: number
  status?: 'all' | 'todo' | 'done' | 'overdue'
  goalId?: string
}

export function pageTodos(query: TodoQuery) {
  return get<PageResult<TodoItem>>('/todos', query)
}

export function dueTodos() {
  return get<TodoItem[]>('/todos/due')
}

export function createTodo(data: TodoForm) {
  return post<string>('/todos', data, '添加中')
}

export function updateTodo(id: string, data: TodoForm) {
  return put<void>(`/todos/${id}`, data, '保存中')
}

export function deleteTodo(id: string) {
  return del<void>(`/todos/${id}`)
}

export function completeTodo(id: string) {
  return put<void>(`/todos/${id}/complete`)
}

export function reopenTodo(id: string) {
  return put<void>(`/todos/${id}/reopen`)
}

/** ---------------- 目标 ---------------- */

export function listGoals() {
  return get<GoalItem[]>('/goals')
}

export function getGoal(id: string) {
  return get<GoalDetail>(`/goals/${id}`)
}

export function createGoal(data: GoalForm) {
  return post<string>('/goals', data, '创建中')
}

export function updateGoal(id: string, data: GoalForm) {
  return put<void>(`/goals/${id}`, data, '保存中')
}

export function deleteGoal(id: string) {
  return del<void>(`/goals/${id}`)
}

export function finishGoal(id: string) {
  return put<void>(`/goals/${id}/finish`)
}

export function addMilestone(goalId: string, data: { name: string; planDate?: string }) {
  return post<string>(`/goals/${goalId}/milestones`, data)
}

export function finishMilestone(goalId: string, milestoneId: string) {
  return put<void>(`/goals/${goalId}/milestones/${milestoneId}/done`)
}

export function removeMilestone(goalId: string, milestoneId: string) {
  return del<void>(`/goals/${goalId}/milestones/${milestoneId}`)
}

export type { MilestoneItem }
