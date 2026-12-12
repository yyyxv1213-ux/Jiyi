<template>
  <PageShell title="待办">
    <view class="todos">
      <view class="todos__bar">
        <view class="todos__tabs">
          <view
            v-for="tab in tabs"
            :key="tab.key"
            class="todos__tab"
            :class="{ 'is-active': status === tab.key }"
            @click="switchTab(tab.key)"
          >
            <text>{{ tab.label }}</text>
          </view>
        </view>
        <view class="todos__add" @click="openCreate()">
          <text>＋ 新建</text>
        </view>
      </view>

      <EmptyState
        v-if="!loading && !todos.length"
        title="这里还是空的"
        desc="把要做的事拆小一点，一件件划掉"
        action="加一条待办"
        @action="openCreate()"
      />

      <view v-for="todo in todos" :key="todo.id" class="todos__item" @click="openEdit(todo)">
        <view
          class="todos__check"
          :class="{ 'is-done': todo.done === 1 }"
          @click.stop="toggle(todo)"
        ></view>
        <view class="todos__body">
          <view class="todos__line">
            <text class="todos__title" :class="{ 'is-done': todo.done === 1 }">{{ todo.title }}</text>
            <text v-if="todo.priority === 'high' && todo.done === 0" class="todos__flag">急</text>
          </view>
          <view class="todos__meta">
            <text v-if="todo.goalName" class="todos__goal">{{ todo.goalName }}</text>
            <text class="todos__deadline" :class="{ 'is-overdue': todo.overdue }">
              {{ deadlineText(todo.deadline, todo.done) }}
            </text>
            <text
              v-for="tag in todo.tags"
              :key="tag.id"
              class="todos__tag"
              :style="{ color: tag.color }"
            >
              #{{ tag.name }}
            </text>
          </view>
        </view>
      </view>

      <view v-if="hasMore" class="todos__more" @click="loadMore">
        <text>加载更多</text>
      </view>
    </view>

    <!-- 新建 / 编辑用同一个面板，省得维护两套表单 -->
    <view v-if="sheetVisible" class="sheet-mask" @click="closeSheet">
      <view class="sheet" @click.stop>
        <view class="sheet__head">
          <text class="sheet__title">{{ form.id ? '改一下' : '新待办' }}</text>
          <text class="sheet__close" @click="closeSheet">关闭</text>
        </view>

        <scroll-view scroll-y class="sheet__body">
          <input
            v-model="form.title"
            class="field sheet__input"
            placeholder="要做什么"
            placeholder-class="field-placeholder"
            :maxlength="60"
          />
          <textarea
            v-model="form.description"
            class="field sheet__textarea"
            placeholder="补充点细节，选填"
            placeholder-class="field-placeholder"
            :maxlength="500"
            auto-height
          />

          <view class="sheet__row">
            <text class="sheet__label">优先级</text>
            <view class="sheet__segment">
              <view
                v-for="item in priorityOptions"
                :key="item.value"
                class="sheet__segment-item"
                :class="{ 'is-active': form.priority === item.value }"
                @click="form.priority = item.value"
              >
                <text>{{ item.label }}</text>
              </view>
            </view>
          </view>

          <view class="sheet__row">
            <text class="sheet__label">挂在哪个目标</text>
            <picker mode="selector" :range="goalOptions" :value="goalIndex" @change="onGoalPick">
              <view class="sheet__value">
                <text>{{ goalOptions[goalIndex] }}</text>
                <text class="sheet__arrow">›</text>
              </view>
            </picker>
          </view>

          <view class="sheet__row">
            <text class="sheet__label">截止</text>
            <view class="sheet__inline">
              <picker mode="date" :value="form.deadlineDate" @change="onDeadlineDate">
                <view class="sheet__value">
                  <text>{{ form.deadlineDate || '不设截止' }}</text>
                  <text class="sheet__arrow">›</text>
                </view>
              </picker>
              <picker v-if="form.deadlineDate" mode="time" :value="form.deadlineTime" @change="onDeadlineTime">
                <view class="sheet__value">
                  <text>{{ form.deadlineTime }}</text>
                  <text class="sheet__arrow">›</text>
                </view>
              </picker>
              <text v-if="form.deadlineDate" class="sheet__clear" @click="clearDeadline">清除</text>
            </view>
          </view>

          <view class="sheet__row">
            <text class="sheet__label">提醒</text>
            <picker
              mode="selector"
              :range="remindLabels"
              :value="remindIndex"
              @change="onRemindPick"
            >
              <view class="sheet__value">
                <text>{{ remindLabels[remindIndex] }}</text>
                <text class="sheet__arrow">›</text>
              </view>
            </picker>
          </view>

          <view class="sheet__tags">
            <text class="sheet__label">标签</text>
            <view class="sheet__tag-list">
              <view
                v-for="tag in tags"
                :key="tag.id"
                class="sheet__tag"
                :class="{ 'is-active': form.tagIds.indexOf(tag.id) >= 0 }"
                :style="form.tagIds.indexOf(tag.id) >= 0 ? { borderColor: tag.color, color: tag.color } : {}"
                @click="toggleTag(tag.id)"
              >
                <text>{{ tag.name }}</text>
              </view>
              <text v-if="!tags.length" class="sheet__tag-empty">还没标签，先去「标签」页建几个</text>
            </view>
          </view>
        </scroll-view>

        <view class="sheet__foot">
          <view v-if="form.id" class="sheet__delete" @click="removeCurrent">
            <text>删除</text>
          </view>
          <view class="btn-primary sheet__save" @click="save">
            <text>{{ saving ? '保存中…' : '保存' }}</text>
          </view>
        </view>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import EmptyState from '@/components/EmptyState.vue'
