import request from './request'

export interface User {
  id: number | string
  username: string
  nickname: string
  email: string
  phone: string
  avatar: string
  gender: number
  status: number
  createTime: string
}

export interface UserQuery {
  pageNum?: number
  pageSize?: number
  username?: string
  status?: number
}

export interface PageResult<T> {
  records: T[]
  total: number | string
  size: number | string
  current: number | string
}

export interface CreateUserParams {
  username: string
  password: string
  nickname?: string
  email?: string
  phone?: string
  gender?: number
  roleIds?: number[]
}

export interface UpdateUserParams {
  nickname?: string
  email?: string
  phone?: string
  gender?: number
  status?: number
  roleIds?: number[]
}

// 获取用户列表
export function getUserList(params: UserQuery): Promise<PageResult<User>> {
  return request.get('/user/list', { params })
}

// 创建用户
export function createUser(data: CreateUserParams): Promise<void> {
  return request.post('/user', data)
}

// 更新用户
export function updateUser(id: number | string, data: UpdateUserParams): Promise<void> {
  return request.put(`/user/${id}`, data)
}

// 删除用户
export function deleteUser(id: number | string): Promise<void> {
  return request.delete(`/user/${id}`)
}
