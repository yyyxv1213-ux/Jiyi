<template>
  <view class="empty">
    <view class="empty__mark"></view>
    <text class="empty__title">{{ title }}</text>
    <text v-if="desc" class="empty__desc">{{ desc }}</text>
    <view v-if="action" class="empty__action" @click="emit('action')">
      <text>{{ action }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  desc?: string
  action?: string
}>()

const emit = defineEmits<{ (e: 'action'): void }>()
</script>

<style lang="scss" scoped>
.empty {
  padding: 72rpx 32rpx;
  display: flex;
  flex-direction: column;
  align-items: center;

  &__mark {
    width: 72rpx;
    height: 72rpx;
    border-radius: 50%;
    border: 2rpx dashed $c-border;
    margin-bottom: $space-md;
  }

  &__title {
    font-size: $fs-md;
    color: $c-text-secondary;
  }

  &__desc {
    margin-top: $space-xs;
    font-size: $fs-sm;
    color: $c-text-muted;
    text-align: center;
  }

  &__action {
    margin-top: $space-md;
    padding: 12rpx 40rpx;
    border-radius: $radius-pill;
    border: 2rpx solid $c-primary;
    color: $c-primary;
    font-size: $fs-sm;
  }
}
</style>
