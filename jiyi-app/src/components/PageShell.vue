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
        <text v-if="back" class="shell__back" @click="handleBack">返回</text>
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
  font-size: $fs-sm;
  color: $c-primary-dark;
  position: absolute;
  left: $space-md;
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
