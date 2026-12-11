<template>
  <PageShell title="我的">
    <view class="me">
      <view class="me__hero">
        <view class="me__avatar">
          <image v-if="profile && profile.avatar" class="me__avatar-img" :src="profile.avatar" mode="aspectFill" />
          <text v-else>{{ avatarText }}</text>
        </view>
        <view class="me__hero-body">
          <text class="me__nickname">{{ profile ? profile.nickname : '还没登录' }}</text>
          <text class="me__signature">{{ (profile && profile.signature) || '这个人很懒，还没写签名' }}</text>
          <text v-if="profile && profile.motto" class="me__motto">「{{ profile.motto }}」</text>
        </view>
        <text class="me__edit" @click="openProfileSheet">编辑</text>
      </view>

      <view class="me__growth">
        <view class="me__growth-item">
          <text class="me__growth-num">{{ profile ? profile.totalGrowth : 0 }}</text>
          <text class="me__growth-label">总成长值</text>
        </view>
        <view class="me__growth-item">
          <text class="me__growth-num">{{ overview ? overview.streakDays : 0 }}</text>
          <text class="me__growth-label">连续记录天数</text>
        </view>
        <view class="me__growth-item">
          <text class="me__growth-num">{{ badgeCount }}</text>
          <text class="me__growth-label">收集徽章</text>
        </view>
      </view>

      <view class="card">
        <text class="me__card-title">成长档案</text>
        <view class="me__archive">
          <view class="me__archive-item">
            <text class="me__archive-num">{{ overview ? overview.recordCount : 0 }}</text>
            <text class="me__archive-label">记录</text>
          </view>
          <view class="me__archive-item">
            <text class="me__archive-num">{{ overview ? overview.noteCount : 0 }}</text>
            <text class="me__archive-label">笔记</text>
          </view>
          <view class="me__archive-item">
            <text class="me__archive-num">{{ overview ? overview.todoDone : 0 }}</text>
            <text class="me__archive-label">完成待办</text>
          </view>
          <view class="me__archive-item">
            <text class="me__archive-num">{{ goalCount }}</text>
            <text class="me__archive-label">目标</text>
          </view>
        </view>
      </view>

      <view class="card">
        <view class="row-between">
          <text class="me__card-title">徽章</text>
          <text class="me__card-more" @click="goStats">全部徽章 ›</text>
        </view>
        <view v-if="ownedBadges.length" class="me__badges">
          <view v-for="badge in ownedBadges" :key="badge.code" class="me__badge">
            <view class="me__badge-icon">
              <text>{{ badge.name }}</text>
            </view>
            <text class="me__badge-desc">{{ badge.description }}</text>
          </view>
        </view>
        <text v-else class="me__badge-empty">还一个都没拿到，先写第一条记录试试</text>
      </view>

      <view class="card">
        <text class="me__card-title">数据</text>
        <view class="me__row" @click="exportJson">
          <text class="me__row-name">导出备份（JSON）</text>
          <text class="me__row-hint">带走所有记录、笔记、待办</text>
        </view>
        <view class="me__row" @click="exportMarkdown">
          <text class="me__row-name">导出笔记（Markdown）</text>
          <text class="me__row-hint">适合放进自己的笔记软件</text>
        </view>
        <view class="me__row" @click="openImportSheet">
          <text class="me__row-name">导入备份</text>
          <text class="me__row-hint">粘贴之前导出的 JSON</text>
        </view>
        <view class="me__row me__row--danger" @click="handleClear">
          <text class="me__row-name">清空所有数据</text>
          <text class="me__row-hint">账号还在，内容全没</text>
        </view>
      </view>

      <view class="btn-ghost me__logout" @click="handleLogout">
        <text>退出登录</text>
      </view>

      <text class="me__version">迹忆 v1.0.0</text>
    </view>

    <!-- 改资料 -->
    <view v-if="profileSheet" class="me-mask" @click="profileSheet = false">
      <view class="me-sheet" @click.stop>
        <text class="me-sheet__title">改一下资料</text>
        <text class="me-sheet__label">昵称</text>
        <input
          v-model="form.nickname"
          class="field me-sheet__input"
          placeholder="怎么称呼你"
          placeholder-class="field-placeholder"
          :maxlength="20"
        />
        <text class="me-sheet__label">签名</text>
        <input
          v-model="form.signature"
          class="field me-sheet__input"
          placeholder="一句话介绍自己"
          placeholder-class="field-placeholder"
          :maxlength="50"
        />
        <text class="me-sheet__label">座右铭</text>
        <input
          v-model="form.motto"
          class="field me-sheet__input"
          placeholder="每天提醒自己的一句话"
          placeholder-class="field-placeholder"
          :maxlength="50"
        />
        <view class="me-sheet__foot">
          <view class="me-sheet__cancel" @click="profileSheet = false">
            <text>算了</text>
          </view>
          <view class="btn-primary me-sheet__save" @click="saveProfile">
            <text>保存</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 导入备份 -->
    <view v-if="importSheet" class="me-mask" @click="importSheet = false">
      <view class="me-sheet" @click.stop>
        <text class="me-sheet__title">粘贴备份内容</text>
        <text class="me-sheet__tip">导入会覆盖当前账号的数据，先用 JSON 导出备份更稳妥</text>
        <textarea
          v-model="importText"
          class="field me-sheet__textarea"
          placeholder='把以 {"exportTime": ... 开头的内容整段粘进来'
          placeholder-class="field-placeholder"
        />
        <view class="me-sheet__foot">
          <view class="me-sheet__cancel" @click="importSheet = false">
            <text>取消</text>
          </view>
          <view class="btn-primary me-sheet__save" @click="handleImport">
            <text>开始导入</text>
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
import {
  clearAllData,
  exportBackup,
  getOverview,
  importBackup,
  listBadges
} from '@/api/insight'
import { listGoals } from '@/api/plan'
import { useUserStore } from '@/stores/user'
import { apiBaseUrl, getToken } from '@/utils/request'
import { toDateOnly } from '@/utils/format'
import { confirm, toast } from '@/utils/ui'
import type { BadgeItem, Overview } from '@/types/models'

