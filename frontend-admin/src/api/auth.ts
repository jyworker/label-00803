import request from './request'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  tokenType: string
  expiresIn: number
}

export interface MenuInfo {
  id: number
  menuName: string
  parentId: number
  path: string
  component: string
  perms: string
  icon: string
  menuType: string
  sort: number
  visible: number
  children?: MenuInfo[]
}

export interface UserInfo {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  avatar: string
  gender: number
  roles: string[]
  permissions: string[]
  menus: MenuInfo[]
}

// 登录
export function login(data: LoginParams): Promise<LoginResult> {
  return request.post('/auth/login', data)
}

// 退出登录
export function logout(): Promise<void> {
  return request.post('/auth/logout')
}

// 获取用户信息
export function getUserInfo(): Promise<UserInfo> {
  return request.get('/user/info')
}

// 刷新 Token
export function refreshToken(): Promise<LoginResult> {
  return request.post('/auth/refresh')
}
