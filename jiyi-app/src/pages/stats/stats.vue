<template>
  <PageShell title="统计" back>
    <view class="stats">
      <view class="stats__head">
        <text class="stats__heading">成长数据</text>
        <text class="stats__sub">数字不吓人，只是提醒你一直在往前走</text>
      </view>

      <view class="stats__overview">
        <StatCard label="总成长值" :value="overview ? overview.totalGrowth : 0" hint="记录和待办都会加" />
        <StatCard label="记录" :value="overview ? overview.recordCount : 0" hint="条" color="#6B7FA8" />
        <StatCard
          label="待办完成率"
          :value="overview ? overview.todoRate + '%' : '0%'"
          :hint="overview ? `${overview.todoDone}/${overview.todoTotal}` : ''"
          color="#C2703F"
        />
        <StatCard label="连续记录" :value="overview ? overview.streakDays : 0" hint="天" color="#7C8C5A" />
      </view>

      <view class="card">
        <view class="row-between">
          <text class="stats__card-title">近 30 天情绪</text>
          <text class="stats__card-sub">-5 到 +5</text>
        </view>
        <view class="stats__chart">
          <view v-for="(bar, index) in trendBars" :key="index" class="stats__bar-slot">
            <view class="stats__bar" :style="{ height: bar.height + '%', backgroundColor: bar.color }"></view>
            <text v-if="index % 5 === 0" class="stats__bar-label">{{ bar.label }}</text>
          </view>
        </view>
        <view v-if="!hasTrendData" class="stats__chart-empty">
          <text>这一个月还没攒下情绪数据</text>
        </view>
      </view>

      <view class="stats__split">
        <view class="card">
          <text class="stats__card-title">成长从哪来</text>
          <view class="stats__source-bar">
            <view
              v-for="item in sourceList"
              :key="item.source"
              class="stats__source-seg"
              :style="{ width: item.percent + '%', backgroundColor: sourceColor(item.source) }"
            ></view>
          </view>
          <view class="stats__legend">
            <view v-for="item in sourceList" :key="item.source" class="stats__legend-item">
              <view class="stats__dot" :style="{ backgroundColor: sourceColor(item.source) }"></view>
              <text class="stats__legend-name">{{ sourceName(item.source) }}</text>
              <text class="stats__legend-value">{{ item.count }} 次 · {{ item.percent }}%</text>
            </view>
          </view>
          <text v-if="!totalSource" class="stats__hint">还没有行为数据，先去记一条</text>
        </view>

        <view class="card">
          <view class="row-between">
            <text class="stats__card-title">复盘一下</text>
            <view class="stats__period">
              <text
                class="stats__period-item"
                :class="{ 'is-active': period === 'week' }"
                @click="switchPeriod('week')"
              >本周</text>
              <text
                class="stats__period-item"
                :class="{ 'is-active': period === 'month' }"
                @click="switchPeriod('month')"
              >本月</text>
            </view>
          </view>

          <view v-if="report" class="stats__report">
            <text class="stats__summary">{{ report.summary }}</text>
            <view v-for="(item, index) in report.highlights" :key="index" class="stats__highlight">
              <text class="stats__highlight-dot">·</text>
              <text class="stats__highlight-text">{{ item }}</text>
            </view>
            <view class="stats__report-meta">
              <text>{{ report.startDate }} 至 {{ report.endDate }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="card">
        <view class="row-between">
          <text class="stats__card-title">徽章墙</text>
          <text class="stats__card-sub">{{ achievedCount }}/{{ badges.length }}</text>
        </view>
        <view class="stats__badges">
          <view
            v-for="badge in badges"
            :key="badge.code"
            class="stats__badge"
            :class="{ 'is-locked': !badge.achieved }"
          >
            <view class="stats__badge-icon" :class="{ 'is-locked': !badge.achieved }">
              <text>{{ iconText(badge.icon) }}</text>
            </view>
            <text class="stats__badge-name">{{ badge.name }}</text>
            <text class="stats__badge-desc">{{ badge.description }}</text>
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
import StatCard from '@/components/StatCard.vue'
import {
  emotionTrend,
  getOverview,
  getReport,
  growthSource,
  listBadges
} from '@/api/insight'
import { useUserStore } from '@/stores/user'
import type { BadgeItem, EmotionPoint, Overview, ReviewReport, SourceShare } from '@/types/models'

const SOURCE_COLORS: Record<string, string> = {
  record: '#5B8C7B',
  todo: '#C2703F',
  note: '#6B7FA8'
}

const ICON_TEXT: Record<string, string> = {
  sprout: '芽',
  flame: '焰',
  moon: '月',
  gem: '石',
  crown: '冠',
  flag: '旗',
  pen: '笔'
}

const userStore = useUserStore()

const overview = ref<Overview | null>(null)
const points = ref<EmotionPoint[]>([])
const sourceList = ref<SourceShare[]>([])
const report = ref<ReviewReport | null>(null)
const badges = ref<BadgeItem[]>([])
const period = ref<'week' | 'month'>('week')

const trendBars = computed(() => {
  return points.value.map((p) => {
    if (p.mood === null) {
      return { label: shortDate(p.date), height: 3, color: '#EDEBE6' }
    }
    // 把 -5..5 映射成 10%..100% 的高度，太矮的给个下限，不然看不见
    const height = Math.max(10, Math.round(((p.mood + 5) / 10) * 100))
    let color = '#BFD5CB'
    if (p.mood >= 3) {
      color = '#5B8C7B'
    } else if (p.mood >= 0) {
      color = '#9BBBAD'
    } else {
      color = '#C2703F'
    }
    return { label: shortDate(p.date), height, color }
  })
})

const hasTrendData = computed(() => points.value.some((p) => p.mood !== null))

const totalSource = computed(() => sourceList.value.reduce((sum, item) => sum + item.count, 0))

const achievedCount = computed(() => badges.value.filter((b) => b.achieved).length)

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadAll()
})

