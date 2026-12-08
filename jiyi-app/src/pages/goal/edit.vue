<template>
  <PageShell :title="isEdit ? '编辑目标' : '新目标'" back>
    <view class="goal-edit">
      <view class="card">
        <text class="goal-edit__label">想做到什么</text>
        <input
          v-model="form.name"
          class="field goal-edit__input"
          placeholder="比如：三个月内跑完半马"
          placeholder-class="field-placeholder"
          :maxlength="100"
        />
        <textarea
          v-model="form.description"
          class="field goal-edit__textarea"
          placeholder="写点为什么想做这个，选填"
          placeholder-class="field-placeholder"
          :maxlength="500"
          auto-height
        />
      </view>

      <view class="card">
        <text class="goal-edit__label">截止日期</text>
        <view class="goal-edit__row">
          <picker mode="date" :value="form.deadline" :start="today" @change="onDeadlineChange">
            <text class="goal-edit__date">{{ form.deadline || '选一个日子' }}</text>
          </picker>
          <text class="goal-edit__hint">倒计时按这天 23:59 算</text>
        </view>
      </view>

      <view class="card">
        <text class="goal-edit__label">用个颜色区分</text>
        <view class="goal-edit__colors">
          <view
            v-for="color in colors"
            :key="color"
            class="goal-edit__color"
            :class="{ 'is-active': form.themeColor === color }"
            :style="{ backgroundColor: color }"
            @click="form.themeColor = color"
          ></view>
        </view>
      </view>

      <!-- 里程碑只在新建时一起填，编辑页不动它，去详情页加更顺手 -->
      <view v-if="!isEdit" class="card">
        <view class="row-between">
          <text class="goal-edit__label">先想几个里程碑</text>
          <text class="goal-edit__add-ms" @click="addMilestoneRow">＋ 加一行</text>
        </view>
        <text class="goal-edit__hint goal-edit__hint--block">可以留空，之后在目标详情里补</text>

        <view v-for="(item, index) in form.milestones" :key="index" class="goal-edit__ms">
          <input
            v-model="item.name"
            class="field goal-edit__ms-name"
            placeholder="里程碑名称"
            placeholder-class="field-placeholder"
            :maxlength="40"
          />
          <picker mode="date" :value="item.planDate" :start="today" @change="onMsDateChange(index, $event)">
            <text class="goal-edit__ms-date">{{ item.planDate || '计划日' }}</text>
          </picker>
          <text class="goal-edit__ms-del" @click="removeMilestoneRow(index)">×</text>
        </view>
      </view>

      <view class="btn-primary" :class="{ 'is-disabled': saving }" @click="handleSave">
        <text>{{ saving ? '保存中…' : isEdit ? '保存修改' : '立下目标' }}</text>
      </view>

      <view v-if="isEdit" class="goal-edit__delete" @click="handleDelete">
        <text>删除这个目标</text>
      </view>
    </view>
  </PageShell>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import PageShell from '@/components/PageShell.vue'
import { createGoal, deleteGoal, getGoal, updateGoal } from '@/api/plan'
import { useUserStore } from '@/stores/user'
import { toDateOnly } from '@/utils/format'
import { confirm, toast } from '@/utils/ui'
import type { GoalForm } from '@/types/models'

const colors = ['#5B8C7B', '#C2703F', '#6B7FA8', '#A8785A', '#7C8C5A', '#8C6B8F']

const userStore = useUserStore()
const today = toDateOnly(new Date())

const goalId = ref('')
const isEdit = ref(false)
const saving = ref(false)

const form = reactive<GoalForm>({
  name: '',
  description: '',
  themeColor: colors[0],
  deadline: '',
  milestones: [] as { name: string; planDate?: string }[]
})

onLoad((options: any) => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  if (options && options.id) {
    goalId.value = options.id
    isEdit.value = true
    loadGoal(options.id)
  }
})

async function loadGoal(id: string) {
  try {
    const goal = await getGoal(id)
    form.name = goal.name
    form.description = goal.description || ''
    form.themeColor = goal.themeColor
    form.deadline = goal.deadline
  } catch (e) {
    toast('目标没读出来')
  }
}

function onDeadlineChange(e: any) {
  form.deadline = e.detail.value
}

function addMilestoneRow() {
  if (!form.milestones) {
    form.milestones = []
  }
  form.milestones.push({ name: '', planDate: '' })
}

function removeMilestoneRow(index: number) {
  form.milestones && form.milestones.splice(index, 1)
}

function onMsDateChange(index: number, e: any) {
  if (form.milestones) {
    form.milestones[index].planDate = e.detail.value
  }
}

async function handleSave() {
  if (saving.value) {
    return
  }
  const name = form.name.trim()
  if (!name) {
    toast('先给目标起个名字')
    return
  }
  if (!form.deadline) {
    toast('选个截止日期')
    return
  }

  saving.value = true
  try {
    const payload: GoalForm = {
      name,
      description: form.description ? form.description.trim() : '',
      themeColor: form.themeColor,
      deadline: form.deadline
    }
    if (!isEdit.value && form.milestones) {
      // 空名称的行直接丢掉，别让用户删
      payload.milestones = form.milestones
        .filter((item) => item.name && item.name.trim())
        .map((item) => ({
          name: item.name.trim(),
          planDate: item.planDate || undefined
        }))
    }

    if (isEdit.value) {
      await updateGoal(goalId.value, payload)
    } else {
      await createGoal(payload)
    }
    toast(isEdit.value ? '改好了' : '目标立好了', 'success')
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
  const ok = await confirm('目标删掉后，下面的待办会变成独立待办，确定要删？', '删除目标')
  if (!ok) {
    return
  }
  try {
    await deleteGoal(goalId.value)
    toast('删掉了')
    setTimeout(() => {
      uni.navigateBack({ delta: 2 })
    }, 500)
  } catch (e) {
    // ignore
  }
}
</script>

<style lang="scss" scoped>
.goal-edit {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 760px;
}

.goal-edit__label {
  font-size: $fs-sm;
  color: $c-text-secondary;
  font-weight: 600;
}

.goal-edit__input {
  height: 96rpx;
  line-height: 96rpx;
  margin-top: $space-sm;
  font-size: $fs-lg;
}

.goal-edit__textarea {
  width: 100%;
  min-height: 160rpx;
  margin-top: $space-sm;
  line-height: 1.7;
}

.goal-edit__row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: $space-sm;
}

.goal-edit__date {
  font-size: $fs-md;
  color: $c-primary-dark;
}

.goal-edit__hint {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.goal-edit__hint--block {
  display: block;
  margin-top: 6rpx;
}

.goal-edit__colors {
  display: flex;
  gap: $space-md;
  margin-top: $space-md;
}

.goal-edit__color {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  border: 4rpx solid transparent;
  box-sizing: border-box;

  &.is-active {
    border-color: $c-text;
    transform: scale(1.05);
  }
}

.goal-edit__add-ms {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.goal-edit__ms {
  display: flex;
  align-items: center;
  gap: $space-sm;
  margin-top: $space-sm;
}

.goal-edit__ms-name {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: $fs-sm;
}

.goal-edit__ms-date {
  font-size: $fs-sm;
  color: $c-primary-dark;
  white-space: nowrap;
}

.goal-edit__ms-del {
  font-size: $fs-md;
  color: $c-text-muted;
  padding: 0 8rpx;
}

.goal-edit__delete {
  text-align: center;
  padding: $space-sm;
  font-size: $fs-sm;
  color: $c-danger;
}
</style>
