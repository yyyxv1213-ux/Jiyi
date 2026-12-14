<template>
  <PageShell :title="isEdit ? '编辑笔记' : '写笔记'" back>
    <view class="note-edit">
      <view class="note-edit__bar">
        <input
          v-model="form.title"
          class="note-edit__title"
          placeholder="标题"
          placeholder-class="field-placeholder"
          :maxlength="200"
        />
        <view class="note-edit__preview-btn" @click="preview = !preview">
          <text>{{ preview ? '编辑' : '预览' }}</text>
        </view>
      </view>

      <view class="note-edit__meta">
        <picker mode="selector" :range="bookNames" :value="bookIndex" @change="onBookChange">
          <text class="note-edit__book">{{ currentBookName }}</text>
        </picker>
        <view class="note-edit__pin" @click="togglePin">
          <text :class="{ 'is-on': form.pinned === 1 }">{{ form.pinned === 1 ? '已置顶' : '置顶' }}</text>
        </view>
      </view>

      <view class="note-edit__body">
        <textarea
          v-if="!preview"
          v-model="form.content"
          class="note-edit__textarea"
          placeholder="支持 markdown：# 标题、**加粗**、- 列表"
          placeholder-class="field-placeholder"
          :maxlength="20000"
          :auto-height="false"
        />
        <scroll-view v-else scroll-y class="note-edit__preview">
          <!-- #ifdef H5 -->
          <view class="note-edit__html" v-html="renderedHtml"></view>
          <!-- #endif -->
          <!-- #ifndef H5 -->
          <rich-text :nodes="renderedHtml"></rich-text>
          <!-- #endif -->
        </scroll-view>
      </view>

      <view v-if="!preview" class="note-edit__toolbar">
        <view class="note-edit__tool" @click="insert('## ')"><text>标题</text></view>
        <view class="note-edit__tool" @click="insert('**加粗**')"><text>加粗</text></view>
        <view class="note-edit__tool" @click="insert('- ')"><text>列表</text></view>
        <view class="note-edit__tool" @click="insert('> ')"><text>引用</text></view>
      </view>

      <view class="note-edit__tags">
        <view
          v-for="tag in tags"
          :key="tag.id"
          class="note-edit__tag"
          :class="{ 'is-active': tagIds.indexOf(tag.id) >= 0 }"
          :style="tagIds.indexOf(tag.id) >= 0 ? { borderColor: tag.color, color: tag.color } : {}"
          @click="toggleTag(tag.id)"
        >
          <text>{{ tag.name }}</text>
        </view>
      </view>

      <view class="note-edit__sync">
        <text class="note-edit__sync-label">发布时同时记一条成长记录</text>
        <switch :checked="syncRecord" color="#5B8C7B" @change="onSyncChange" />
      </view>

      <view class="note-edit__actions">
        <view class="btn-ghost note-edit__action" @click="handleSave(false)">
          <text>{{ saving ? '保存中…' : '保存草稿' }}</text>
        </view>
        <view class="btn-primary note-edit__action" @click="handleSave(true)">
          <text>发布</text>
        </view>
      </view>

      <view v-if="isEdit" class="note-edit__delete" @click="handleDelete">
        <text>删除这篇笔记</text>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import {
  createNote,
  deleteNote,
  getNote,
  listNotebooks,
  publishNote,
  updateNote
} from '@/api/note'
import { listTags } from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { renderMarkdown } from '@/utils/markdown'
import { confirm, toast } from '@/utils/ui'
import type { NoteBookItem, TagItem } from '@/types/models'

const userStore = useUserStore()

const noteId = ref('')
const isEdit = ref(false)
const saving = ref(false)
const preview = ref(false)
const syncRecord = ref(true)
const books = ref<NoteBookItem[]>([])
const tags = ref<TagItem[]>([])
const tagIds = ref<string[]>([])

const form = reactive({
  title: '',
  content: '',
  notebookId: '',
  pinned: 0
})

const renderedHtml = computed(() => renderMarkdown(form.content))

const bookNames = computed(() => ['未分类'].concat(books.value.map((b) => b.name)))

const bookIndex = computed(() => {
  if (!form.notebookId) {
    return 0
  }
  const index = books.value.findIndex((b) => b.id === form.notebookId)
  return index >= 0 ? index + 1 : 0
})

const currentBookName = computed(() => bookNames.value[bookIndex.value] || '未分类')

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadBooks()
  loadTags()
  if (options && options.id) {
    noteId.value = options.id
    isEdit.value = true
    loadNote(options.id)
  }
})

async function loadBooks() {
  try {
    books.value = await listNotebooks()
  } catch (e) {
    books.value = []
  }
}

