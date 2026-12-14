<template>
  <view class="pc">
    <view v-if="menuOpen" class="pc__mask" @click="menuOpen = false"></view>

    <view class="pc__sider" :class="{ 'is-open': menuOpen }">
      <view class="pc__brand">
        <text class="pc__logo">迹忆</text>
        <text class="pc__slogan">把进步攒起来</text>
      </view>

      <view class="pc__nav">
        <view
          v-for="item in navs"
          :key="item.path"
          class="pc__nav-item"
          :class="{ 'is-active': activePath === item.path }"
          @click="handleNav(item.path)"
        >
          <view class="pc__indicator"></view>
          <text class="pc__nav-text">{{ item.label }}</text>
          <text v-if="item.path === '/pages/todo/todo' && pendingCount > 0" class="pc__badge">
            {{ pendingCount }}
          </text>
        </view>
      </view>

      <view class="pc__user" @click="handleNav('/pages/profile/profile')">
        <view class="pc__avatar">{{ avatarText }}</view>
        <view class="pc__user-meta">
          <text class="pc__nickname">{{ nickname || '未登录' }}</text>
          <text class="pc__growth">成长值 {{ totalGrowth }}</text>
        </view>
      </view>
    </view>

    <view class="pc__main">
      <!-- 窄屏的时候侧栏收进抽屉，这里留一个按钮把它拉出来 -->
      <view class="pc__mobile-bar">
        <view v-if="canGoBack" class="pc__menu pc__menu--back" @click="handleBack">
          <view class="pc__back-icon"></view>
        </view>
        <view v-else class="pc__menu" @click="menuOpen = true">
          <view class="pc__menu-line"></view>
          <view class="pc__menu-line"></view>
          <view class="pc__menu-line"></view>
        </view>

        <text class="pc__mobile-title">{{ title }}</text>

        <view v-if="canGoBack" class="pc__menu" @click="menuOpen = true">
          <view class="pc__menu-line"></view>
          <view class="pc__menu-line"></view>
          <view class="pc__menu-line"></view>
        </view>
        <view v-else class="pc__menu-placeholder"></view>
      </view>

      <view class="pc__content">
        <view v-if="canGoBack" class="pc__back-row" @click="handleBack">
          <view class="pc__back-icon"></view>
          <text class="pc__back-text">返回</text>
        </view>

        <slot />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { goBack } from '@/utils/nav'
import { dueTodos } from '@/api/plan'

withDefaults(defineProps<{ title?: string }>(), { title: '' })

const userStore = useUserStore()
const activePath = ref('/pages/index/index')
const pendingCount = ref(0)
const menuOpen = ref(false)
const canGoBack = ref(false)

const navs = [
  { label: '首页', path: '/pages/index/index' },
  { label: '待办', path: '/pages/todo/todo' },
  { label: '笔记', path: '/pages/note/list' },
  { label: '目标', path: '/pages/goal/list' },
  { label: '统计', path: '/pages/stats/stats' },
  { label: '标签', path: '/pages/tag/tag' },
  { label: '时光机', path: '/pages/timemachine/timemachine' },
  { label: '我的', path: '/pages/profile/profile' }
]

const nickname = computed(() => userStore.nickname)
const totalGrowth = computed(() => userStore.totalGrowth)
const avatarText = computed(() => {
  const name = nickname.value
  return name ? name.substring(0, 1) : '迹'
})

onShow(() => {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  if (current) {
    activePath.value = `/${current.route}`
  }
  // 从列表点进详情才有历史，从侧栏直接切过来的页面不加返回键
  canGoBack.value = pages.length > 1
  // 侧边栏上给待办挂个数字，扫一眼就知道今天有几件事
  if (userStore.isLogin) {
    dueTodos()
      .then((list) => {
        pendingCount.value = list.length
      })
      .catch(() => {
        pendingCount.value = 0
      })
  }
})

function handleNav(path: string) {
  menuOpen.value = false
  if (path === activePath.value) {
    return
  }
  // 侧栏切换算同级跳转，用 reLaunch 把页面栈清掉，
  // 不然进统计、标签这些页面也会冒出一个返回键，看着很奇怪
  uni.reLaunch({ url: path })
}

function handleBack() {
  menuOpen.value = false
  goBack()
}
</script>