import {
  completeTodo,
  createTodo,
  deleteTodo,
  listGoals,
  pageTodos,
  reopenTodo,
  updateTodo
} from '@/api/plan'
import { listTags } from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { deadlineText } from '@/utils/format'
import { confirm, toast, vibrate } from '@/utils/ui'
import type { GoalItem, TagItem, TodoItem, TodoPriority } from '@/types/models'

type TodoStatus = 'all' | 'todo' | 'done' | 'overdue'

const PAGE_SIZE = 20

const tabs: { key: TodoStatus; label: string }[] = [
  { key: 'all', label: '全部' },
  { key: 'todo', label: '待办' },
  { key: 'done', label: '已完成' },
  { key: 'overdue', label: '已逾期' }
]

const priorityOptions: { value: TodoPriority; label: string }[] = [
  { value: 'high', label: '高' },
  { value: 'medium', label: '中' },
  { value: 'low', label: '低' }
]

const remindOptions = [
  { label: '准时提醒', value: 0 },
  { label: '提前 5 分钟', value: 5 },
  { label: '提前 15 分钟', value: 15 },
  { label: '提前半小时', value: 30 },
  { label: '提前 1 小时', value: 60 },
  { label: '提前 1 天', value: 1440 }
]

const userStore = useUserStore()

const status = ref<TodoStatus>('all')
const todos = ref<TodoItem[]>([])
const total = ref(0)
const loading = ref(false)
const saving = ref(false)
const goals = ref<GoalItem[]>([])
const tags = ref<TagItem[]>([])
const sheetVisible = ref(false)

const form = reactive({
  id: '',
  title: '',
  description: '',
  priority: 'medium' as TodoPriority,
  deadlineDate: '',
  deadlineTime: '23:59',
  remindMinutes: 30,
  goalId: '',
  tagIds: [] as string[]
})

// 从目标详情点进来的时候带个 goalId，直接开新建并选好目标
let entryGoalId = ''
let currentPage = 1

const hasMore = computed(() => todos.value.length < total.value)

const goalOptions = computed(() => {
  return ['不关联目标'].concat(goals.value.map((g) => g.name))
})

const goalIndex = computed(() => {
  if (!form.goalId) {
    return 0
  }
  const index = goals.value.findIndex((g) => g.id === form.goalId)
  return index < 0 ? 0 : index + 1
})

const remindLabels = remindOptions.map((item) => item.label)

const remindIndex = computed(() => {
  const index = remindOptions.findIndex((item) => item.value === form.remindMinutes)
  return index < 0 ? 3 : index
})

onLoad((options: any) => {
  if (options && options.goalId) {
    entryGoalId = options.goalId
  }
})

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadRefs()
  reload()
  if (entryGoalId) {
    const goalId = entryGoalId
    entryGoalId = ''
    openCreate(goalId)
    return
  }
  // 从目标详情过来时，目标 id 存在本地（tabBar 页带不了参数）
  const pendingGoalId = uni.getStorageSync('jiyi_todo_goal')
  if (pendingGoalId) {
    uni.removeStorageSync('jiyi_todo_goal')
    openCreate(String(pendingGoalId))
  }
})

async function loadRefs() {
  try {
    const [goalList, tagList] = await Promise.all([listGoals(), listTags()])
    goals.value = goalList
    tags.value = tagList
  } catch (e) {
    // 下拉选项拉不到不影响主流程，静默处理
  }
}

function switchTab(key: TodoStatus) {
  if (status.value === key) {
    return
  }
  status.value = key
  reload()
}

function reload() {
  currentPage = 1
  todos.value = []
  fetchPage()
}