async function loadTags() {
  try {
    tags.value = await listTags()
  } catch (e) {
    tags.value = []
  }
}

async function loadNote(id: string) {
  try {
    const note = await getNote(id)
    form.title = note.title
    form.content = note.content || ''
    form.notebookId = note.notebookId || ''
    form.pinned = note.pinned
    tagIds.value = note.tags.map((t) => t.id)
  } catch (e) {
    toast('笔记没读出来')
  }
}

function onBookChange(e: any) {
  const index = Number(e.detail.value)
  form.notebookId = index === 0 ? '' : books.value[index - 1].id
}

function togglePin() {
  form.pinned = form.pinned === 1 ? 0 : 1
}

function toggleTag(id: string) {
  const index = tagIds.value.indexOf(id)
  if (index >= 0) {
    tagIds.value.splice(index, 1)
  } else {
    tagIds.value.push(id)
  }
}

function onSyncChange(e: any) {
  syncRecord.value = e.detail.value
}

function insert(snippet: string) {
  // 没做光标定位，直接追加到末尾，够用且不容易出错
  form.content = `${form.content}${form.content ? '\n' : ''}${snippet}`
}

async function handleSave(shouldPublish: boolean) {
  if (saving.value) {
    return
  }
  if (!form.title.trim()) {
    toast('标题还没写')
    return
  }
  saving.value = true
  try {
    const payload = {
      title: form.title.trim(),
      content: form.content,
      notebookId: form.notebookId || undefined,
      pinned: form.pinned,
      tagIds: tagIds.value
    }

    let id = noteId.value
    if (isEdit.value) {
      await updateNote(id, payload)
    } else {
      id = await createNote(payload)
      noteId.value = id
      isEdit.value = true
    }

    if (shouldPublish) {
      await publishNote(id, {
        syncToRecord: syncRecord.value,
        growthValue: 3,
        mood: 3
      })
      await userStore.refreshProfile()
      toast('已发布', 'success')
    } else {
      toast('已保存', 'success')
    }
    // 保存完回列表，不然停在编辑页上用户会以为没存上
    setTimeout(() => {
      uni.navigateBack({ delta: 1 })
    }, 500)
  } catch (e) {
    // 提示交给 request
  } finally {
    saving.value = false
  }
}

async function handleDelete() {
  const ok = await confirm('这篇笔记会被删掉，确定吗？', '删除笔记')
  if (!ok) {
    return
  }
  try {
    await deleteNote(noteId.value)
    toast('已删除')
    setTimeout(() => {
      uni.navigateBack({ delta: 1 })
    }, 500)
  } catch (e) {
    // ignore
  }
}
</script>

<style lang="scss" scoped>
.note-edit {
  display: flex;
  flex-direction: column;
  gap: $space-sm;
  max-width: 900px;
}

.note-edit__bar {
  display: flex;
  align-items: center;
  gap: $space-sm;
}

.note-edit__title {
  flex: 1;
  height: 88rpx;
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: 0 $space-md;
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.note-edit__preview-btn {
  height: 88rpx;
  padding: 0 $space-md;
  border-radius: $radius-md;
  background-color: $c-surface;
  display: flex;
  align-items: center;
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.note-edit__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 4rpx;
}

.note-edit__book {
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.note-edit__pin text {
  font-size: $fs-sm;
  color: $c-text-muted;

  &.is-on {
    color: $c-accent;
  }
}

.note-edit__body {
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-md;
  min-height: 640rpx;
}

.note-edit__textarea {
  width: 100%;
  height: 640rpx;
  font-size: $fs-md;
  color: $c-text;
  line-height: 1.8;
}

.note-edit__preview {
  height: 640rpx;
}

.note-edit__html {
  font-size: $fs-md;
  color: $c-text;
  line-height: 1.8;
}

.note-edit__toolbar {
  display: flex;
  gap: $space-sm;
}

.note-edit__tool {
  padding: 8rpx 24rpx;
  border-radius: $radius-pill;
  background-color: $c-surface;
  border: 2rpx solid $c-border;
  font-size: $fs-xs;
  color: $c-text-secondary;
}

.note-edit__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.note-edit__tag {
  padding: 8rpx 24rpx;
  border-radius: $radius-pill;
  border: 2rpx solid $c-border;
  font-size: $fs-xs;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-primary-light;
    font-weight: 600;
  }
}

.note-edit__sync {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: $c-surface;
  border-radius: $radius-md;
  padding: $space-sm $space-md;
}

.note-edit__sync-label {
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.note-edit__actions {
  display: flex;
  gap: $space-sm;
}

.note-edit__action {
  flex: 1;
}

.note-edit__delete {
  text-align: center;
  padding: $space-sm;
  font-size: $fs-sm;
  color: $c-danger;
}
</style>
