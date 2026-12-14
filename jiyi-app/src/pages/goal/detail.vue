<template>
  <PageShell :title="goal ? goal.name : '目标'" back>
    <view v-if="goal" class="detail">
      <view class="detail__hero" :style="{ borderLeftColor: goal.themeColor }">
        <view class="detail__hero-top">
          <text class="detail__name">{{ goal.name }}</text>
          <text class="detail__edit" @click="goEdit">编辑</text>
        </view>
        <text v-if="goal.description" class="detail__desc">{{ goal.description }}</text>

        <view class="detail__cd">
          <block v-if="!goal.expired">
            <view class="detail__cd-item">
              <text class="detail__cd-num">{{ goal.daysLeft }}</text>
              <text class="detail__cd-unit">天</text>
            </view>
            <view class="detail__cd-item">
              <text class="detail__cd-num">{{ goal.hoursLeft }}</text>
              <text class="detail__cd-unit">时</text>
            </view>
            <view class="detail__cd-item">
              <text class="detail__cd-num">{{ goal.minutesLeft }}</text>
              <text class="detail__cd-unit">分</text>
            </view>
            <text class="detail__cd-hint">{{ goal.deadline }} 截止</text>
          </block>
          <text v-else class="detail__cd-over">已经过了 {{ goal.deadline }}，还没标完成</text>
        </view>

        <view class="detail__progress">
          <view class="detail__bar">
            <view
              class="detail__fill"
              :style="{ width: goal.percent + '%', backgroundColor: goal.themeColor }"
            ></view>
          </view>
          <text class="detail__percent">{{ goal.percent }}%</text>
        </view>
        <text class="detail__progress-hint">
          待办 {{ goal.todoDone }}/{{ goal.todoTotal }} 完成，进度是按待办实时算的
        </text>

        <view v-if="goal.status === 'doing'" class="detail__finish" @click="handleFinish">
          <text>目标达成，标记完成</text>
        </view>
        <view v-else class="detail__done-tag">
          <text>这个目标已经完成</text>
        </view>
      </view>

      <view class="detail__split">
        <view class="card detail__block">
          <view class="row-between">
            <text class="detail__block-title">里程碑</text>
            <text class="detail__block-sub">{{ milestoneDone }}/{{ goal.milestones.length }}</text>
          </view>

          <view
            v-for="item in goal.milestones"
            :key="item.id"
            class="detail__ms"
            @click="markMilestone(item)"
          >
            <view class="detail__ms-dot" :class="{ 'is-done': item.done === 1 }"></view>
            <view class="detail__ms-body">
              <text class="detail__ms-name" :class="{ 'is-done': item.done === 1 }">{{ item.name }}</text>
              <text class="detail__ms-meta">
                {{ item.planDate ? item.planDate + ' 计划' : '没定日期' }}
                <block v-if="item.todoTotal > 0"> · 待办 {{ item.todoDone }}/{{ item.todoTotal }}</block>
              </text>
            </view>
            <text class="detail__ms-del" @click.stop="handleRemoveMilestone(item)">×</text>
          </view>

          <view v-if="!goal.milestones.length" class="detail__ms-empty">
            <text>拆几个里程碑，进度会清楚很多</text>
          </view>

          <view class="detail__ms-add">
            <input
              v-model="newMilestone"
              class="field detail__ms-input"
              placeholder="再加一个里程碑"
              placeholder-class="field-placeholder"
              :maxlength="40"
              @confirm="handleAddMilestone"
            />
            <view class="detail__ms-add-btn" @click="handleAddMilestone">
              <text>加上</text>
            </view>
          </view>
        </view>

        <view class="card detail__block">
          <view class="row-between">
            <text class="detail__block-title">挂着的待办</text>
            <text class="detail__block-more" @click="goAddTodo">＋ 加待办</text>
          </view>

          <view v-if="!goal.todos.length" class="detail__todo-empty">
            <text>目标要靠一件件待办推进，先加一条</text>
          </view>

          <view
            v-for="todo in goal.todos"
            :key="todo.id"
            class="detail__todo"
            @click="toggleTodo(todo)"
          >
            <view class="detail__todo-check" :class="{ 'is-done': todo.done === 1 }"></view>
            <view class="detail__todo-body">
              <text class="detail__todo-title" :class="{ 'is-done': todo.done === 1 }">{{ todo.title }}</text>
              <text class="detail__todo-meta" :class="{ 'is-overdue': todo.overdue }">
                {{ deadlineText(todo.deadline, todo.done) }}
              </text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="detail__loading">
      <text>正在读目标…</text>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import {
  addMilestone,
  completeTodo,
  finishGoal,
  finishMilestone,
  getGoal,
  removeMilestone,
  reopenTodo
} from '@/api/plan'
import { useUserStore } from '@/stores/user'
import { deadlineText } from '@/utils/format'
import { confirm, toast, vibrate } from '@/utils/ui'
import { navTo } from '@/utils/nav'
import type { GoalDetail, MilestoneItem, TodoItem } from '@/types/models'