const userStore = useUserStore()

const overview = ref<Overview | null>(null)
const badges = ref<BadgeItem[]>([])
const goalCount = ref(0)
const profileSheet = ref(false)
const importSheet = ref(false)
const importText = ref('')

const form = reactive({
  nickname: '',
  signature: '',
  motto: ''
})

const profile = computed(() => userStore.profile)

const avatarText = computed(() => {
  const name = profile.value ? profile.value.nickname : ''
  return name ? name.substring(0, 1) : '迹'
})

const ownedBadges = computed(() => badges.value.filter((b) => b.achieved))

const badgeCount = computed(() => ownedBadges.value.length)

onShow(() => {
  if (!userStore.isLogin) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  userStore.ensureProfile()
  userStore.refreshProfile().catch(() => {
    // 离线时用缓存的资料顶着
  })
  loadStats()
})

async function loadStats() {
  try {
    const [ov, badgeList, goals] = await Promise.all([getOverview(), listBadges(), listGoals()])
    overview.value = ov
    badges.value = badgeList
    goalCount.value = goals.length
  } catch (e) {
    // request 层已提示
  }
}

function openProfileSheet() {
  const p = profile.value
  form.nickname = p ? p.nickname : ''
  form.signature = p && p.signature ? p.signature : ''
  form.motto = p && p.motto ? p.motto : ''
  profileSheet.value = true
}

async function saveProfile() {
  const nickname = form.nickname.trim()
  if (!nickname) {
    toast('昵称别空着')
    return
  }
  try {
    await userStore.saveProfile({
      nickname,
      signature: form.signature.trim(),
      motto: form.motto.trim()
    })
    profileSheet.value = false
    toast('改好了', 'success')
  } catch (e) {
    // ignore
  }
}

/** 文本存成文件，H5 走下载，小程序没有下载入口就复制到剪贴板 */
function downloadText(text: string, fileName: string, mime: string) {
  // #ifdef H5
  const blob = new Blob([text], { type: mime })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  // #endif
  // #ifndef H5
  uni.setClipboardData({
    data: text,
    success: () => toast('内容已复制，粘贴到文件里就能存下')
  })
  // #endif
}

async function exportJson() {
  try {
    const backup = await exportBackup()
    const text = JSON.stringify(backup, null, 2)
    downloadText(text, `迹忆备份-${toDateOnly(new Date())}.json`, 'application/json;charset=utf-8')
    // #ifdef H5
    toast('备份文件已开始下载', 'success')
    // #endif
  } catch (e) {
    // ignore
  }
}

function exportMarkdown() {
  const token = getToken()
  uni.request({
    url: `${apiBaseUrl()}/data/export/markdown`,
    header: { Authorization: `Bearer ${token}` },
    success: (res: any) => {
      if (res.statusCode === 401) {
        toast('登录过期了，重新登一下')
        return
      }
      const text = typeof res.data === 'string' ? res.data : JSON.stringify(res.data)
      downloadText(text, `迹忆笔记-${toDateOnly(new Date())}.md`, 'text/markdown;charset=utf-8')
      // #ifdef H5
      toast('Markdown 已开始下载', 'success')
      // #endif
    },
    fail: () => toast('导出没成功，稍后再试')
  })
}

function openImportSheet() {
  importText.value = ''
  importSheet.value = true
}

async function handleImport() {
  const text = importText.value.trim()
  if (!text) {
    toast('先把备份内容粘进来')
    return
  }
  let backup: any
  try {
    backup = JSON.parse(text)
  } catch (e) {
    toast('这段内容不是合法的 JSON')
    return
  }
  if (!backup || typeof backup !== 'object') {
    toast('备份格式看着不对')
    return
  }
  const ok = await confirm('导入会覆盖当前账号的数据，确定继续？', '导入备份')
  if (!ok) {
    return
  }
  try {
    await importBackup(backup)
    importSheet.value = false
    toast('导入完成', 'success')
    await Promise.all([loadStats(), userStore.refreshProfile()])
  } catch (e) {
    // ignore
  }
}

