<template>
  <PageShell title="首页">
    <view class="home">
      <!-- 问候区 -->
      <view class="home__greet">
        <view class="home__greet-left">
          <text class="home__hello">{{ greeting }}，{{ nickname || '朋友' }}</text>
          <text class="home__motto">{{ motto || '今天也记一笔吧' }}</text>
        </view>
        <view class="home__today">
          <text class="home__today-value">+{{ todayGrowth }}</text>
          <text class="home__today-label">今日成长</text>
        </view>
      </view>

      <!-- 最近的目标倒计时 -->
      <view
        v-if="mainGoal"
        class="home__countdown"
        :style="{ borderLeftColor: mainGoal.themeColor }"
        @click="openGoal(mainGoal.id)"
      >
        <view class="home__cd-head">
          <text class="home__cd-name">{{ mainGoal.name }}</text>
          <text class="home__cd-label">{{ mainGoal.expired ? '已到截止日' : '距离截止' }}</text>
        </view>
        <view class="home__cd-time">
          <view class="home__cd-num">
            <text class="home__cd-value">{{ remain.days }}</text>
            <text class="home__cd-unit">天</text>
          </view>
          <view class="home__cd-num">
            <text class="home__cd-value">{{ remain.hours }}</text>
            <text class="home__cd-unit">时</text>
          </view>
          <view class="home__cd-num">
            <text class="home__cd-value">{{ remain.minutes }}</text>
            <text class="home__cd-unit">分</text>
          </view>
        </view>
        <view class="home__cd-bar">
          <view
            class="home__cd-fill"
            :style="{ width: mainGoal.percent + '%', backgroundColor: mainGoal.themeColor }"
          ></view>
        </view>
        <text class="home__cd-progress">
          已推进 {{ mainGoal.percent }}%，{{ mainGoal.todoDone }}/{{ mainGoal.todoTotal }} 项待办完成
        </text>
      </view>

      <!-- 快捷入口 -->
      <view class="home__quick">
        <view class="home__quick-item" @click="go('/pages/record/edit')">
          <text class="home__quick-mark">记</text>
          <text class="home__quick-text">写记录</text>
        </view>
        <view class="home__quick-item" @click="go('/pages/todo/todo')">
          <text class="home__quick-mark">办</text>
          <text class="home__quick-text">加待办</text>
        </view>
        <view class="home__quick-item" @click="go('/pages/note/edit')">
          <text class="home__quick-mark">笔</text>
          <text class="home__quick-text">写笔记</text>
        </view>
        <view class="home__quick-item" @click="go('/pages/stats/stats')">
          <text class="home__quick-mark">统</text>
          <text class="home__quick-text">看统计</text>
        </view>
      </view>

      <!-- 今日待办 -->
      <view class="card">
        <view class="row-between home__card-head">
          <text class="home__card-title">今天要做</text>
          <text class="home__card-more" @click="go('/pages/todo/todo')">全部待办</text>
        </view>

        <view v-if="!dueList.length" class="home__todo-empty">
          <text>今天没有到期的待办，轻松一点</text>
        </view>

        <view v-for="todo in dueList" :key="todo.id" class="home__todo" @click="toggleTodo(todo)">
          <view class="home__check" :class="{ 'is-done': todo.done === 1 }"></view>
          <view class="home__todo-body">
            <text class="home__todo-title" :class="{ 'is-done': todo.done === 1 }">
              {{ todo.title }}
            </text>
            <text class="home__todo-meta" :class="{ 'is-overdue': todo.overdue }">
              {{ todo.goalName || '独立待办' }} · {{ deadlineText(todo.deadline, todo.done) }}
            </text>
          </view>
        </view>
      </view>

      <!-- 记录流 + 热力图 -->
      <view class="home__split">
        <view class="home__stream">
          <view class="row-between home__card-head">
            <text class="home__card-title">最近记录</text>
            <text class="home__card-more" @click="go('/pages/record/edit')">写一条</text>
          </view>

          <EmptyState
            v-if="!records.length"
            title="还没有记录"
            desc="今天写一条，成长值就动起来了"
            action="去写一条"
            @action="go('/pages/record/edit')"
          />

          <view v-for="item in records" :key="item.id" class="home__record">
            <GrowthCard :record="item" @click="openRecord(item.id)" />
          </view>
        </view>

        <view class="home__side">
          <view class="card">
            <view class="row-between home__card-head">
              <text class="home__card-title">成长足迹</text>
              <text class="home__card-sub">近 20 周</text>
            </view>
            <Heatmap :cells="heatCells" />
          </view>
        </view>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onHide, onShow, onUnload } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import GrowthCard from '@/components/GrowthCard.vue'
