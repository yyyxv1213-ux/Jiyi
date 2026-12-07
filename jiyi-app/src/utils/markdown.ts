/**
 * 极简 markdown 渲染。
 * 只处理笔记里真正常用的几种：标题、加粗、行内代码、引用、无序列表。
 * 引一个完整的解析库包会大不少，这里够用了。
 *
 * 注意输出带的是行内 style 而不是 class，
 * 微信小程序的 rich-text 不认外部样式表，只能靠行内样式兜。
 */

function escapeHtml(text: string): string {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

function inline(text: string): string {
  let result = escapeHtml(text)
  result = result.replace(/\*\*(.+?)\*\*/g, '<span style="font-weight:600">$1</span>')
  result = result.replace(
    /`(.+?)`/g,
    '<span style="background:#F1F0EC;padding:1px 4px;border-radius:3px;font-family:monospace">$1</span>'
  )
  return result
}

export function renderMarkdown(source: string): string {
  if (!source) {
    return ''
  }
  const lines = source.replace(/\r\n/g, '\n').split('\n')
  const html: string[] = []
  let inList = false

  const closeList = () => {
    if (inList) {
      html.push('</div>')
      inList = false
    }
  }

  for (const raw of lines) {
    const line = raw.replace(/\s+$/, '')

    if (!line.trim()) {
      closeList()
      continue
    }

    const heading = line.match(/^(#{1,3})\s+(.*)$/)
    if (heading) {
      closeList()
      const level = heading[1].length
      const size = level === 1 ? '20px' : level === 2 ? '17px' : '15px'
      html.push(
        `<div style="font-size:${size};font-weight:600;margin:14px 0 6px;color:#2E3330">${inline(
          heading[2]
        )}</div>`
      )
      continue
    }

    if (line.indexOf('> ') === 0) {
      closeList()
      html.push(
        `<div style="border-left:3px solid #D8E5DD;padding-left:10px;color:#6F7873;margin:8px 0">${inline(
          line.slice(2)
        )}</div>`
      )
      continue
    }

    if (/^[-*]\s+/.test(line)) {
      if (!inList) {
        html.push('<div style="margin:6px 0">')
        inList = true
      }
      html.push(
        `<div style="padding-left:14px;position:relative;color:#2E3330"><span style="position:absolute;left:2px">·</span>${inline(
          line.replace(/^[-*]\s+/, '')
        )}</div>`
      )
      continue
    }

    closeList()
    html.push(`<div style="margin:6px 0;color:#2E3330;line-height:1.8">${inline(line)}</div>`)
  }

  closeList()
  return html.join('')
}

/** 列表页截一段纯文本，别把 markdown 符号露出来 */
export function plainSnippet(source?: string, limit = 60): string {
  if (!source) {
    return '还没有写正文'
  }
  const plain = source
    .replace(/[#>*`]/g, '')
    .replace(/\s+/g, ' ')
    .trim()
  if (!plain) {
    return '还没有写正文'
  }
  return plain.length > limit ? `${plain.substring(0, limit)}…` : plain
}