async function handleClear() {
  const ok = await confirm('记录、笔记、待办、目标都会删掉，这个操作找不回来', '清空数据')
  if (!ok) {
    return
  }
  try {
    await clearAllData()
    toast('清空了，重新开始')
    await Promise.all([loadStats(), userStore.refreshProfile()])
  } catch (e) {
    // ignore
  }
}

async function handleLogout() {
  const ok = await confirm('退出后要重新登录才能看数据', '退出登录')
  if (!ok) {
    return
  }
  userStore.logout()
}

function goStats() {
  uni.navigateTo({ url: '/pages/stats/stats' })
}
</script>

<style lang="scss" scoped>
.me {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  max-width: 760px;
}

.me__hero {
  display: flex;
  align-items: center;
  gap: $space-md;
  background-color: $c-surface;
  border-radius: $radius-lg;
  padding: $space-lg;
  box-shadow: $shadow-card;
}

.me__avatar {
  width: 112rpx;
  height: 112rpx;
  border-radius: 50%;
  background-color: $c-primary-light;
  color: $c-primary-dark;
  font-size: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.me__avatar-img {
  width: 100%;
  height: 100%;
}

.me__hero-body {
  flex: 1;
  min-width: 0;
}

.me__nickname {
  display: block;
  font-size: $fs-xl;
  font-weight: 600;
  color: $c-text;
}

.me__signature {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.me__motto {
  display: block;
  margin-top: 4rpx;
  font-size: $fs-xs;
  color: $c-primary-dark;
}

.me__edit {
  flex-shrink: 0;
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.me__growth {
  display: flex;
  background-color: $c-surface;
  border-radius: $radius-lg;
  padding: $space-md 0;
  box-shadow: $shadow-card;
}

.me__growth-item {
  flex: 1;
  text-align: center;
  border-right: 1rpx solid $c-border;

  &:last-child {
    border-right: none;
  }
}

.me__growth-num {
  display: block;
  font-size: $fs-xl;
  font-weight: 700;
  color: $c-text;
}

.me__growth-label {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.me__card-title {
  font-size: $fs-md;
  font-weight: 600;
  color: $c-text;
}

.me__card-more {
  font-size: $fs-sm;
  color: $c-primary-dark;
}

.me__archive {
  display: flex;
  margin-top: $space-md;
}

.me__archive-item {
  flex: 1;
  text-align: center;
}

.me__archive-num {
  display: block;
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.me__archive-label {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.me__badges {
  display: flex;
  flex-wrap: wrap;
  gap: $space-sm;
  margin-top: $space-md;
}

.me__badge {
  width: calc(33.33% - #{$space-sm});
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.me__badge-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  background-color: $c-primary-light;
  color: $c-primary-dark;
  font-size: $fs-xs;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8rpx;
  box-sizing: border-box;
}

.me__badge-desc {
  margin-top: 6rpx;
  font-size: 18rpx;
  color: $c-text-muted;
  line-height: 1.4;
}

.me__badge-empty {
  display: block;
  padding: $space-md 0 0;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.me__row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding: $space-md 0;
  border-bottom: 1rpx solid $c-border;

  &:last-child {
    border-bottom: none;
  }
}

.me__row--danger .me__row-name {
  color: $c-danger;
}

.me__row-name {
  font-size: $fs-md;
  color: $c-text;
}

.me__row-hint {
  font-size: $fs-xs;
  color: $c-text-muted;
}

.me__logout {
  margin-top: $space-sm;
}

.me__version {
  text-align: center;
  font-size: $fs-xs;
  color: $c-text-muted;
  padding: $space-sm 0 $space-xl;
}

/* ---------- 弹层 ---------- */

.me-mask {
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

.me-sheet {
  width: 100%;
  background-color: $c-surface;
  border-radius: $radius-lg $radius-lg 0 0;
  padding: $space-lg $space-lg calc(#{$space-lg} + env(safe-area-inset-bottom));
}

.me-sheet__title {
  font-size: $fs-lg;
  font-weight: 600;
  color: $c-text;
}

.me-sheet__tip {
  display: block;
  margin-top: 6rpx;
  font-size: $fs-xs;
  color: $c-text-muted;
}

.me-sheet__label {
  display: block;
  margin-top: $space-md;
  font-size: $fs-sm;
  color: $c-text-secondary;
}

.me-sheet__input {
  height: 84rpx;
  line-height: 84rpx;
  margin-top: 8rpx;
}

.me-sheet__textarea {
  width: 100%;
  height: 280rpx;
  margin-top: $space-md;
  font-size: $fs-sm;
  line-height: 1.6;
}

.me-sheet__foot {
  display: flex;
  align-items: center;
  gap: $space-md;
  margin-top: $space-lg;
}

.me-sheet__cancel {
  padding: 0 $space-lg;
  height: 88rpx;
  line-height: 88rpx;
  font-size: $fs-sm;
  color: $c-text-muted;
}

.me-sheet__save {
  flex: 1;
}

/* #ifdef H5 */
@media (min-width: 900px) {
  .me-mask {
    align-items: center;
  }

  .me-sheet {
    width: 480px;
    border-radius: $radius-lg;
    padding-bottom: $space-lg;
  }
}
/* #endif */
</style>
