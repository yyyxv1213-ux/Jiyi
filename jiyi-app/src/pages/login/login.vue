<template>
  <view class="auth">
    <view class="auth__panel">
      <view class="auth__brand">
        <text class="auth__logo">迹忆</text>
        <text class="auth__sub">记录、待办、目标，最后都落成成长值</text>
      </view>

      <view class="auth__card">
        <text class="auth__title">登录</text>

        <view class="auth__field">
          <text class="auth__label">用户名</text>
          <input
            v-model="username"
            class="field auth__input"
            placeholder="输入用户名"
            placeholder-class="field-placeholder"
            :maxlength="32"
            @confirm="handleLogin"
          />
        </view>

        <view class="auth__field">
          <text class="auth__label">密码</text>
          <input
            v-model="password"
            class="field auth__input"
            password
            placeholder="输入密码"
            placeholder-class="field-placeholder"
            :maxlength="32"
            @confirm="handleLogin"
          />
        </view>

        <view class="btn-primary auth__submit" :class="{ 'is-disabled': submitting }" @click="handleLogin">
          <text>{{ submitting ? '登录中…' : '登录' }}</text>
        </view>

        <view class="auth__switch" @click="goRegister">
          <text>还没有账号？去注册</text>
        </view>

        <text class="auth__tip">演示账号 demo / demo123</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { navTo } from '@/utils/nav'
import { toast } from '@/utils/ui'

const userStore = useUserStore()
const username = ref('')
const password = ref('')
const submitting = ref(false)

async function handleLogin() {
  if (submitting.value) {
    return
  }
  if (!username.value.trim()) {
    toast('用户名先填一下')
    return
  }
  if (!password.value) {
    toast('密码还没填')
    return
  }

  submitting.value = true
  try {
    await userStore.login(username.value.trim(), password.value)
    navTo('/pages/index/index')
  } catch (e) {
    // 错误提示 request 层已经弹过了，这里不用重复
  } finally {
    submitting.value = false
  }
}

function goRegister() {
  uni.navigateTo({ url: '/pages/register/register' })
}
</script>

<style lang="scss" scoped>
.auth {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: $c-bg;
  padding: $space-lg;

  &__panel {
    width: 100%;
    max-width: 420px;
  }

  &__brand {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: $space-xl;
  }

  &__logo {
    font-size: 76rpx;
    font-weight: 700;
    letter-spacing: 12rpx;
    color: $c-primary;
  }

  &__sub {
    margin-top: $space-sm;
    font-size: $fs-sm;
    color: $c-text-muted;
  }

  &__card {
    background-color: $c-surface;
    border-radius: $radius-lg;
    padding: $space-xl $space-lg;
    box-shadow: $shadow-pop;
  }

  &__title {
    display: block;
    font-size: $fs-lg;
    font-weight: 600;
    margin-bottom: $space-lg;
  }

  &__field {
    margin-bottom: $space-md;
  }

  &__label {
    display: block;
    font-size: $fs-sm;
    color: $c-text-secondary;
    margin-bottom: 10rpx;
  }

  /*
   * H5 下 uni-input 内部的 input 高度取的是外层容器的 100%，
   * 只给 .field 的 padding 不给高度，内部 input 会塌成 0，点都点不进去。
   * 这里显式给高度，顺便把上下 padding 去掉，不然总高会超出。
   */
  &__input {
    height: 88rpx;
    line-height: 88rpx;
    padding: 0 $space-md;
  }

  &__submit {
    margin-top: $space-md;
  }

  &__switch {
    margin-top: $space-md;
    text-align: center;
    font-size: $fs-sm;
    color: $c-primary-dark;
  }

  &__tip {
    display: block;
    margin-top: $space-md;
    text-align: center;
    font-size: $fs-xs;
    color: $c-text-muted;
  }
}
</style>
