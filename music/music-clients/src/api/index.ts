import axios from 'axios'
import { get, post } from '@/utils/request'

// =======================> 用户 API
export const loginIn = (params: Record<string, any>) => post<any>('user/login/status', params)
export const SignUp = (params: Record<string, any>) => post<any>('user/add', params)
export const updateUserMsg = (params: Record<string, any>) => post<any>('user/update', params)
export const getUserOfId = (id: number) => get<any>(`user/detail?id=${id}`)

// =======================> 歌单 API
export const getAllSongList = () => get<any>('songList')
export const getSongList = (userId: number) => get<any>(`songList/recommend?userId=${userId}`)
export const getSongListOfStyle = (style: string) => get<any>(`songList/style/detail?style=${style}`)
export const getSongListOfLikeTitle = (keywords: string) => get<any>(`songList/likeTitle/detail?title=${keywords}`)
export const getListSongOfSongId = (songListId: number) => get<any>(`listSong/detail?songListId=${songListId}`)

// =======================> 歌手 API
export const getAllSinger = () => get<any>('singer')
export const getSingerOfSex = (sex: number) => get<any>(`singer/sex/detail?sex=${sex}`)

// =======================> 收藏 API
export const getCollectionOfUser = (userId: number) => get<any>(`collection/detail?userId=${userId}`)
export const setCollection = (params: Record<string, any>) => post<any>('collection/add', params)

// =======================> 评分 API
export const setRank = (params: Record<string, any>) => post<any>('rank/add', params)
export const getRankOfSongListId = (songListId: number) => get<any>(`rank?songListId=${songListId}`)

// =======================> 评论 API
export const setComment = (params: Record<string, any>) => post<any>('comment/add', params)
export const setLike = (params: Record<string, any>) => post<any>('comment/like', params)
export const getAllComment = (type: number, id: number) => {
  let url = ''
  if (type === 1) {
    url = `comment/songList/detail?songListId=${id}`
  } else if (type === 0) {
    url = `comment/song/detail?songId=${id}`
  }
  return get<any>(url)
}

// =======================> 歌曲 API
export const getSongOfId = (id: number) => get<any>(`song/detail?id=${id}`)
export const getSongOfSingerId = (id: number) => get<any>(`song/singer/detail?singerId=${id}`)
export const getSongOfSingerName = (keywords: string) => get<any>(`song/singerName/detail?name=${keywords}`)

// 下载音乐
export const download = (url: string) =>
  axios.get(url, {
    responseType: 'blob'
  })

