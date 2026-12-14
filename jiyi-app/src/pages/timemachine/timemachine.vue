<template>
  <PageShell title="时光机" back>
    <view class="tm">
      <view class="tm__head">
        <view>
          <text class="tm__heading">回到某一天</text>
          <text class="tm__sub">看看那天写了什么、做完了什么</text>
        </view>
        <text v-if="!isToday" class="tm__today-link" @click="goToday">回到今天</text>
      </view>

      <view class="tm__nav">
        <text class="tm__arrow" @click="shiftDay(-1)">‹</text>
        <picker mode="date" :value="date" :end="todayStr" @change="onPickDate">
          <view class="tm__date">
            <text class="tm__date-value">{{ date }}</text>
            <text class="tm__date-week">{{ weekday(date) }}</text>
          </view>
        </picker>
        <text class="tm__arrow" :class="{ 'is-disabled': isToday }" @click="shiftDay(1)">›</text>
      </view>

      <view v-if="snapshot" class="tm__card">
        <view class="tm__summary">
          <text class="tm__summary-text">{{ snapshot.summary }}</text>
          <view v-if="snapshot.growthSum" class="tm__growth">
            <text class="tm__growth-num">+{{ snapshot.growthSum }}</text>
            <text class="tm__growth-label">成长值</text>
          </view>
        </view>

        <view v-if="snapshot.empty" class="tm__empty">
          <text>这一天什么都没留下，也许在休息</text>
        </view>

        <view v-if="snapshot.records.length" class="tm__block">
          <text class="tm__block-title">记录</text>
          <view v-for="record in snapshot.records" :key="record.id" class="tm__record">
            <text class="tm__record-time">{{ timePart(record.createTime) || '当天' }}</text>
            <text class="tm__record-text">{{ record.content }}</text>
          </view>
        </view>

        <view v-if="snapshot.todosDone.length" class="tm__block">
          <text class="tm__block-title">完成的事</text>
          <view v-for="todo in snapshot.todosDone" :key="todo.id" class="tm__line">
            <view class="tm__dot tm__dot--done"></view>
            <text class="tm__line-text">{{ todo.title }}</text>
          </view>
        </view>

        <view v-if="snapshot.notes.length" class="tm__block">
          <text class="tm__block-title">写的笔记</text>
          <view v-for="note in snapshot.notes" :key="note.id" class="tm__line" @click="openNote(note.id)">
            <view class="tm__dot"></view>
            <text class="tm__line-text">{{ note.title }}</text>
          </view>
        </view>

        <view v-if="snapshot.milestones.length" class="tm__block">
          <text class="tm__block-title">拿下的里程碑</text>
          <view v-for="(name, index) in snapshot.milestones" :key="index" class="tm__line">
            <view class="tm__dot tm__dot--flag"></view>
            <text class="tm__line-text">{{ name }}</text>
          </view>
        </view>
      </view>

      <view class="card tm__last-year">
        <view class="row-between">
          <text class="tm__block-title">去年今日</text>
          <text class="tm__last-year-hint">{{ lastYearEmpty ? '那天没写' : lastYear.length + ' 条' }}</text>
        </view>
        <view v-if="lastYearEmpty" class="tm__last-empty">
          <text>去年的今天还没开始记录，明年这天就有得看了</text>
        </view>
        <view v-for="record in lastYear" :key="record.id" class="tm__last-item" @click="openRecord(record.id)">
          <text class="tm__last-content">{{ record.content }}</text>
          <view class="tm__last-meta">
            <text class="tm__last-mood">{{ moodText(record.mood) }}</text>
            <text class="tm__last-growth">+{{ record.growthValue }}</text>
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
import { daySnapshot, lastYearToday } from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { moodText, timePart, toDateOnly, weekday } from '@/utils/format'
import type { DaySnapshot, RecordItem } from '@/types/models'

const userStore = useUserStore()

const snapshot = ref<DaySnapshot | null>(null)
const lastYear = ref<RecordItem[]>([])
const loading = ref(false)

