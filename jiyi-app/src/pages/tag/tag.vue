<template>
  <PageShell title="标签" back>
    <view class="tags">
      <view class="tags__head">
        <view>
          <text class="tags__heading">标签</text>
          <text class="tags__sub">给记录、笔记、待办贴同一套标签，回头好找</text>
        </view>
        <view class="tags__add" @click="openCreate">
          <text>＋ 新建</text>
        </view>
      </view>

      <EmptyState
        v-if="!loading && !tags.length"
        title="还没有标签"
        desc="先建几个常用的，比如「工作」「读书」「复盘」"
        action="建第一个标签"
        @action="openCreate"
      />

      <view v-if="tags.length" class="card">
        <text class="tags__card-title">标签云</text>
        <text class="tags__card-hint">字越大说明用得越多，点一下看聚合内容</text>
        <view class="tags__cloud">
          <text
            v-for="tag in tags"
            :key="tag.id"
            class="tags__cloud-item"
            :style="{ color: tag.color, fontSize: cloudSize(tag.useCount) }"
            @click="openAggregate(tag.id)"
          >
            {{ tag.name }}
          </text>
        </view>
      </view>

      <view v-if="tags.length" class="card">
        <text class="tags__card-title">全部标签</text>
        <view v-for="tag in tags" :key="tag.id" class="tags__row">
          <view class="tags__row-dot" :style="{ backgroundColor: tag.color }"></view>
          <text class="tags__row-name" @click="openAggregate(tag.id)">{{ tag.name }}</text>
          <text class="tags__row-count">{{ tag.useCount }} 次</text>
          <text class="tags__row-action" @click="openEdit(tag)">改</text>
          <text class="tags__row-action tags__row-action--danger" @click="handleDelete(tag)">删</text>
        </view>
      </view>
    </view>

    <view v-if="sheetVisible" class="tag-sheet-mask" @click="closeSheet">
      <view class="tag-sheet" @click.stop>
        <text class="tag-sheet__title">{{ form.id ? '改标签' : '新标签' }}</text>
        <input
          v-model="form.name"
          class="field tag-sheet__input"
          placeholder="标签名，两个字最好记"
          placeholder-class="field-placeholder"
          :maxlength="12"
        />
        <view class="tag-sheet__colors">
          <view
            v-for="color in colors"
            :key="color"
            class="tag-sheet__color"
            :class="{ 'is-active': form.color === color }"
            :style="{ backgroundColor: color }"
            @click="form.color = color"
          ></view>
        </view>
        <view class="tag-sheet__foot">
          <view class="tag-sheet__cancel" @click="closeSheet">
            <text>算了</text>
          </view>
          <view class="btn-primary tag-sheet__save" @click="handleSave">
            <text>存下</text>
          </view>
        </view>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import EmptyState from '@/components/EmptyState.vue'
import {
  createTag,
  deleteTag,
  tagCloud,
  updateTag
} from '@/api/insight'
import { useUserStore } from '@/stores/user'
import { confirm, toast } from '@/utils/ui'
import type { TagCloudItem } from '@/types/models'

const colors = ['#5B8C7B', '#C2703F', '#6B7FA8', '#A8785A', '#7C8C5A', '#8C6B8F', '#C25A4F', '#5A7C99']

const userStore = useUserStore()

const tags = ref<TagCloudItem[]>([])
const loading = ref(false)
const sheetVisible = ref(false)

const form = reactive({
  id: '',
  name: '',
  color: colors[0]
})

const maxCount = computed(() => {
  return tags.value.reduce((max, item) => Math.max(max, item.useCount), 1)
})

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadTags()
})

async function loadTags() {
  loading.value = true
  try {
    tags.value = await tagCloud()
  } catch (e) {
    // request 层已提示
  } finally {
    loading.value = false
  }
}

/** 24 到 42rpx 之间按使用次数插值 */
function cloudSize(count: number) {
  const ratio = maxCount.value <= 0 ? 0 : count / maxCount.value
  return `${24 + Math.round(ratio * 18)}rpx`
}

