/**
 * 后端统一返回结构。code === 0 才算成功，其余都当失败处理。
 */
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

/**
 * 分页结构。total/size 是数字，records 里的 id 是字符串（后端把 Long 转成了字符串）。
 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}