const userStore = useUserStore()

const goal = ref<GoalDetail | null>(null)
const newMilestone = ref('')
const goalId = ref('')

const milestoneDone = computed(() => {
  if (!goal.value) {
    return 0
  }
  return goal.value.milestones.filter((m) => m.done === 1).length
})

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  goalId.value = options && options.id ? options.id : ''
  if (goalId.value) {
    loadDetail()
  }
})

async function loadDetail() {
  try {
    goal.value = await getGoal(goalId.value)
  } catch (e) {
    goal.value = null
  }
}

async function markMilestone(item: MilestoneItem) {
  if (item.done === 1) {
    // 后端只做了达成，没做撤销，这里也先不给反悔
    return
  }
  try {
    await finishMilestone(goalId.value, item.id)
    vibrate()
    toast('这个里程碑拿下了', 'success')
    await loadDetail()
  } catch (e) {
    // ignore
  }
}

async function handleRemoveMilestone(item: MilestoneItem) {
  const ok = await confirm(`删掉「${item.name}」？下面挂的待办会回到目标上`, '删除里程碑')
  if (!ok) {
    return
  }
  try {
    await removeMilestone(goalId.value, item.id)
    await loadDetail()
  } catch (e) {
    // ignore
  }
}

async function handleAddMilestone() {
  const name = newMilestone.value.trim()
  if (!name) {
    return
  }
  try {
    await addMilestone(goalId.value, { name })
    newMilestone.value = ''
    await loadDetail()
  } catch (e) {
    // ignore
  }
}

async function toggleTodo(todo: TodoItem) {
  try {
    if (todo.done === 1) {
      await reopenTodo(todo.id)
    } else {
      await completeTodo(todo.id)
      vibrate()
      toast('完成一件，+2 成长值', 'success')
    }
    await Promise.all([loadDetail(), userStore.refreshProfile()])
  } catch (e) {
    // ignore
  }
}

async function handleFinish() {
  const ok = await confirm('标记完成后就不倒计时了，确定？', '目标达成')
  if (!ok) {
    return
  }
  try {
    await finishGoal(goalId.value)
    toast('恭喜，目标完成了', 'success')
    await loadDetail()
  } catch (e) {
    // ignore
  }
}

function goEdit() {
  uni.navigateTo({ url: `/pages/goal/edit?id=${goalId.value}` })
}

function goAddTodo() {
  // 待办页是小程序的 tabBar 页，switchTab 不能带参数，
  // 只能把目标 id 先存在本地，待办页 onShow 时再取出来
  uni.setStorageSync('jiyi_todo_goal', goalId.value)
  navTo('/pages/todo/todo')
}
</script>

<style lang="scss" scoped>
.detail {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 1000px;
}

.detail__hero {
  background-color: $c-surface;
  border-radius: $radius-lg;
  border-left: 8rpx solid $c-primary;
  padding: $space-lg;
  box-shadow: $shadow-card;
}

.detail__hero-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: $space-sm;
}

.detail__name {
  font-size: 46rpx;
  font-weight: 600;
  color: $c-text;
  line-height: 1.35;
}

