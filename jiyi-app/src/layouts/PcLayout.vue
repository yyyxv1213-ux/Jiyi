<template>
  <view class="pc">
    <view class="pc__sider">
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
      <view class="pc__content">
        <slot />
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { navTo } from '@/utils/nav'
import { dueTodos } from '@/api/plan'

const userStore = useUserStore()
const activePath = ref('/pages/index/index')
const pendingCount = ref(0)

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
  if (path === activePath.value) {
    return
  }
  navTo(path)
}
</script>

<style lang="scss" scoped>
.pc {
  display: flex;
  min-height: 100vh;
  background-color: $c-bg;

  &__sider {
    width: 240px;
    flex-shrink: 0;
    background-color: #fbfbf9;
    border-right: 1px solid $c-border;
    display: flex;
    flex-direction: column;
    padding: 32px 20px;
    position: sticky;
    top: 0;
    height: 100vh;
  }

  &__brand {
    padding: 0 12px 28px;
    display: flex;
    flex-direction: column;
  }

  &__logo {
    font-size: 30px;
    font-weight: 700;
    letter-spacing: 6px;
    color: $c-primary;
  }

  &__slogan {
    margin-top: 6px;
    font-size: 12px;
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
    font-size: 14px;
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
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background-color: $c-primary-light;
    color: $c-primary-dark;
    font-size: 15px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__user-meta {
    display: flex;
    flex-direction: column;
  }

  &__nickname {
    font-size: 14px;
    color: $c-text;
  }

  &__growth {
    font-size: 11px;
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
    max-width: 1080px;
    margin: 0 auto;
    padding: 36px 40px 64px;
  }
}

/* 1280 这种笔记本常见宽度下，侧栏和内容一起挤，收一点留白 */
@media (max-width: 1400px) {
  .pc__sider {
    width: 216px;
    padding: 28px 16px;
  }

  .pc__content {
    padding: 28px 28px 56px;
  }
}
</style>
