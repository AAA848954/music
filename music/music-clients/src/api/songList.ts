import { get } from '@/utils/request'

export const getAllSongList = () => get<any>('songList')
export const getSongList = (userId: number) => get<any>(`songList/recommend?userId=${userId}`)
export const getSongListOfStyle = (style: string) => get<any>(`songList/style/detail?style=${style}`)
export const getSongListOfLikeTitle = (keywords: string) => get<any>(`songList/likeTitle/detail?title=${keywords}`)
export const getListSongOfSongId = (songListId: number) => get<any>(`listSong/detail?songListId=${songListId}`)
