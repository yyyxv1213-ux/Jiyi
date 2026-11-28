import { defineStore } from 'pinia'
import { login as loginApi, getProfile as fetchProfileApi, updateProfile } from '@/api/auth'
import { TOKEN_KEY, USER_KEY } from '@/types/constants'
import type { LoginResult, UserProfile } from '@/types/models'

interface UserState {
  token: string
  profile: UserProfile | null
}

/**
 * 登录态。
 * token 和用户信息都落一份到本地缓存，冷启动先恢复再请求接口，
 * 不然每次进来都要闪一下登录页。
 */
export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: '',
    profile: null
  }),

  getters: {
    isLogin: (state) => !!state.token,
    nickname: (state) => (state.profile ? state.profile.nickname : ''),
    totalGrowth: (state) => (state.profile ? state.profile.totalGrowth : 0)
  },

  actions: {
    restore() {
      this.token = uni.getStorageSync(TOKEN_KEY) || ''
      const cached = uni.getStorageSync(USER_KEY)
      if (cached) {
        try {
          this.profile = typeof cached === 'string' ? JSON.parse(cached) : cached
        } catch (e) {
          this.profile = null
        }
      }
    },

    async login(username: string, password: string) {
      const result: LoginResult = await loginApi(username, password)
      this.token = result.token
      uni.setStorageSync(TOKEN_KEY, result.token)
      await this.refreshProfile()
      return result
    },

    async refreshProfile() {
      const profile = await fetchProfileApi()
      this.profile = profile
      uni.setStorageSync(USER_KEY, JSON.stringify(profile))
      return profile
    },

    async saveProfile(data: { nickname: string; avatar?: string; signature?: string; motto?: string }) {
      await updateProfile(data)
      await this.refreshProfile()
    },

    /** 本地有 token 但没资料的时候补拉一次 */
    ensureProfile() {
      if (!this.profile && this.token) {
        this.refreshProfile().catch(() => {
          // 拉失败就先不管，页面各自有兜底
        })
      }
    },

    logout() {
      this.token = ''
      this.profile = null
      uni.removeStorageSync(TOKEN_KEY)
      uni.removeStorageSync(USER_KEY)
      uni.reLaunch({ url: '/pages/login/login' })
    }
  }
})
