import { get, post, put } from '@/utils/request'
import type { LoginResult, UserProfile } from '@/types/models'

export function login(username: string, password: string) {
  return post<LoginResult>('/auth/login', { username, password }, '登录中')
}

export function register(data: { username: string; password: string; nickname: string }) {
  return post<void>('/auth/register', data, '注册中')
}

export function logoutApi() {
  return post<void>('/auth/logout')
}

export function getProfile() {
  return get<UserProfile>('/user/profile')
}

export function updateProfile(data: {
  nickname: string
  avatar?: string
  signature?: string
  motto?: string
}) {
  return put<void>('/user/profile', data, '保存中')
}