async function fetchPage() {
  loading.value = true
  try {
    const result = await pageTodos({
      current: currentPage,
      size: PAGE_SIZE,
      status: status.value
    })
    todos.value = currentPage === 1 ? result.records : todos.value.concat(result.records)
    total.value = result.total
  } catch (e) {
    // request 层已经弹过错误
  } finally {
    loading.value = false
  }
}

function loadMore() {
  currentPage += 1
  fetchPage()
}

async function toggle(todo: TodoItem) {
  try {
    if (todo.done === 1) {
      await reopenTodo(todo.id)
    } else {
      await completeTodo(todo.id)
      vibrate()
      toast('完成一件，+2 成长值', 'success')
    }
    await Promise.all([reload(), userStore.refreshProfile()])
  } catch (e) {
    // 失败提示已由 request 统一处理
  }
}

function resetForm() {
  form.id = ''
  form.title = ''
  form.description = ''
  form.priority = 'medium'
  form.deadlineDate = ''
  form.deadlineTime = '23:59'
  form.remindMinutes = 30
  form.goalId = ''
  form.tagIds = []
}

function openCreate(goalId?: string) {
  resetForm()
  if (goalId) {
    form.goalId = goalId
  }
  sheetVisible.value = true
}

function openEdit(todo: TodoItem) {
  resetForm()
  form.id = todo.id
  form.title = todo.title
  form.description = todo.description || ''
  form.priority = todo.priority || 'medium'
  form.goalId = todo.goalId || ''
  form.remindMinutes = todo.remindMinutes == null ? 30 : todo.remindMinutes
  form.tagIds = todo.tags.map((t) => t.id)
  if (todo.deadline) {
    form.deadlineDate = todo.deadline.substring(0, 10)
    form.deadlineTime = todo.deadline.substring(11, 16)
  }
  sheetVisible.value = true
}

function closeSheet() {
  sheetVisible.value = false
}

function onDeadlineDate(e: any) {
  form.deadlineDate = e.detail.value
}

function onDeadlineTime(e: any) {
  form.deadlineTime = e.detail.value
}

function clearDeadline() {
  form.deadlineDate = ''
  form.deadlineTime = '23:59'
}

function onGoalPick(e: any) {
  const index = Number(e.detail.value)
  form.goalId = index === 0 ? '' : goals.value[index - 1].id
}

function onRemindPick(e: any) {
  const index = Number(e.detail.value)
  form.remindMinutes = remindOptions[index].value
}

function toggleTag(id: string) {
  const index = form.tagIds.indexOf(id)
  if (index >= 0) {
    form.tagIds.splice(index, 1)
  } else {
    form.tagIds.push(id)
  }
}

async function save() {
  if (saving.value) {
    return
  }
  const title = form.title.trim()
  if (!title) {
    toast('总得写个标题')
    return
  }
  saving.value = true
  try {
    const payload = {
      title,
      description: form.description.trim(),
      priority: form.priority,
      deadline: form.deadlineDate ? `${form.deadlineDate} ${form.deadlineTime}:00` : undefined,
      remindMinutes: form.remindMinutes,
      goalId: form.goalId || undefined,
      tagIds: form.tagIds
    }
    if (form.id) {
      await updateTodo(form.id, payload)
    } else {
      await createTodo(payload)
    }
    sheetVisible.value = false
    toast('存好了', 'success')
    await reload()
  } catch (e) {
    // ignore
  } finally {
    saving.value = false
  }
}

async function removeCurrent() {
  const ok = await confirm('这条待办会被删掉，确定？', '删除待办')
  if (!ok) {
    return
  }
  try {
    await deleteTodo(form.id)
    sheetVisible.value = false
    toast('删掉了')
    await reload()
  } catch (e) {
    // ignore
  }
}
</script>

<style lang="scss" scoped>
.todos {
  display: flex;
  flex-direction: column;
  gap: $space-sm;
  max-width: 860px;
}

.todos__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-sm;
}

.todos__tabs {
  display: flex;
  gap: 8rpx;
  background-color: $c-surface;
  border-radius: $radius-pill;
  padding: 6rpx;
  overflow-x: auto;
}

.todos__tab {
  padding: 10rpx 26rpx;
  border-radius: $radius-pill;
  font-size: $fs-sm;
  color: $c-text-secondary;
  white-space: nowrap;

  &.is-active {
    background-color: $c-primary;
    color: #fff;
  }
}

.todos__add {
  flex-shrink: 0;
  height: 68rpx;
  padding: 0 $space-lg;
  border-radius: $radius-pill;
  background-color: $c-primary;
  color: #fff;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
}