.detail__edit {
  flex-shrink: 0;
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.detail__desc {
  display: block;
  margin-top: $space-sm;
  font-size: $fs-sm;
  color: $c-text-secondary;
  line-height: 1.7;
}

.detail__cd {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  margin-top: $space-lg;
}

.detail__cd-item {
  display: flex;
  align-items: baseline;
  margin-right: $space-md;
}

.detail__cd-num {
  font-size: 64rpx;
  font-weight: 700;
  color: $c-text;
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}

.detail__cd-unit {
  margin-left: 4rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.detail__cd-hint {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.detail__cd-over {
  font-size: $fs-md;
  color: $c-accent;
}

.detail__progress {
  display: flex;
  align-items: center;
  gap: $space-sm;
  margin-top: $space-md;
}

.detail__bar {
  flex: 1;
  height: 12rpx;
  border-radius: $radius-pill;
  background-color: $c-bg;
  overflow: hidden;
}

.detail__fill {
  height: 100%;
  border-radius: $radius-pill;
  transition: width 0.4s ease;
}

.detail__percent {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
  min-width: 80rpx;
  text-align: right;
}

.detail__progress-hint {
  display: block;
  margin-top: 10rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.detail__finish {
  margin-top: $space-lg;
  height: 76rpx;
  border-radius: $radius-pill;
  border: 2rpx solid $c-primary;
  color: $c-primary-dark;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    background-color: $c-primary-light;
  }
}

.detail__done-tag {
  margin-top: $space-lg;
  height: 76rpx;
  border-radius: $radius-pill;
  background-color: $c-bg;
  color: $c-text-muted;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail__split {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.detail__block-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.detail__block-sub {
  font-size: $fs-sm;
  color: $c-text-muted;
}

.detail__block-more {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.detail__ms {
  display: flex;
  align-items: flex-start;
  padding: $space-sm 0;
  border-bottom: 1rpx solid $c-border;

  &:last-of-type {
    border-bottom: none;
  }
}

.detail__ms-dot {
  width: 30rpx;
  height: 30rpx;
  border-radius: 50%;
  border: 2rpx solid $c-border;
  margin-right: $space-sm;
  margin-top: 8rpx;
  flex-shrink: 0;

  &.is-done {
    background-color: $c-primary;
    border-color: $c-primary;
  }
}

.detail__ms-body {
  flex: 1;
  min-width: 0;
}

.detail__ms-name {
  display: block;
  font-size: $fs-md;
  color: $c-text;

  &.is-done {
    color: $c-text-muted;
    text-decoration: line-through;
  }
}

.detail__ms-meta {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.detail__ms-del {
  flex-shrink: 0;
  padding: 0 8rpx;
  font-size: $fs-md;
  color: $c-text-muted;
}

.detail__ms-empty,
.detail__todo-empty {
  padding: $space-md 0;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.detail__ms-add {
  display: flex;
  gap: $space-sm;
  margin-top: $space-sm;
}

.detail__ms-input {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: $fs-sm;
}

.detail__ms-add-btn {
  flex-shrink: 0;
  padding: 0 $space-lg;
  border-radius: $radius-md;
  background-color: $c-primary-light;
  color: $c-primary-dark;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
}

.detail__todo {
  display: flex;
  align-items: flex-start;
  padding: $space-sm 0;
  border-bottom: 1rpx solid $c-border;

  &:last-child {
    border-bottom: none;
  }
}

.detail__todo-check {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 2rpx solid $c-border;
  margin-right: $space-sm;
  margin-top: 4rpx;
  flex-shrink: 0;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    left: -16rpx;
    right: -16rpx;
    top: -16rpx;
    bottom: -16rpx;
  }

  &.is-done {
    background-color: $c-primary;
    border-color: $c-primary;

    &::after {
      content: '';
      position: absolute;
      left: 11rpx;
      top: 5rpx;
      width: 8rpx;
      height: 16rpx;
      border-right: 3rpx solid #fff;
      border-bottom: 3rpx solid #fff;
      transform: rotate(45deg);
    }
  }
}

.detail__todo-title {
  display: block;
  font-size: $fs-md;
  color: $c-text;

  &.is-done {
    color: $c-text-muted;
    text-decoration: line-through;
  }
}

.detail__todo-meta {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;

  &.is-overdue {
    color: $c-accent;
  }
}

.detail__loading {
  padding: $space-xl;
  text-align: center;
  font-size: $fs-sm;
  color: $c-text-muted;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .detail__split {
    display: grid;
    grid-template-columns: 1fr 1fr;
    align-items: start;
  }
}
/* #endif */
</style>
