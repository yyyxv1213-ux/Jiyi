<template>
  <PageShell title="记录详情" back>
    <view class="detail">
      <view v-if="record" class="card">
        <view class="detail__head">
          <text class="detail__date">{{ record.recordDate }} {{ weekday(record.recordDate) }}</text>
          <text class="detail__value">成长 +{{ record.growthValue }}</text>
        </view>

        <text class="detail__content">{{ record.content }}</text>

        <view class="detail__meta">
          <text class="detail__mood">心情 {{ moodText(record.mood) }}（{{ record.mood }}）</text>
          <text class="detail__time">写于 {{ record.createTime }}</text>
        </view>

        <view v-if="record.tags.length" class="detail__tags">
          <view
            v-for="tag in record.tags"
            :key="tag.id"
            class="detail__tag"
            :style="{ color: tag.color, borderColor: tag.color }"
          >
            <text>{{ tag.name }}</text>
          </view>
        </view>
      </view>

      <view v-else class="card detail__loading">
        <text>加载中…</text>
      </view>

      <view v-if="record" class="detail__actions">
        <view class="btn-ghost detail__btn" @click="goEdit">
          <text>编辑</text>
        </view>
        <view class="btn-primary detail__btn" @click="handleDelete">
          <text>删除</text>
        </view>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import { deleteRecord, getRecord } from '@/api/record'
import { useUserStore } from '@/stores/user'
import { moodText, weekday } from '@/utils/format'
import { confirm, toast } from '@/utils/ui'
import type { RecordItem } from '@/types/models'

const userStore = useUserStore()
const record = ref<RecordItem | null>(null)
const recordId = ref('')

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  if (options && options.id) {
    recordId.value = options.id
    load(options.id)
  }
})

async function load(id: string) {
  try {
    record.value = await getRecord(id)
  } catch (e) {
    toast('这条记录没找到')
  }
}

function goEdit() {
  uni.redirectTo({ url: `/pages/record/edit?id=${recordId.value}` })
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
</script>

<style lang="scss" scoped>
.detail {
  max-width: 760px;
  display: flex;
  flex-direction: column;
  gap: $space-md;
}

.detail__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.detail__date {
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.detail__value {
  font-size: $fs-sm;
  color: $c-primary;
  font-weight: 600;
}

.detail__content {
  display: block;
  margin: $space-md 0;
  font-size: $fs-lg;
  color: $c-text;
  line-height: 1.8;
  word-break: break-all;
}

.detail__meta {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  padding-top: $space-sm;
  border-top: 1rpx solid $c-border;
}

.detail__mood,
.detail__time {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.detail__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: $space-sm;
}

.detail__tag {
  font-size: $fs-xs;
  padding: 4rpx 16rpx;
  border-radius: $radius-pill;
  border: 1rpx solid;
}

.detail__loading {
  text-align: center;
  color: $c-text-muted;
}

.detail__actions {
  display: flex;
  gap: $space-sm;
}

.detail__btn {
  flex: 1;
}
</style>