.todos__item {
  display: flex;
  align-items: flex-start;
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-md;
  box-shadow: $shadow-card;

  &:active {
    background-color: #fcfcfa;
  }
}

.todos__check {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  border: 2rpx solid $c-border;
  margin-right: $space-sm;
  margin-top: 2rpx;
  flex-shrink: 0;
  position: relative;

  /* 勾选区域扩大到 72rpx 左右，手指按着才舒服 */
  &::before {
    content: '';
    position: absolute;
    left: -16rpx;
    right: -16rpx;
    top: -16rpx;
    bottom: -16rpx;
  }
  position: relative;

  &.is-done {
    background-color: $c-primary;
    border-color: $c-primary;

    &::after {
      content: '';
      position: absolute;
      left: 13rpx;
      top: 6rpx;
      width: 9rpx;
      height: 18rpx;
      border-right: 3rpx solid #fff;
      border-bottom: 3rpx solid #fff;
      transform: rotate(45deg);
    }
  }
}

.todos__body {
  flex: 1;
  min-width: 0;
}

.todos__line {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.todos__title {
  font-size: $fs-md;
  color: $c-text;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;

  &.is-done {
    color: $c-text-muted;
    text-decoration: line-through;
  }
}

.todos__flag {
  flex-shrink: 0;
  font-size: $fs-xs;
  color: $c-danger;
  border: 1rpx solid $c-danger;
  border-radius: $radius-sm;
  padding: 0 6rpx;
}

.todos__meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 6rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.todos__goal {
  color: $c-primary-dark;
}

.todos__deadline.is-overdue {
  color: $c-accent;
}

.todos__tag {
  font-size: $fs-xs;
}

.todos__more {
  text-align: center;
  padding: $space-md;
  font-size: $fs-sm;
  color: $c-text-muted;
}

/* ---------- 底部弹层 ---------- */

.sheet-mask {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background-color: rgba(30, 34, 31, 0.42);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 100;
}

.sheet {
  width: 100%;
  background-color: $c-surface;
  border-radius: $radius-lg $radius-lg 0 0;
  padding: $space-lg $space-lg calc(#{$space-lg} + env(safe-area-inset-bottom));
  max-height: 82vh;
  display: flex;
  flex-direction: column;
}

.sheet__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $space-sm;
}

.sheet__title {
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.sheet__close {
  font-size: $fs-sm;
  color: $c-text-muted;
}

.sheet__body {
  flex: 1;
  max-height: 58vh;
}

.sheet__input {
  height: 88rpx;
  line-height: 88rpx;
}

.sheet__textarea {
  width: 100%;
  min-height: 120rpx;
  margin-top: $space-sm;
  line-height: 1.6;
}

.sheet__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $space-md 0;
  border-bottom: 1rpx solid $c-border;
}

.sheet__label {
  font-size: $fs-sm;
  color: $c-text-secondary;
  flex-shrink: 0;
}

.sheet__segment {
  display: flex;
  background-color: $c-bg;
  border-radius: $radius-pill;
  padding: 4rpx;
}

.sheet__segment-item {
  padding: 8rpx 28rpx;
  border-radius: $radius-pill;
  font-size: $fs-sm;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-surface;
    color: $c-primary-dark;
    font-weight: 600;
    box-shadow: $shadow-card;
  }
}

.sheet__value {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: $fs-sm;
  color: $c-text;
}

.sheet__arrow {
  color: $c-text-muted;
}

.sheet__inline {
  display: flex;
  align-items: center;
  gap: $space-sm;
}

.sheet__clear {
  font-size: $fs-xs;
  color: $c-text-muted;
  text-decoration: underline;
}

.sheet__tags {
  padding-top: $space-md;
}

.sheet__tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: $space-sm;
}

.sheet__tag {
  padding: 8rpx 22rpx;
  border-radius: $radius-pill;
  border: 2rpx solid $c-border;
  font-size: $fs-xs;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-primary-light;
    font-weight: 600;
  }
}

.sheet__tag-empty {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.sheet__foot {
  display: flex;
  align-items: center;
  gap: $space-md;
  padding-top: $space-md;
  border-top: 1rpx solid $c-border;
}

.sheet__delete {
  padding: 0 $space-lg;
  height: 88rpx;
  line-height: 88rpx;
  font-size: $fs-sm;
  color: $c-danger;
}

.sheet__save {
  flex: 1;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .sheet-mask {
    align-items: center;
  }

  .sheet {
    width: 560px;
    border-radius: $radius-lg;
    padding-bottom: $space-lg;
    max-height: 80vh;
  }

  .sheet__body {
    max-height: 60vh;
  }
}
/* #endif */
</style>
