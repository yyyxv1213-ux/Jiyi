/**
 * 交互反馈的小封装。
 * 主要是把 uni 的 callback 写法包成 Promise，页面里好串。
 */

export function toast(title: string, icon: 'none' | 'success' = 'none') {
  uni.showToast({ title, icon, duration: 1800 })
}

export function confirm(content: string, title = '确认一下'): Promise<boolean> {
  return new Promise((resolve) => {
    uni.showModal({
      title,
      content,
      confirmColor: '#5B8C7B',
      success: (res) => resolve(!!res.confirm),
      fail: () => resolve(false)
    })
  })
}

export function vibrate() {
  // 小程序里点完成给点触感反馈，h5 上没有这个能力，静默失败就行
  try {
    uni.vibrateShort({})
  } catch (e) {
    // ignore
  }
}