async function loadAll() {
  try {
    const [ov, trend, src, badgeList] = await Promise.all([
      getOverview(),
      emotionTrend(30),
      growthSource(),
      listBadges()
    ])
    overview.value = ov
    points.value = trend
    sourceList.value = src
    badges.value = badgeList
  } catch (e) {
    // 统一错误提示在 request 里
  }
  loadReport()
}

async function loadReport() {
  try {
    report.value = await getReport(period.value)
  } catch (e) {
    report.value = null
  }
}

function switchPeriod(value: 'week' | 'month') {
  if (period.value === value) {
    return
  }
  period.value = value
  loadReport()
}

function sourceColor(source: string) {
  return SOURCE_COLORS[source] || '#9AA39D'
}

function sourceName(source: string) {
  if (source === 'record') {
    return '成长记录'
  }
  if (source === 'todo') {
    return '完成待办'
  }
  if (source === 'note') {
    return '发布笔记'
  }
  return source
}

function iconText(icon: string) {
  return ICON_TEXT[icon] || '·'
}

/** '2026-12-09' -> '12-09'，图上只标月日就够 */
function shortDate(date: string) {
  return date.substring(5)
}
</script>

<style lang="scss" scoped>
.stats {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 1000px;
}

.stats__head {
  display: flex;
  align-items: baseline;
  gap: $space-sm;
}

.stats__heading {
  font-size: 44rpx;
  font-weight: 600;
  color: $c-text;
}

.stats__sub {
  font-size: $fs-sm;
  color: $c-text-muted;
}

.stats__overview {
  display: flex;
  flex-wrap: wrap;
  gap: $space-sm;
}

.stats__overview > * {
  flex: 1 1 45%;
}

.stats__card-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.stats__card-sub {
  font-size: $fs-xs;
  color: $c-text-muted;
}

/* ---------- 情绪条形图 ---------- */

.stats__chart {
  display: flex;
  align-items: flex-end;
  gap: 4rpx;
  height: 200rpx;
  margin-top: $space-md;
}

.stats__bar-slot {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  align-items: center;
}

.stats__bar {
  width: 100%;
  max-width: 24rpx;
  border-radius: 4rpx 4rpx 0 0;
  min-height: 4rpx;
}

.stats__bar-label {
  margin-top: 6rpx;
  font-size: 18rpx;
  color: $c-text-muted;
  white-space: nowrap;
}

.stats__chart-empty {
  padding-top: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

/* ---------- 来源占比 ---------- */

.stats__source-bar {
  display: flex;
  height: 18rpx;
  border-radius: $radius-pill;
  overflow: hidden;
  background-color: $c-bg;
  margin: $space-md 0 $space-sm;
}

.stats__source-seg {
  height: 100%;
}

.stats__legend {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.stats__legend-item {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.stats__dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
}

.stats__legend-name {
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.stats__legend-value {
  margin-left: auto;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.stats__hint {
  display: block;
  margin-top: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

/* ---------- 复盘 ---------- */

.stats__period {
  display: flex;
  gap: 4rpx;
  background-color: $c-bg;
  border-radius: $radius-pill;
  padding: 4rpx;
}

.stats__period-item {
  padding: 6rpx 22rpx;
  border-radius: $radius-pill;
  font-size: $fs-xs;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-surface;
    color: $c-primary-dark;
    font-weight: 600;
  }
}

.stats__report {
  margin-top: $space-sm;
}

.stats__summary {
  display: block;
  font-size: $fs-sm;
  color: $c-text;
  line-height: 1.8;
}

.stats__highlight {
  display: flex;
  gap: 8rpx;
  margin-top: 6rpx;
}

.stats__highlight-dot {
  color: $c-primary;
}

.stats__highlight-text {
  flex: 1;
  font-size: $fs-sm;
  color: $c-text-secondary;
  line-height: 1.7;
}

.stats__report-meta {
  margin-top: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

/* ---------- 徽章 ---------- */

.stats__badges {
  display: flex;
  flex-wrap: wrap;
  gap: $space-md;
  margin-top: $space-md;
}

.stats__badge {
  width: calc(25% - #{$space-md});
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.stats__badge-icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: 50%;
  background-color: $c-primary-light;
  color: $c-primary-dark;
  font-size: $fs-md;
  display: flex;
  align-items: center;
  justify-content: center;

  &.is-locked {
    background-color: $c-bg;
    color: $c-text-muted;
  }
}

.stats__badge-name {
  margin-top: 8rpx;
  font-size: $fs-xs;
  color: $c-text;
}

.stats__badge-desc {
  margin-top: 2rpx;
  font-size: 18rpx;
  color: $c-text-muted;
  line-height: 1.4;
}

.stats__badge.is-locked .stats__badge-name {
  color: $c-text-muted;
}

.stats__split {
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .stats__overview > * {
    flex: 1 1 0;
  }

  .stats__split {
    display: grid;
    grid-template-columns: 1fr 1fr;
    align-items: start;
  }

  .stats__badge {
    width: calc(12.5% - #{$space-md});
  }
}
/* #endif */
</style>
