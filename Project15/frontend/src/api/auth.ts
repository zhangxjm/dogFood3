import request from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  realName: string
  role: number
  classId?: number
  avatar?: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export const login = (data: LoginParams) => {
  return request.post<ApiResponse<LoginResult>>('/auth/login', data)
}