function openCreate() {
  form.id = ''
  form.name = ''
  form.color = colors[0]
  sheetVisible.value = true
}

function openEdit(tag: TagCloudItem) {
  form.id = tag.id
  form.name = tag.name
  form.color = tag.color
  sheetVisible.value = true
}

function closeSheet() {
  sheetVisible.value = false
}

async function handleSave() {
  const name = form.name.trim()
  if (!name) {
    toast('标签得有个名字')
    return
  }
  try {
    if (form.id) {
      await updateTag(form.id, name, form.color)
    } else {
      await createTag(name, form.color)
    }
    sheetVisible.value = false
    toast('存好了', 'success')
    await loadTags()
  } catch (e) {
    // ignore
  }
}

async function handleDelete(tag: TagCloudItem) {
  const ok = await confirm(`删掉「${tag.name}」后，记录和笔记上的这个标签也会一起没掉`, '删除标签')
  if (!ok) {
    return
  }
  try {
    await deleteTag(tag.id)
    toast('已删除')
    await loadTags()
  } catch (e) {
    // ignore
  }
}

function openAggregate(id: string) {
  uni.navigateTo({ url: `/pages/tag/aggregate?id=${id}` })
}
</script>

<style lang="scss" scoped>
.tags {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 900px;
}

.tags__head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}

.tags__heading {
  display: block;
  font-size: 44rpx;
  font-weight: 600;
  color: $c-text;
}

.tags__sub {
  display: block;
  margin-top: 6rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.tags__add {
  height: 68rpx;
  padding: 0 $space-lg;
  border-radius: $radius-pill;
  background-color: $c-primary;
  color: #fff;
  font-size: $fs-sm;
  display: flex;
  align-items: center;
}

.tags__card-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.tags__card-hint {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tags__cloud {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: $space-md;
  margin-top: $space-md;
  min-height: 80rpx;
}

.tags__cloud-item {
  font-weight: 600;
  line-height: 1.4;
}

.tags__row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: $space-sm 0;
  border-bottom: 1rpx solid $c-border;

  &:last-child {
    border-bottom: none;
  }
}

.tags__row-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  flex-shrink: 0;
}

.tags__row-name {
  font-size: $fs-md;
  color: $c-text;
}

.tags__row-count {
  margin-left: auto;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.tags__row-action {
  font-size: $fs-xs;
  color: $c-primary-dark;
  padding: 4rpx 12rpx;
}

.tags__row-action--danger {
  color: $c-danger;
}

/* ---------- 弹层 ---------- */

.tag-sheet-mask {
  position: fixed;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  background-color: rgba(30, 34, 31, 0.42);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 100;
}

.tag-sheet {
  width: 100%;
  background-color: $c-surface;
  border-radius: $radius-lg $radius-lg 0 0;
  padding: $space-lg $space-lg calc(#{$space-lg} + env(safe-area-inset-bottom));
}

.tag-sheet__title {
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.tag-sheet__input {
  height: 88rpx;
  line-height: 88rpx;
  margin-top: $space-md;
}

.tag-sheet__colors {
  display: flex;
  flex-wrap: wrap;
  gap: $space-md;
  margin-top: $space-md;
}

.tag-sheet__color {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  border: 4rpx solid transparent;
  box-sizing: border-box;

  &.is-active {
    border-color: $c-text;
  }
}

.tag-sheet__foot {
  display: flex;
  align-items: center;
  gap: $space-md;
  margin-top: $space-lg;
}

.tag-sheet__cancel {
  padding: 0 $space-lg;
  height: 88rpx;
  line-height: 88rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.tag-sheet__save {
  flex: 1;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .tag-sheet-mask {
    align-items: center;
  }

  .tag-sheet {
    width: 440px;
    border-radius: $radius-lg;
    padding-bottom: $space-lg;
  }
}
/* #endif */
</style>
