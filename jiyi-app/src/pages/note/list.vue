<template>
  <PageShell title="笔记">
    <view class="notes">
      <view class="notes__top">
        <input
          v-model="keyword"
          class="notes__search"
          placeholder="搜标题或正文"
          placeholder-class="field-placeholder"
          confirm-type="search"
          @confirm="reload"
        />
        <view class="notes__add" @click="goEdit('')">
          <text>写一篇</text>
        </view>
      </view>

      <scroll-view scroll-x class="notes__books">
        <view class="notes__book-row">
          <view
            class="notes__book"
            :class="{ 'is-active': !notebookId }"
            @click="pickBook('')"
          >
            <text>全部</text>
          </view>
          <view
            v-for="book in books"
            :key="book.id"
            class="notes__book"
            :class="{ 'is-active': notebookId === book.id }"
            @click="pickBook(book.id)"
          >
            <text>{{ book.name }} {{ book.noteCount }}</text>
          </view>
        </view>
      </scroll-view>

      <EmptyState
        v-if="!loading && !notes.length"
        title="还没有笔记"
        desc="把想法落到纸上，之后回看会很有用"
        action="写第一篇"
        @action="goEdit('')"
      />

      <view v-for="note in notes" :key="note.id" class="notes__item" @click="goEdit(note.id)">
        <view class="notes__item-head">
          <text class="notes__title">{{ note.title }}</text>
          <text v-if="note.pinned === 1" class="notes__pin">置顶</text>
        </view>
        <text class="notes__snippet">{{ plainSnippet(note.content) }}</text>
        <view class="notes__item-foot">
          <view class="notes__tags">
            <text
              v-for="tag in note.tags"
              :key="tag.id"
              class="notes__tag"
              :style="{ color: tag.color }"
            >
              #{{ tag.name }}
            </text>
            <text v-if="note.notebookName" class="notes__book-name">{{ note.notebookName }}</text>
          </view>
          <text class="notes__time">{{ note.status === 'draft' ? '草稿' : '已发布' }} · {{ monthDay(note.updateTime) }}</text>
        </view>
      </view>

      <view v-if="hasMore" class="notes__more" @click="loadMore">
        <text>加载更多</text>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import EmptyState from '@/components/EmptyState.vue'
import { listNotebooks, pageNotes } from '@/api/note'
import { useUserStore } from '@/stores/user'
import { plainSnippet } from '@/utils/markdown'
import { monthDay } from '@/utils/format'
import type { NoteBookItem, NoteItem } from '@/types/models'

const PAGE_SIZE = 20

const userStore = useUserStore()
const keyword = ref('')
const notebookId = ref('')
const books = ref<NoteBookItem[]>([])
const notes = ref<NoteItem[]>([])
const loading = ref(false)
const hasMore = ref(false)
let current = 1

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadBooks()
  reload()
})

async function loadBooks() {
  try {
    books.value = await listNotebooks()
  } catch (e) {
    books.value = []
  }
}

function pickBook(id: string) {
  notebookId.value = id
  reload()
}

function reload() {
  current = 1
  notes.value = []
  fetchPage()
}

async function fetchPage() {
  loading.value = true
  try {
    const result = await pageNotes({
      current,
      size: PAGE_SIZE,
      notebookId: notebookId.value || undefined,
      keyword: keyword.value.trim() || undefined
    })
    notes.value = current === 1 ? result.records : notes.value.concat(result.records)
    hasMore.value = notes.value.length < result.total
  } catch (e) {
    // 提示已由 request 处理
  } finally {
    loading.value = false
  }
}

function loadMore() {
  current += 1
  fetchPage()
}

function goEdit(id: string) {
  const url = id ? `/pages/note/edit?id=${id}` : '/pages/note/edit'
  uni.navigateTo({ url })
}
</script>

<style lang="scss" scoped>
.notes {
  display: flex;
  flex-direction: column;
  gap: $space-sm;
}

.notes__top {
  display: flex;
  gap: $space-sm;
}

.notes__search {
  flex: 1;
  height: 76rpx;
  background-color: $c-surface;
  border-radius: $radius-pill;
  padding: 0 $space-md;
  font-size: $fs-sm;
  color: $c-text;
}

.notes__add {
  height: 76rpx;
  padding: 0 $space-lg;
  border-radius: $radius-pill;
  background-color: $c-primary;
  color: #fff;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
}

.notes__books {
  white-space: nowrap;
  width: 100%;
}

.notes__book-row {
  display: flex;
  gap: 12rpx;
  padding: 4rpx 0;
}

.notes__book {
  padding: 8rpx 24rpx;
  border-radius: $radius-pill;
  background-color: $c-surface;
  border: 2rpx solid $c-border;
  font-size: $fs-sm;
  color: $c-text-secondary;
  white-space: nowrap;

  &.is-active {
    border-color: $c-primary;
    color: $c-primary-dark;
    background-color: $c-primary-light;
  }
}

.notes__item {
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-md;
  box-shadow: $shadow-card;
}

.notes__item-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.notes__title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
  flex: 1;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.notes__pin {
  font-size: $fs-xs;
  color: $c-accent;
  border: 1rpx solid $c-accent;
  border-radius: $radius-sm;
  padding: 0 8rpx;
}

.notes__snippet {
  display: block;
  margin-top: 8rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notes__item-foot {
  margin-top: $space-sm;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.notes__tags {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.notes__tag {
  font-size: $fs-xs;
}

.notes__book-name {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.notes__time {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.notes__more {
  text-align: center;
  padding: $space-md;
  font-size: $fs-sm;
  color: $c-text-muted;
}
</style>
