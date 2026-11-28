/**
 * 业务实体的前端类型。
 * 注意所有 id 都是 string —— 后端把 Long 序列化成字符串了，别当成 number 用。
 */

export interface TagItem {
  id: string
  name: string
  color: string
}

export interface TagCloudItem extends TagItem {
  useCount: number
}

export interface UserProfile {
  id: string
  username: string
  nickname: string
  avatar?: string
  signature?: string
  motto?: string
  totalGrowth: number
  createTime: string
}

export interface LoginResult {
  token: string
  userId: string
  username: string
  nickname: string
  avatar?: string
}

export interface RecordItem {
  id: string
  content: string
  mood: number
  growthValue: number
  recordDate: string
  createTime: string
  tags: TagItem[]
}

export interface RecordForm {
  content: string
  mood: number
  growthValue: number
  recordDate?: string
  tagIds?: string[]
}

export interface HeatCell {
  date: string
  value: number
  count: number
}

export interface NoteBookItem {
  id: string
  name: string
  sortNo: number
  noteCount: number
}

export interface NoteItem {
  id: string
  notebookId?: string
  notebookName?: string
  title: string
  content?: string
  status: string
  pinned: number
  publishTime?: string
  createTime: string
  updateTime: string
  tags: TagItem[]
}

export type TodoPriority = 'high' | 'medium' | 'low'

export interface TodoItem {
  id: string
  goalId?: string
  goalName?: string
  milestoneId?: string
  title: string
  description?: string
  priority: TodoPriority
  deadline?: string
  remindMinutes: number
  done: number
  doneTime?: string
  overdue: boolean
  createTime: string
  tags: TagItem[]
}

export interface TodoForm {
  title: string
  description?: string
  priority: TodoPriority
  deadline?: string
  remindMinutes?: number
  goalId?: string
  milestoneId?: string
  tagIds?: string[]
}

export interface MilestoneItem {
  id: string
  name: string
  planDate?: string
  done: number
  doneTime?: string
  sortNo: number
  todoTotal: number
  todoDone: number
}

export interface GoalItem {
  id: string
  name: string
  description?: string
  themeColor: string
  deadline: string
  status: string
  daysLeft: number
  hoursLeft: number
  minutesLeft: number
  expired: boolean
  todoTotal: number
  todoDone: number
  percent: number
  milestoneTotal: number
  milestoneDone: number
  createTime: string
}

export interface GoalDetail extends GoalItem {
  milestones: MilestoneItem[]
  todos: TodoItem[]
}

export interface GoalForm {
  name: string
  description?: string
  themeColor?: string
  deadline?: string
  milestones?: { name: string; planDate?: string }[]
}

export interface Overview {
  totalGrowth: number
  recordCount: number
  noteCount: number
  todoTotal: number
  todoDone: number
  todoRate: number
  streakDays: number
  badgeCount: number
  goalCount: number
  goalDoneCount: number
}

export interface EmotionPoint {
  date: string
  mood: number | null
}

export interface SourceShare {
  source: string
  count: number
  percent: number
}

export interface ReviewReport {
  period: string
  startDate: string
  endDate: string
  recordCount: number
  growthAdded: number
  todoDone: number
  noteCount: number
  avgMood: number | null
  summary: string
  highlights: string[]
}

export interface BadgeItem {
  code: string
  name: string
  description: string
  icon: string
  achieved: boolean
  achieveTime?: string
}

export interface TagAggregate {
  tag: TagItem
  records: RecordItem[]
  notes: NoteItem[]
  todos: TodoItem[]
}

export interface DaySnapshot {
  date: string
  records: RecordItem[]
  todosDone: TodoItem[]
  notes: NoteItem[]
  milestones: string[]
  growthSum: number
  empty: boolean
  summary: string
}
