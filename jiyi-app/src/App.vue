<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'

onLaunch(() => {
  // 冷启动先把本地 token 读进来，不然一进首页就被踢去登录页
  const userStore = useUserStore()
  userStore.restore()
})
</script>

<style lang="scss">
@import '@/styles/base.scss';
</style>
