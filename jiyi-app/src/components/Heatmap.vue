<template>
  <view class="heatmap">
    <view class="heatmap__grid">
      <view v-for="(week, wi) in weeks" :key="wi" class="heatmap__week">
        <view
          v-for="(cell, ci) in week"
          :key="ci"
          class="heatmap__cell"
          :style="{ backgroundColor: cell ? colorOf(cell.value) : 'transparent' }"
        ></view>
      </view>
    </view>
    <view class="heatmap__legend">
      <text class="heatmap__legend-text">少</text>
      <view class="heatmap__cell" :style="{ backgroundColor: colorOf(0) }"></view>
      <view class="heatmap__cell" :style="{ backgroundColor: colorOf(2) }"></view>
      <view class="heatmap__cell" :style="{ backgroundColor: colorOf(5) }"></view>
      <view class="heatmap__cell" :style="{ backgroundColor: colorOf(9) }"></view>
      <text class="heatmap__legend-text">多</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { HeatCell } from '@/types/models'

const props = withDefaults(
  defineProps<{
    cells: HeatCell[]
    weeks?: number
  }>(),
  {
    weeks: 20
  }
)

/**
 * 按周切列，前面空出来的格子代表那周还没开始。
 * 没数据的天也要占位，不然整个日历会往左错位。
 */
const weeks = computed(() => {
  const list = props.cells.slice(-props.weeks * 7)
  if (!list.length) {
    return [] as (HeatCell | null)[][]
  }
  const firstDate = new Date(list[0].date.replace(/-/g, '/'))
  const padding = isNaN(firstDate.getTime()) ? 0 : firstDate.getDay()

  const padded: (HeatCell | null)[] = []
  for (let i = 0; i < padding; i++) {
    padded.push(null)
  }
  list.forEach((cell) => padded.push(cell))

  const result: (HeatCell | null)[][] = []
  for (let i = 0; i < padded.length; i += 7) {
    result.push(padded.slice(i, i + 7))
  }
  return result
})

function colorOf(value: number): string {
  if (value <= 0) {
    return '#EDEBE6'
  }
  if (value <= 3) {
    return '#D8E5DD'
  }
  if (value <= 6) {
    return '#A9C8B8'
  }
  if (value <= 9) {
    return '#7BA894'
  }
  return '#5B8C7B'
}
</script>

<style lang="scss" scoped>
.heatmap {
  &__grid {
    display: flex;
    flex-direction: row;
    gap: 6rpx;
    overflow-x: auto;
  }

  &__week {
    display: flex;
    flex-direction: column;
    gap: 6rpx;
  }

  &__cell {
    width: 20rpx;
    height: 20rpx;
    border-radius: 4rpx;
  }

  &__legend {
    margin-top: $space-sm;
    display: flex;
    align-items: center;
    gap: 6rpx;
    justify-content: flex-end;
  }

  &__legend-text {
    font-size: $fs-xs;
    color: $c-text-muted;
    margin: 0 4rpx;
  }
}
</style>