import Heatmap from '@/components/Heatmap.vue'
import EmptyState from '@/components/EmptyState.vue'
import { useUserStore } from '@/stores/user'
import { getHeatmap, pageRecords } from '@/api/record'
import { dueTodos, completeTodo, reopenTodo, listGoals } from '@/api/plan'
import { getOverview } from '@/api/insight'
import { navTo } from '@/utils/nav'
import { deadlineText } from '@/utils/format'
import { toast, vibrate } from '@/utils/ui'
import type { GoalItem, HeatCell, Overview, RecordItem, TodoItem } from '@/types/models'

const userStore = useUserStore()

const overview = ref<Overview | null>(null)
const goals = ref<GoalItem[]>([])
const dueList = ref<TodoItem[]>([])
const records = ref<RecordItem[]>([])
const heatCells = ref<HeatCell[]>([])
const now = ref(Date.now())

let clock: any = null

const nickname = computed(() => userStore.nickname)
const motto = computed(() => (userStore.profile ? userStore.profile.motto : ''))

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '还没睡'
  if (hour < 11) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

/** 挑一个"最主要"的目标展示：进行中、没过期、离截止最近的 */
const mainGoal = computed(() => {
  const doing = goals.value.filter((g) => g.status === 'doing')
  if (!doing.length) {
    return null
  }
  const alive = doing.filter((g) => !g.expired)
  if (alive.length) {
    return alive.slice().sort((a, b) => a.daysLeft - b.daysLeft)[0]
  }
  return doing[0]
})

const remain = computed(() => {
  if (!mainGoal.value) {
    return { days: 0, hours: 0, minutes: 0 }
  }
  const end = new Date(`${mainGoal.value.deadline.replace(/-/g, '/')} 23:59:59`).getTime()
  const diff = end - now.value
  if (diff <= 0) {
    return { days: 0, hours: 0, minutes: 0 }
  }
  return {
    days: Math.floor(diff / 86400000),
    hours: Math.floor(diff / 3600000) % 24,
    minutes: Math.floor(diff / 60000) % 60
  }
})

const todayGrowth = computed(() => {
  if (!heatCells.value.length) {
    return 0
  }
  return heatCells.value[heatCells.value.length - 1].value || 0
})

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  userStore.ensureProfile()
  loadAll()
  startClock()
})

onHide(() => stopClock())
onUnload(() => stopClock())

function startClock() {
  stopClock()
  // 倒计时每 30 秒刷一次就够了，秒级跳动对眼睛不友好
  clock = setInterval(() => {
    now.value = Date.now()
  }, 30000)
}

function stopClock() {
  if (clock) {
    clearInterval(clock)
    clock = null
  }
}

async function loadAll() {
  try {
    const [overviewData, goalList, dueListData, recordPage, heat] = await Promise.all([
      getOverview(),
      listGoals(),
      dueTodos(),
      pageRecords({ current: 1, size: 5 }),
      getHeatmap()
    ])
    overview.value = overviewData
    goals.value = goalList
    dueList.value = dueListData
    records.value = recordPage.records
    heatCells.value = heat
    now.value = Date.now()
  } catch (e) {
    // 首页并发拉四个接口，个别失败先不打扰用户，下次 onShow 会再拉
  }
}

