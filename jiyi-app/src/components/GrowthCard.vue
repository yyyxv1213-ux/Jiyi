<template>
  <view class="growth-card" @click="emit('click')">
    <view class="growth-card__head">
      <view class="growth-card__date">
        <text class="growth-card__monthday">{{ friendlyDay(record.recordDate) }}</text>
        <text class="growth-card__week">{{ weekday(record.recordDate) }}</text>
      </view>
      <view class="growth-card__chips">
        <text class="growth-card__mood" :class="moodClass">{{ moodText(record.mood) }}</text>
        <text class="growth-card__value">+{{ record.growthValue }}</text>
      </view>
    </view>

    <text class="growth-card__content">{{ record.content }}</text>

    <view v-if="record.tags && record.tags.length" class="growth-card__tags">
      <view
        v-for="tag in record.tags"
        :key="tag.id"
        class="growth-card__tag"
        :style="{ color: tag.color, borderColor: tag.color }"
      >
        <text>{{ tag.name }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { RecordItem } from '@/types/models'
import { friendlyDay, moodText, weekday } from '@/utils/format'

const props = defineProps<{ record: RecordItem }>()
const emit = defineEmits<{ (e: 'click'): void }>()

const moodClass = computed(() => {
  if (props.record.mood >= 2) {
    return 'is-good'
  }
  if (props.record.mood <= -2) {
    return 'is-bad'
  }
  return 'is-plain'
})
</script>

<style lang="scss" scoped>
.growth-card {
  background-color: $c-surface;
  border-radius: $radius-lg;
  padding: $space-md $space-md $space-sm;
  box-shadow: $shadow-card;

  &__head {
    display: flex;
    align-items: flex-start;
    justify-content: space-between;
  }

  &__date {
    display: flex;
    align-items: baseline;
    gap: 10rpx;
  }

  &__monthday {
    font-size: $fs-sm;
    color: $c-text-secondary;
    font-weight: 600;
  }

  &__week {
    font-size: $fs-xs;
    color: $c-text-muted;
  }

  &__chips {
    display: flex;
    align-items: center;
    gap: 10rpx;
  }

  &__mood {
    font-size: $fs-xs;
    padding: 2rpx 12rpx;
    border-radius: $radius-pill;

    &.is-good {
      color: $c-primary-dark;
      background-color: $c-primary-light;
    }

    &.is-bad {
      color: $c-accent;
      background-color: $c-accent-light;
    }

    &.is-plain {
      color: $c-text-secondary;
      background-color: $c-bg;
    }
  }

  &__value {
    font-size: $fs-xs;
    color: $c-primary;
    font-weight: 600;
  }

  &__content {
    display: block;
    margin-top: $space-sm;
    font-size: $fs-md;
    color: $c-text;
    line-height: 1.7;
    word-break: break-all;
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10rpx;
    margin-top: $space-sm;
  }

  &__tag {
    font-size: $fs-xs;
    padding: 2rpx 12rpx;
    border: 1rpx solid;
    border-radius: $radius-pill;
    opacity: 0.85;
  }
}
</style>
