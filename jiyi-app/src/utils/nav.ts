/**
 * 页面跳转统一走这里。
 * 小程序里 tabBar 页面只能用 switchTab，普通页面才用 navigateTo，
 * 所以得有个地方把这两个判断收一下，别每个页面自己写。
 */
export const TAB_PAGES = [
  '/pages/index/index',
  '/pages/todo/todo',
  '/pages/note/list',
  '/pages/goal/list',
  '/pages/profile/profile'
]

export function navTo(url: string) {
  const path = url.split('?')[0]
  if (TAB_PAGES.indexOf(path) >= 0) {
    // #ifdef MP-WEIXIN
    uni.switchTab({ url })
    // #endif
    // #ifndef MP-WEIXIN
    uni.reLaunch({ url })
    // #endif
    return
  }
  uni.navigateTo({ url })
}

export function goBack(delta = 1) {
  const pages = getCurrentPages()
  if (pages.length > delta) {
    uni.navigateBack({ delta })
  } else {
    navTo('/pages/index/index')
  }
}