const todayStr = toDateOnly(new Date())
const date = ref(todayStr)
const isToday = computed(() => date.value === todayStr)
const lastYearEmpty = computed(() => !lastYear.value.length)

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadSnapshot()
  loadLastYear()
})

async function loadSnapshot() {
  loading.value = true
  try {
    snapshot.value = await daySnapshot(date.value)
  } catch (e) {
    snapshot.value = null
  } finally {
    loading.value = false
  }
}

async function loadLastYear() {
  try {
    lastYear.value = await lastYearToday()
  } catch (e) {
    lastYear.value = []
  }
}

function shiftDay(delta: number) {
  const current = new Date(`${date.value}T12:00:00`).getTime()
  const next = new Date(current + delta * 86400000)
  const nextStr = toDateOnly(next)
  if (nextStr > todayStr) {
    return
  }
  date.value = nextStr
  loadSnapshot()
}

function onPickDate(e: any) {
  date.value = e.detail.value
  loadSnapshot()
}

function goToday() {
  date.value = todayStr
  loadSnapshot()
}

function openRecord(id: string) {
  uni.navigateTo({ url: `/pages/record/detail?id=${id}` })
}

function openNote(id: string) {
  uni.navigateTo({ url: `/pages/note/edit?id=${id}` })
}
</script>

<style lang="scss" scoped>
.tm {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 860px;
}

.tm__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}

.tm__heading {
  display: block;
  font-size: 44rpx;
  font-weight: 600;
  color: $c-text;
}

.tm__sub {
  display: block;
  margin-top: 6rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.tm__today-link {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.tm__nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: $c-surface;
  border-radius: $radius-pill;
  padding: $space-xs $space-md;
  box-shadow: $shadow-card;
}

.tm__arrow {
  width: 64rpx;
  text-align: center;
  font-size: 48rpx;
  color: $c-text-secondary;
  line-height: 1;

  &.is-disabled {
    color: $c-border;
  }
}

.tm__date {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
}

.tm__date-value {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.tm__date-week {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tm__card {
  background-color: $c-surface;
  border-radius: $radius-lg;
  padding: $space-lg;
  box-shadow: $shadow-card;
}

.tm__summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-md;
}

.tm__summary-text {
  flex: 1;
  font-size: $fs-md;
  color: $c-text;
  line-height: 1.7;
}

.tm__growth {
  flex-shrink: 0;
  text-align: right;
}

.tm__growth-num {
  display: block;
  font-size: $fs-xl;
  font-weight: 700;
  color: $c-primary;
}

.tm__growth-label {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tm__empty {
  padding: $space-lg 0 $space-sm;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.tm__block {
  margin-top: $space-lg;
}

.tm__block-title {
  font-size: $fs-sm;
  font-weight: 600;
  color: $c-text-secondary;
}

.tm__record {
  display: flex;
  gap: $space-sm;
  margin-top: $space-sm;
}

.tm__record-time {
  flex-shrink: 0;
  font-size: $fs-xs;
  color: $c-text-muted;
  padding-top: 4rpx;
}

.tm__record-text {
  flex: 1;
  font-size: $fs-sm;
  color: $c-text;
  line-height: 1.7;
}

.tm__line {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: $space-sm;
}

.tm__dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background-color: $c-border;

  &--done {
    background-color: $c-primary;
  }

  &--flag {
    background-color: $c-accent;
  }
}

.tm__line-text {
  font-size: $fs-sm;
  color: $c-text;
}

.tm__last-year-hint {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tm__last-empty {
  padding: $space-md 0 0;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.tm__last-item {
  margin-top: $space-md;
  padding-top: $space-sm;
  border-top: 1rpx solid $c-border;
}

.tm__last-content {
  display: block;
  font-size: $fs-sm;
  color: $c-text;
  line-height: 1.7;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.tm__last-meta {
  display: flex;
  gap: $space-md;
  margin-top: 6rpx;
}

.tm__last-mood {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tm__last-growth {
  font-size: $fs-xs;
  color: $c-primary;
}
</style>
