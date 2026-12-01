<template>
  <view class="stat" :style="{ borderTopColor: color }">
    <text class="stat__value">{{ value }}</text>
    <text class="stat__label">{{ label }}</text>
    <text v-if="hint" class="stat__hint">{{ hint }}</text>
  </view>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    label: string
    value: string | number
    hint?: string
    color?: string
  }>(),
  {
    color: '#5B8C7B'
  }
)
</script>

<style lang="scss" scoped>
.stat {
  flex: 1;
  min-width: 0;
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-md $space-md $space-sm;
  border-top: 4rpx solid $c-primary;
  display: flex;
  flex-direction: column;

  &__value {
    font-size: 44rpx;
    font-weight: 700;
    color: $c-text;
    line-height: 1.2;
  }

  &__label {
    margin-top: 6rpx;
    font-size: $fs-sm;
    color: $c-text-secondary;
  }

  &__hint {
    margin-top: 2rpx;
    font-size: $fs-xs;
    color: $c-text-muted;
  }
}
</style>
