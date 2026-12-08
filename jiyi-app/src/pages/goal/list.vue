<template>
  <PageShell title="目标">
    <view class="goals">
      <view class="goals__head">
        <view>
          <text class="goals__heading">我的目标</text>
          <text class="goals__sub">定了截止日，倒计时会自己跑</text>
        </view>
        <view class="goals__add" @click="goEdit">
          <text>＋ 新目标</text>
        </view>
      </view>

      <view class="goals__tabs">
        <view
          v-for="tab in tabs"
          :key="tab.key"
          class="goals__tab"
          :class="{ 'is-active': status === tab.key }"
          @click="status = tab.key"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>

      <EmptyState
        v-if="!loading && !visibleGoals.length"
        :title="status === 'done' ? '还没有完成的目标' : '还没有目标'"
        desc="写下一个想做到的事，再拆成待办慢慢推进"
        action="定一个目标"
        @action="goEdit"
      />

      <view class="goals__grid">
        <view
          v-for="goal in visibleGoals"
          :key="goal.id"
          class="goals__card"
          :style="{ borderLeftColor: goal.themeColor }"
          @click="openDetail(goal.id)"
        >
          <view class="goals__card-top">
            <text class="goals__name">{{ goal.name }}</text>
            <text class="goals__status" :class="'is-' + goal.status">{{ statusText(goal) }}</text>
          </view>

          <text v-if="goal.description" class="goals__desc">{{ goal.description }}</text>

          <view v-if="goal.status === 'doing'" class="goals__countdown">
            <block v-if="!goal.expired">
              <text class="goals__cd-num">{{ goal.daysLeft }}</text>
              <text class="goals__cd-unit">天</text>
              <text class="goals__cd-num goals__cd-num--small">{{ goal.hoursLeft }}</text>
              <text class="goals__cd-unit">时</text>
              <text class="goals__cd-num goals__cd-num--small">{{ goal.minutesLeft }}</text>
              <text class="goals__cd-unit">分</text>
              <text class="goals__cd-hint">后到截止日</text>
            </block>
            <text v-else class="goals__cd-over">已经过了截止日，回头看看做到哪了</text>
          </view>

          <view class="goals__progress">
            <view class="goals__bar">
              <view
                class="goals__fill"
                :style="{ width: goal.percent + '%', backgroundColor: goal.themeColor }"
              ></view>
            </view>
            <text class="goals__percent">{{ goal.percent }}%</text>
          </view>

          <view class="goals__meta">
            <text>里程碑 {{ goal.milestoneDone }}/{{ goal.milestoneTotal }}</text>
            <text>待办 {{ goal.todoDone }}/{{ goal.todoTotal }}</text>
            <text class="goals__deadline">{{ goal.deadline }} 截止</text>
          </view>
        </view>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import EmptyState from '@/components/EmptyState.vue'
import { listGoals } from '@/api/plan'
import { useUserStore } from '@/stores/user'
import type { GoalItem } from '@/types/models'

type GoalFilter = 'doing' | 'done' | 'all'

const tabs: { key: GoalFilter; label: string }[] = [
  { key: 'doing', label: '进行中' },
  { key: 'done', label: '已完成' },
  { key: 'all', label: '全部' }
]

const userStore = useUserStore()
const goals = ref<GoalItem[]>([])
const status = ref<GoalFilter>('doing')
const loading = ref(false)

const visibleGoals = computed(() => {
  if (status.value === 'all') {
    return goals.value
  }
  return goals.value.filter((g) => g.status === status.value)
})

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadGoals()
})

async function loadGoals() {
  loading.value = true
  try {
    goals.value = await listGoals()
  } catch (e) {
    // 提示已统一弹过
  } finally {
    loading.value = false
  }
}

function statusText(goal: GoalItem) {
  if (goal.status === 'done') {
    return '已完成'
  }
  if (goal.status === 'archived') {
    return '已归档'
  }
  return goal.expired ? '已到期' : '进行中'
}

function openDetail(id: string) {
  uni.navigateTo({ url: `/pages/goal/detail?id=${id}` })
}

function goEdit() {
  uni.navigateTo({ url: '/pages/goal/edit' })
}
</script>

<style lang="scss" scoped>
.goals {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.goals__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}

.goals__heading {
  display: block;
  font-size: 44rpx;
  font-weight: 600;
  color: $c-text;
}

.goals__sub {
  display: block;
  margin-top: 6rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.goals__add {
  height: 68rpx;
  padding: 0 $space-lg;
  border-radius: $radius-pill;
  background-color: $c-primary;
  color: #fff;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
}

.goals__tabs {
  display: flex;
  gap: 8rpx;
}

.goals__tab {
  padding: 8rpx 26rpx;
  border-radius: $radius-pill;
  background-color: $c-surface;
  border: 2rpx solid $c-border;
  font-size: $fs-sm;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-primary-light;
    border-color: $c-primary;
    color: $c-primary-dark;
  }
}

.goals__grid {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.goals__card {
  background-color: $c-surface;
  border-radius: $radius-lg;
  border-left: 8rpx solid $c-primary;
  padding: $space-lg;
  box-shadow: $shadow-card;

  &:active {
    background-color: #fcfcfa;
  }
}

.goals__card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-sm;
}

.goals__name {
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.goals__status {
  flex-shrink: 0;
  font-size: $fs-xs;
  padding: 2rpx 14rpx;
  border-radius: $radius-sm;
  color: $c-primary-dark;
  background-color: $c-primary-light;

  &.is-done {
    color: $c-text-secondary;
    background-color: $c-bg;
  }

  &.is-archived {
    color: $c-text-muted;
    background-color: $c-bg;
  }
}

.goals__desc {
  display: block;
  margin-top: 8rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.goals__countdown {
  display: flex;
  align-items: baseline;
  margin-top: $space-md;
}

.goals__cd-num {
  font-size: 52rpx;
  font-weight: 700;
  color: $c-text;
  font-variant-numeric: tabular-nums;
  line-height: 1.1;
}

.goals__cd-num--small {
  margin-left: $space-sm;
  font-size: 40rpx;
  color: $c-text-secondary;
}

.goals__cd-unit {
  margin-left: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.goals__cd-hint {
  margin-left: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.goals__cd-over {
  font-size: $fs-sm;
  color: $c-accent;
}

.goals__progress {
  display: flex;
  align-items: center;
  gap: $space-sm;
  margin-top: $space-md;
}

.goals__bar {
  flex: 1;
  height: 10rpx;
  border-radius: $radius-pill;
  background-color: $c-bg;
  overflow: hidden;
}

.goals__fill {
  height: 100%;
  border-radius: $radius-pill;
  transition: width 0.4s ease;
}

.goals__percent {
  font-size: $fs-sm;
  color: $c-text-secondary;
  min-width: 72rpx;
  text-align: right;
}

.goals__meta {
  display: flex;
  align-items: center;
  gap: $space-md;
  margin-top: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.goals__deadline {
  margin-left: auto;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .goals__grid {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    align-items: start;
  }
}
/* #endif */
</style>
