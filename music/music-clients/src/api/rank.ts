import { get, post } from '@/utils/request'

export const setRank = (params: Record<string, any>) => post<any>('rank/add', params)
export const getRankOfSongListId = (songListId: number) => get<any>(`rank?songListId=${songListId}`)
