<template>
  <PageShell :title="tag ? tag.name : '标签'" back>
    <view v-if="data" class="agg">
      <view class="agg__head">
        <view class="agg__chip" :style="{ backgroundColor: tag.color }"></view>
        <view class="agg__head-body">
          <text class="agg__name">{{ tag.name }}</text>
          <text class="agg__count">
            记录 {{ data.records.length }} · 笔记 {{ data.notes.length }} · 待办 {{ data.todos.length }}
          </text>
        </view>
      </view>

      <EmptyState
        v-if="isEmpty"
        title="这个标签下还没有内容"
        desc="写记录或笔记的时候勾上它，就会出现在这里"
      />

      <view v-if="data.records.length" class="agg__section">
        <text class="agg__section-title">成长记录</text>
        <view v-for="record in data.records" :key="record.id" class="agg__record">
          <GrowthCard :record="record" @click="openRecord(record.id)" />
        </view>
      </view>

      <view v-if="data.notes.length" class="agg__section">
        <text class="agg__section-title">笔记</text>
        <view v-for="note in data.notes" :key="note.id" class="card agg__note" @click="openNote(note.id)">
          <view class="row-between">
            <text class="agg__note-title">{{ note.title }}</text>
            <text class="agg__note-status">{{ note.status === 'draft' ? '草稿' : '已发布' }}</text>
          </view>
          <text class="agg__note-snippet">{{ plainSnippet(note.content) }}</text>
          <text class="agg__note-time">{{ monthDay(note.updateTime) }}</text>
        </view>
      </view>

      <view v-if="data.todos.length" class="agg__section">
        <text class="agg__section-title">待办</text>
        <view class="card">
          <view v-for="todo in data.todos" :key="todo.id" class="agg__todo">
            <view class="agg__todo-check" :class="{ 'is-done': todo.done === 1 }"></view>
            <text class="agg__todo-title" :class="{ 'is-done': todo.done === 1 }">{{ todo.title }}</text>
            <text class="agg__todo-deadline" :class="{ 'is-overdue': todo.overdue }">
              {{ deadlineText(todo.deadline, todo.done) }}
            </text>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="agg__loading">
      <text>正在整理…</text>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import EmptyState from '@/components/EmptyState.vue'
import GrowthCard from '@/components/GrowthCard.vue'
import { tagAggregate } from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { deadlineText, monthDay } from '@/utils/format'
import { plainSnippet } from '@/utils/markdown'
import type { TagAggregate } from '@/types/models'

const userStore = useUserStore()

const data = ref<TagAggregate | null>(null)
const tag = computed(() => (data.value ? data.value.tag : { id: '', name: '', color: '#5B8C7B' }))

const isEmpty = computed(() => {
  if (!data.value) {
    return false
  }
  const d = data.value
  return !d.records.length && !d.notes.length && !d.todos.length
})

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  if (options && options.id) {
    load(options.id)
  }
})

async function load(id: string) {
  try {
    data.value = await tagAggregate(id)
  } catch (e) {
    data.value = null
  }
}

function openRecord(id: string) {
  uni.navigateTo({ url: `/pages/record/detail?id=${id}` })
}

function openNote(id: string) {
  uni.navigateTo({ url: `/pages/note/edit?id=${id}` })
}
</script>

<style lang="scss" scoped>
.agg {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 860px;
}

.agg__head {
  display: flex;
  align-items: center;
  gap: $space-md;
}

.agg__chip {
  width: 64rpx;
  height: 64rpx;
  border-radius: $radius-md;
  opacity: 0.85;
}

.agg__name {
  display: block;
  font-size: $fs-xl;
  font-weight: 600;
  color: $c-text;
}

.agg__count {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.agg__section {
  display: flex;
  flex-direction: column;
  gap: $space-sm;
}

.agg__section-title {
  font-size: $fs-sm;
  font-weight: 600;
  color: $c-text-secondary;
  margin-top: $space-sm;
}

.agg__note {
  padding: $space-md;
}

.agg__note-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.agg__note-status {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.agg__note-snippet {
  display: block;
  margin-top: 6rpx;
  font-size: $fs-sm;
  color: $c-text-secondary;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.agg__note-time {
  display: block;
  margin-top: $space-xs;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.agg__todo {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 14rpx 0;
  border-bottom: 1rpx solid $c-border;

  &:last-child {
    border-bottom: none;
  }
}

.agg__todo-check {
  width: 30rpx;
  height: 30rpx;
  border-radius: 50%;
  border: 2rpx solid $c-border;
  flex-shrink: 0;

  &.is-done {
    background-color: $c-primary;
    border-color: $c-primary;
  }
}

.agg__todo-title {
  flex: 1;
  font-size: $fs-sm;
  color: $c-text;

  &.is-done {
    color: $c-text-muted;
    text-decoration: line-through;
  }
}

.agg__todo-deadline {
  font-size: $fs-xs;
  color: $c-text-muted;

  &.is-overdue {
    color: $c-accent;
  }
}

.agg__loading {
  padding: $space-xl;
  text-align: center;
  font-size: $fs-sm;
  color: $c-text-muted;
}
</style>
