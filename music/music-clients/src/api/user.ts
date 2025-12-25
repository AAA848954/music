import { get, post } from '@/utils/request'

export const loginIn = (params: Record<string, any>) => post<any>('user/login/status', params)
export const SignUp = (params: Record<string, any>) => post<any>('user/add', params)
export const updateUserMsg = (params: Record<string, any>) => post<any>('user/update', params)
export const getUserOfId = (id: number) => get<any>(`user/detail?id=${id}`)
