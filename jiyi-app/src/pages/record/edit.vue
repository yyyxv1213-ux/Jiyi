<template>
  <PageShell :title="isEdit ? '编辑记录' : '写记录'" back>
    <view class="edit">
      <view class="card">
        <text class="edit__label">今天发生了什么</text>
        <textarea
          v-model="form.content"
          class="edit__textarea"
          placeholder="随便写，不用讲究文笔"
          placeholder-class="field-placeholder"
          :maxlength="2000"
          auto-height
        />
        <text class="edit__counter">{{ form.content.length }}/2000</text>
      </view>

      <view class="card">
        <view class="row-between">
          <text class="edit__label">今天的心情</text>
          <text class="edit__mood">{{ moodText(form.mood) }}（{{ form.mood > 0 ? '+' : '' }}{{ form.mood }}）</text>
        </view>
        <slider
          class="edit__slider"
          :value="form.mood"
          :min="-5"
          :max="5"
          :step="1"
          activeColor="#5B8C7B"
          backgroundColor="#E9E7E2"
          block-size="22"
          @changing="onMoodChange"
          @change="onMoodChange"
        />
        <view class="edit__scale">
          <text class="edit__scale-text">低落</text>
          <text class="edit__scale-text">一般</text>
          <text class="edit__scale-text">很好</text>
        </view>
      </view>

      <view class="card">
        <view class="row-between">
          <text class="edit__label">成长值</text>
          <view class="edit__stepper">
            <view class="edit__step-btn" @click="changeGrowth(-1)"><text>-</text></view>
            <text class="edit__step-value">{{ form.growthValue }}</text>
            <view class="edit__step-btn" @click="changeGrowth(1)"><text>+</text></view>
          </view>
        </view>
        <text class="edit__hint">给自己今天打个分，0 到 10，会累加到总成长值里</text>
      </view>

      <view class="card">
        <view class="row-between">
          <text class="edit__label">哪天的事</text>
          <picker mode="date" :value="form.recordDate" :end="today" @change="onDateChange">
            <text class="edit__date">{{ form.recordDate }}</text>
          </picker>
        </view>
      </view>

      <view class="card">
        <text class="edit__label">贴几个标签</text>
        <view class="edit__tags">
          <view
            v-for="tag in tags"
            :key="tag.id"
            class="edit__tag"
            :class="{ 'is-active': selectedTagIds.indexOf(tag.id) >= 0 }"
            :style="selectedTagIds.indexOf(tag.id) >= 0 ? { borderColor: tag.color, color: tag.color } : {}"
            @click="toggleTag(tag.id)"
          >
            <text>{{ tag.name }}</text>
          </view>
          <view v-if="!tags.length" class="edit__tag-empty" @click="goTagPage">
            <text>还没有标签，去建一个</text>
          </view>
        </view>
      </view>

      <view class="btn-primary edit__submit" :class="{ 'is-disabled': saving }" @click="handleSave">
        <text>{{ saving ? '保存中…' : '保存' }}</text>
      </view>

      <view v-if="isEdit" class="edit__delete" @click="handleDelete">
        <text>删除这条记录</text>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import { createRecord, deleteRecord, getRecord, updateRecord } from '@/api/record'
import { listTags } from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { moodText, toDateOnly } from '@/utils/format'
import { confirm, toast } from '@/utils/ui'
import { navTo } from '@/utils/nav'
import type { TagItem } from '@/types/models'

const userStore = useUserStore()
const today = toDateOnly(new Date())

const recordId = ref('')
const isEdit = ref(false)
const saving = ref(false)
const tags = ref<TagItem[]>([])
const selectedTagIds = ref<string[]>([])

const form = reactive({
  content: '',
  mood: 0,
  growthValue: 5,
  recordDate: today
})

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  if (options && options.id) {
    recordId.value = options.id
    isEdit.value = true
    loadRecord(options.id)
  }
  loadTags()
})

async function loadTags() {
  try {
    tags.value = await listTags()
  } catch (e) {
    tags.value = []
  }
}

