<template>
  <view class="shell">
    <!-- #ifdef H5 -->
    <pc-layout :title="title">
      <slot />
    </pc-layout>
    <!-- #endif -->

    <!-- #ifndef H5 -->
    <view class="shell__mobile">
      <view :style="{ height: statusHeight + 'px', backgroundColor: '#F6F5F2' }"></view>
      <view class="shell__header">
        <view v-if="back" class="shell__back" @click="handleBack">
          <view class="shell__back-icon"></view>
          <text class="shell__back-text">返回</text>
        </view>
        <text class="shell__title">{{ title }}</text>
        <text class="shell__extra">{{ right }}</text>
      </view>
      <view class="shell__body">
        <slot />
      </view>
    </view>
    <!-- #endif -->
  </view>
</template>

<script setup lang="ts">
import PcLayout from '@/layouts/PcLayout.vue'
import { goBack } from '@/utils/nav'

withDefaults(
  defineProps<{
    title?: string
    back?: boolean
    right?: string
  }>(),
  {
    title: '',
    back: false,
    right: ''
  }
)

let statusHeight = 0
try {
  statusHeight = uni.getSystemInfoSync().statusBarHeight || 0
} catch (e) {
  statusHeight = 0
}

function handleBack() {
  goBack()
}
</script>

<style lang="scss" scoped>
.shell__mobile {
  min-height: 100vh;
  background-color: $c-bg;
}

.shell__header {
  height: 88rpx;
  display: flex;
  align-items: center;
  padding: 0 $space-md;
  position: relative;
}

.shell__back {
  position: absolute;
  left: $space-md;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding-right: 24rpx;
}

.shell__back-icon {
  width: 16rpx;
  height: 16rpx;
  border-left: 3rpx solid $c-primary-dark;
  border-bottom: 3rpx solid $c-primary-dark;
  transform: rotate(45deg);
  margin-top: -2rpx;
}

.shell__back-text {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.shell__title {
  flex: 1;
  text-align: center;
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.shell__extra {
  font-size: $fs-sm;
  color: $c-text-muted;
  position: absolute;
  right: $space-md;
}

.shell__body {
  padding: 0 $space-md $space-xl;
}
</style>
