import { get } from '@/utils/request'
import axios from 'axios'

// 歌曲相关接口
export const getSongOfId = (id: number) => get<any>(`song/detail?id=${id}`)
export const getSongOfSingerId = (id: number) => get<any>(`song/singer/detail?singerId=${id}`)
export const getSongOfSingerName = (keywords: string) => get<any>(`song/singerName/detail?name=${keywords}`)

// 下载音乐
export const download = (url: string) =>
  axios.get(url, {
    responseType: 'blob'
  })