async function toggleTodo(todo: TodoItem) {
  try {
    if (todo.done === 1) {
      await reopenTodo(todo.id)
    } else {
      await completeTodo(todo.id)
      vibrate()
      toast('完成，+2 成长值', 'success')
    }
    await Promise.all([loadAll(), userStore.refreshProfile()])
  } catch (e) {
    // 失败提示已经由 request 弹过
  }
}

function openRecord(id: string) {
  uni.navigateTo({ url: `/pages/record/detail?id=${id}` })
}

function openGoal(id: string) {
  uni.navigateTo({ url: `/pages/goal/detail?id=${id}` })
}

function go(path: string) {
  navTo(path)
}
</script>

<style lang="scss" scoped>
.home {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.home__greet {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  padding: $space-sm 0 $space-xs;
}

.home__hello {
  display: block;
  font-size: 48rpx;
  font-weight: 600;
  color: $c-text;
}

.home__motto {
  display: block;
  margin-top: 8rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.home__today {
  text-align: right;
}

.home__today-value {
  display: block;
  font-size: 44rpx;
  font-weight: 700;
  color: $c-primary;
}

.home__today-label {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.home__countdown {
  background-color: $c-surface;
  border-radius: $radius-lg;
  border-left: 8rpx solid $c-primary;
  padding: $space-md $space-lg;
  box-shadow: $shadow-card;
}

.home__cd-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.home__cd-name {
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.home__cd-label {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.home__cd-time {
  display: flex;
  align-items: baseline;
  gap: $space-md;
  margin-top: $space-sm;
}

.home__cd-num {
  display: flex;
  align-items: baseline;
}

.home__cd-value {
  font-size: 64rpx;
  font-weight: 700;
  color: $c-text;
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}

.home__cd-unit {
  margin-left: 4rpx;
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.home__cd-bar {
  margin-top: $space-sm;
  height: 10rpx;
  border-radius: $radius-pill;
  background-color: $c-bg;
  overflow: hidden;
}

.home__cd-fill {
  height: 100%;
  border-radius: $radius-pill;
  transition: width 0.4s ease;
}

.home__cd-progress {
  display: block;
  margin-top: 10rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.home__quick {
  display: flex;
  gap: $space-sm;
}

.home__quick-item {
  flex: 1;
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-sm 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: $shadow-card;

  &:active {
    background-color: $c-primary-light;
  }
}

.home__quick-mark {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: $c-primary-light;
  color: $c-primary-dark;
  font-size: $fs-md;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8rpx;
}

.home__quick-text {
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.home__card-head {
  margin-bottom: $space-sm;
}

.home__card-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.home__card-sub {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.home__card-more {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.home__todo {
  display: flex;
  align-items: flex-start;
  padding: $space-sm 0;
  border-bottom: 1rpx solid $c-border;

  &:last-child {
    border-bottom: none;
  }
}

.home__check {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  border: 2rpx solid $c-border;
  margin-right: $space-sm;
  margin-top: 4rpx;
  flex-shrink: 0;
  position: relative;

  /* 圆点看着小，实际点按区域往四周放一圈，手机上不至于点不中 */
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
    position: relative;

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

.home__todo-body {
  flex: 1;
  min-width: 0;
}

.home__todo-title {
  display: block;
  font-size: $fs-md;
  color: $c-text;

  &.is-done {
    color: $c-text-muted;
    text-decoration: line-through;
  }
}

.home__todo-meta {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;

  &.is-overdue {
    color: $c-accent;
  }
}

.home__todo-empty {
  padding: $space-md 0;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.home__split {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.home__record + .home__record {
  margin-top: $space-sm;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .home__split {
    display: grid;
    grid-template-columns: 1.55fr 1fr;
    align-items: start;
    gap: $space-lg;
  }
}
/* #endif */
</style>
