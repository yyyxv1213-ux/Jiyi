<template>
  <view class="auth">
    <view class="auth__panel">
      <view class="auth__brand">
        <text class="auth__logo">迹忆</text>
        <text class="auth__sub">先给自己起个名字吧</text>
      </view>

      <view class="auth__card">
        <text class="auth__title">注册</text>

        <view class="auth__field">
          <text class="auth__label">用户名</text>
          <input
            v-model="username"
            class="field auth__input"
            placeholder="3 到 32 位，登录用"
            placeholder-class="field-placeholder"
            :maxlength="32"
          />
        </view>

        <view class="auth__field">
          <text class="auth__label">昵称</text>
          <input
            v-model="nickname"
            class="field auth__input"
            placeholder="别人怎么称呼你"
            placeholder-class="field-placeholder"
            :maxlength="32"
          />
        </view>

        <view class="auth__field">
          <text class="auth__label">密码</text>
          <input
            v-model="password"
            class="field auth__input"
            password
            placeholder="至少 6 位"
            placeholder-class="field-placeholder"
            :maxlength="32"
          />
        </view>

        <view class="auth__field">
          <text class="auth__label">确认密码</text>
          <input
            v-model="confirmPassword"
            class="field auth__input"
            password
            placeholder="再输一次"
            placeholder-class="field-placeholder"
            :maxlength="32"
          />
        </view>

        <view class="btn-primary auth__submit" :class="{ 'is-disabled': submitting }" @click="handleRegister">
          <text>{{ submitting ? '注册中…' : '注册' }}</text>
        </view>

        <view class="auth__switch" @click="goBackLogin">
          <text>已有账号，回登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { register } from '@/api/auth'
import { goBack } from '@/utils/nav'
import { toast } from '@/utils/ui'

const username = ref('')
const nickname = ref('')
const password = ref('')
const confirmPassword = ref('')
const submitting = ref(false)

async function handleRegister() {
  if (submitting.value) {
    return
  }
  if (username.value.trim().length < 3) {
    toast('用户名至少 3 位')
    return
  }
  if (!nickname.value.trim()) {
    toast('昵称还没填')
    return
  }
  if (password.value.length < 6) {
    toast('密码至少 6 位')
    return
  }
  if (password.value !== confirmPassword.value) {
    toast('两次密码不一样')
    return
  }

  submitting.value = true
  try {
    await register({
      username: username.value.trim(),
      nickname: nickname.value.trim(),
      password: password.value
    })
    toast('注册好了，去登录吧', 'success')
    setTimeout(() => {
      goBackLogin()
    }, 900)
  } catch (e) {
    // 提示由 request 统一给
  } finally {
    submitting.value = false
  }
}

function goBackLogin() {
  uni.navigateBack({ delta: 1 })
  // 直接从别的地方进来的话，回去可能没页面，兜一下
  setTimeout(() => {
    const pages = getCurrentPages()
    if (pages.length <= 1) {
      uni.reLaunch({ url: '/pages/login/login' })
    }
  }, 120)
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
    margin-bottom: $space-lg;
  }

  &__logo {
    font-size: 64rpx;
    font-weight: 700;
    letter-spacing: 12rpx;
    color: $c-primary;
  }

  &__sub {
    margin-top: 12rpx;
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

  /* 和登录页一样，给 uni-input 一个确定高度，内部 input 才有可点面积 */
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
}
</style>