async function loadRecord(id: string) {
  try {
    const record = await getRecord(id)
    form.content = record.content
    form.mood = record.mood
    form.growthValue = record.growthValue
    form.recordDate = record.recordDate
    selectedTagIds.value = record.tags.map((t) => t.id)
  } catch (e) {
    toast('记录没读出来')
  }
}

function onMoodChange(e: any) {
  form.mood = e.detail.value
}

function changeGrowth(delta: number) {
  const next = form.growthValue + delta
  if (next < 0 || next > 10) {
    return
  }
  form.growthValue = next
}

function onDateChange(e: any) {
  form.recordDate = e.detail.value
}

function toggleTag(id: string) {
  const index = selectedTagIds.value.indexOf(id)
  if (index >= 0) {
    selectedTagIds.value.splice(index, 1)
  } else {
    selectedTagIds.value.push(id)
  }
}

async function handleSave() {
  if (saving.value) {
    return
  }
  if (!form.content.trim()) {
    toast('内容还是空的')
    return
  }
  saving.value = true
  try {
    const payload = {
      content: form.content.trim(),
      mood: form.mood,
      growthValue: form.growthValue,
      recordDate: form.recordDate,
      tagIds: selectedTagIds.value
    }
    if (isEdit.value) {
      await updateRecord(recordId.value, payload)
    } else {
      await createRecord(payload)
    }
    toast('记下了', 'success')
    await userStore.refreshProfile()
    setTimeout(() => {
      uni.navigateBack({ delta: 1 })
    }, 600)
  } catch (e) {
    // request 层已提示
  } finally {
    saving.value = false
  }
}

async function handleDelete() {
  const ok = await confirm('删了就找不回来了，确定吗？', '删除记录')
  if (!ok) {
    return
  }
  try {
    await deleteRecord(recordId.value)
    toast('已删除')
    await userStore.refreshProfile()
    setTimeout(() => {
      uni.navigateBack({ delta: 1 })
    }, 500)
  } catch (e) {
    // ignore
  }
}

function goTagPage() {
  navTo('/pages/tag/tag')
}
</script>

<style lang="scss" scoped>
.edit {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 760px;
}

.edit__label {
  font-size: $fs-sm;
  color: $c-text-secondary;
  font-weight: 600;
}

.edit__textarea {
  width: 100%;
  min-height: 220rpx;
  margin-top: $space-sm;
  font-size: $fs-md;
  color: $c-text;
  line-height: 1.7;
}

.edit__counter {
  display: block;
  text-align: right;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.edit__mood {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.edit__slider {
  margin: $space-md 0 $space-xs;
}

.edit__scale {
  display: flex;
  justify-content: space-between;
}

.edit__scale-text {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.edit__stepper {
  display: flex;
  align-items: center;
  gap: $space-sm;
}

.edit__step-btn {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background-color: $c-bg;
  display: flex;
  align-items: center;
  justify-content: center;
  color: $c-text-secondary;
  font-size: $fs-lg;

  &:active {
    background-color: $c-primary-light;
  }
}

.edit__step-value {
  min-width: 48rpx;
  text-align: center;
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-primary;
}

.edit__hint {
  display: block;
  margin-top: $space-sm;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.edit__date {
  font-size: $fs-md;
  color: $c-primary-dark;
}

.edit__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: $space-sm;
}

.edit__tag {
  padding: 10rpx 24rpx;
  border-radius: $radius-pill;
  border: 2rpx solid $c-border;
  font-size: $fs-sm;
  color: $c-text-secondary;

  &.is-active {
    background-color: $c-primary-light;
    font-weight: 600;
  }
}

.edit__tag-empty {
  font-size: $fs-sm;
  color: $c-text-muted;
}

.edit__submit {
  margin-top: $space-sm;
}

.edit__delete {
  text-align: center;
  padding: $space-sm;
  font-size: $fs-sm;
  color: $c-danger;
}
</style>
