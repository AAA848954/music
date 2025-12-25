import { get, post } from '@/utils/request'

export const setComment = (params: Record<string, any>) => post<any>('comment/add', params)
export const setLike = (params: Record<string, any>) => post<any>('comment/like', params)

export const getAllComment = (type: number, id: number) => {
  let url = type === 1
    ? `comment/songList/detail?songListId=${id}`
    : `comment/song/detail?songId=${id}`
  return get<any>(url)
}
