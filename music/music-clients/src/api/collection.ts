import { get, post } from '@/utils/request'

export const getCollectionOfUser = (userId: number) => get<any>(`collection/detail?userId=${userId}`)
export const setCollection = (params: Record<string, any>) => post<any>('collection/add', params)
