<template>
  <view class="welcome">
    <text class="welcome__title">迹忆</text>
    <text class="welcome__sub">把每天的小进步攒起来</text>
    <view class="welcome__hint">
      <text>工程骨架已经搭好，页面正在写。</text>
    </view>
  </view>
</template>

<script setup lang="ts">
// 这个页面后面会被真正的首页替换，先放着验证构建
</script>

<style lang="scss" scoped>
.welcome {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: $space-xl;

  &__title {
    font-size: 96rpx;
    font-weight: 700;
    letter-spacing: 12rpx;
    color: $c-primary;
  }

  &__sub {
    margin-top: $space-md;
    font-size: $fs-md;
    color: $c-text-secondary;
  }

  &__hint {
    margin-top: $space-xl;
    padding: $space-md $space-lg;
    background-color: $c-surface;
    border-radius: $radius-md;
    font-size: $fs-sm;
    color: $c-text-muted;
  }
}
</style>