<style lang="scss" scoped>
.pc {
  display: flex;
  min-height: 100vh;
  background-color: $c-bg;

  &__sider {
    width: 248px;
    flex-shrink: 0;
    background-color: #fbfbf9;
    border-right: 1px solid $c-border;
    display: flex;
    flex-direction: column;
    padding: 32px 20px;
    position: sticky;
    top: 0;
    height: 100vh;
    z-index: 60;
  }

  &__brand {
    padding: 0 12px 28px;
    display: flex;
    flex-direction: column;
  }

  &__logo {
    font-size: 32px;
    font-weight: 700;
    letter-spacing: 6px;
    color: $c-primary;
  }

  &__slogan {
    margin-top: 6px;
    font-size: 13px;
    color: $c-text-muted;
    letter-spacing: 1px;
  }

  &__nav {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
  }

  &__nav-item {
    position: relative;
    display: flex;
    align-items: center;
    padding: 11px 14px;
    border-radius: 10px;
    cursor: pointer;
    transition: background-color 0.15s ease;

    &:hover {
      background-color: rgba(91, 140, 123, 0.06);
    }

    &.is-active {
      background-color: $c-primary-light;

      .pc__nav-text {
        color: $c-primary-dark;
        font-weight: 600;
      }

      .pc__indicator {
        background-color: $c-primary;
      }
    }
  }

  &__indicator {
    width: 4px;
    height: 14px;
    border-radius: 2px;
    background-color: transparent;
    margin-right: 12px;
  }

  &__nav-text {
    font-size: 15px;
    color: $c-text-secondary;
  }

  &__badge {
    margin-left: auto;
    min-width: 18px;
    height: 18px;
    padding: 0 5px;
    border-radius: 9px;
    background-color: $c-accent;
    color: #fff;
    font-size: 11px;
    line-height: 18px;
    text-align: center;
  }

  &__user {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px;
    border-radius: 10px;
    cursor: pointer;

    &:hover {
      background-color: rgba(91, 140, 123, 0.06);
    }
  }

  &__avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background-color: $c-primary-light;
    color: $c-primary-dark;
    font-size: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__user-meta {
    display: flex;
    flex-direction: column;
  }

  &__nickname {
    font-size: 15px;
    color: $c-text;
  }

  &__growth {
    font-size: 12px;
    color: $c-text-muted;
    margin-top: 2px;
  }

  &__main {
    flex: 1;
    /* 不加 min-width: 0，内部长内容会把整个 flex 撑宽，右侧就出横向滚动条了 */
    min-width: 0;
    height: 100vh;
    overflow-y: auto;
  }

  &__content {
    max-width: 1180px;
    margin: 0 auto;
    padding: 40px 48px 72px;
  }

  &__mobile-bar {
    display: none;
  }

  &__back-row {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 18px;
    padding: 6px 2px;
    font-size: 15px;
    color: $c-text-secondary;
    cursor: pointer;

    &:hover {
      color: $c-primary-dark;
    }
  }

  &__back-icon {
    width: 10px;
    height: 10px;
    border-left: 2px solid currentColor;
    border-bottom: 2px solid currentColor;
    transform: rotate(45deg);
  }
}

/* 1280 这种笔记本常见宽度下，侧栏和内容一起挤，收一点留白 */
@media (max-width: 1400px) {
  .pc__sider {
    width: 228px;
    padding: 28px 16px;
  }

  .pc__content {
    padding: 32px 32px 56px;
  }
}

/*
 * 平板和手机浏览器：侧栏默认收进抽屉，顶部给一个菜单按钮。
 * 之前窄屏下侧栏一直占着 240px，内容区被挤得没法看，手机上也没法收起。
 */
@media (max-width: 899px) {
  .pc__mobile-bar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    position: sticky;
    top: 0;
    z-index: 45;
    height: 56px;
    padding: 0 12px;
    background-color: rgba(246, 245, 242, 0.94);
    backdrop-filter: blur(8px);
    border-bottom: 1px solid $c-border;
  }

  .pc__menu {
    width: 44px;
    height: 44px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 5px;
    border-radius: 10px;

    &:active {
      background-color: $c-primary-light;
    }
  }

  .pc__menu-line {
    width: 20px;
    height: 2px;
    border-radius: 1px;
    background-color: $c-text-secondary;
  }

  .pc__menu-placeholder {
    width: 44px;
    height: 44px;
  }

  .pc__mobile-title {
    font-size: 17px;
    font-weight: 600;
    color: $c-text;
  }

  /* 移动端返回键在顶栏里，内容区这条就不要了 */
  .pc__back-row {
    display: none;
  }

  .pc__menu--back .pc__back-icon {
    width: 12px;
    height: 12px;
  }

  .pc__sider {
    position: fixed;
    left: 0;
    top: 0;
    width: 268px;
    max-width: 82vw;
    padding-top: 24px;
    transform: translateX(-105%);
    transition: transform 0.22s ease;

    &.is-open {
      transform: translateX(0);
      box-shadow: 0 0 40px rgba(30, 34, 31, 0.18);
    }
  }

  .pc__mask {
    position: fixed;
    left: 0;
    right: 0;
    top: 0;
    bottom: 0;
    background-color: rgba(30, 34, 31, 0.38);
    z-index: 55;
  }

  .pc__main {
    height: auto;
    min-height: 100vh;
    overflow-y: visible;
  }

  .pc__content {
    max-width: none;
    padding: 16px 16px calc(40px + env(safe-area-inset-bottom));
  }
}
</style>
