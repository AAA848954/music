import { useStore } from 'vuex'
import { ElNotification } from 'element-plus'
import { getCollectionOfUser, getSongOfSingerName } from '../api/index'

// 提示信息函数
export function useNotify () {
  function notify (message: string, type: 'success' | 'warning' | 'info' | 'error') {
    ElNotification({
      message,
      type,
      duration: 3000
    })
  }
  return { notify }
}

// 解析歌词
export function parseLyric (text: string = ''): [number, string][] {
  if (!text) return []

  let lines = text.split('\n')
  const pattern = /\[\d{2}:\d{2}.(\d{3}|\d{2})\]/g
  const result: [number, string][] = []

  if (!(/\[.+\]/.test(text))) {
    return [[0, text]]
  }

  while (lines.length && !pattern.test(lines[0])) {
    lines = lines.slice(1)
  }

  if (lines[lines.length - 1]?.length === 0) lines.pop()

  for (const line of lines) {
    const time = line.match(pattern)
    const value = line.replace(pattern, '')
    if (!time) continue

    for (const t of time) {
      const parts = t.slice(1, -1).split(':')
      if (value !== '') {
        result.push([parseInt(parts[0], 10) * 60 + parseFloat(parts[1]), value])
      }
    }
  }

  result.sort((a, b) => a[0] - b[0])
  return result
}

// 处理图片链接
export function attachImageUrl (srcUrl: string): string {
  const store = useStore()
  if (!srcUrl) return '../assets/img/user.jpg'
  return srcUrl.startsWith('http') ? srcUrl : store.state.configure.HOST + srcUrl
}

// 格式化生日
export function attachBirth (val: string): string {
  const birth = String(val).match(/[0-9-]+(?=\s)/)
  return Array.isArray(birth) ? birth[0] : birth || ''
}

// 取名字的后半部分
export function replaceFName (str: string = ''): string {
  const arr = str.split('-')
  return arr[1] || ''
}

// 取名字的前半部分
export function replaceLName (str: string = ''): string {
  const arr = str.split('-')
  return arr[0] || ''
}

// 播放音乐相关逻辑
export function usePlay () {
  const store = useStore()
  const { notify } = useNotify()

  async function toplay (
    id: number,
    url: string,
    pic: string,
    index: number,
    name: string,
    lyric: string
  ) {
    // 确保 URL 只拼接一次
    const fixedUrl = url.startsWith('http') ? url : `${store.state.configure.HOST}${url}`
    const fixedPicUrl = pic.startsWith('http') ? pic : `${store.state.configure.HOST}${pic}`

    // 提交到 Vuex
    store.commit('song/setId', id)
    store.commit('song/setListIndex', index)
    store.commit('song/setUrl', fixedUrl) // 使用修复后的 URL
    store.commit('song/setPicUrl', fixedPicUrl) // 使用修复后的图片 URL
    store.commit('song/setTitle', replaceFName(name))
    store.commit('song/setArtist', replaceLName(name))
    store.commit('song/setLyric', parseLyric(lyric))

    // 检查用户是否已登录，并获取收藏状态
    const loginIn = store.getters['configure/loginIn']
    const userId = store.getters['user/userId']
    if (loginIn) {
      store.commit('configure/setIsActive', false)
      try {
        const res = await getCollectionOfUser(userId)
        for (const item of res.data) {
          if (item.songId === id) {
            store.commit('configure/setIsActive', true)
            break
          }
        }
      } catch (error) {
        console.error(error)
      }
    }
  }

  return { toplay, notify }
}


// 搜索歌曲功能
export function useSearch () {
  const store = useStore()
  const { notify } = useNotify()

  async function getSong (keywords: string | undefined) {
    if (!keywords) {
      store.commit('song/setListOfSongs', [])
      return
    }
    try {
      const res = await getSongOfSingerName(keywords)
      if (!res.data.length) {
        store.commit('song/setListOfSongs', [])
        notify('系统暂无该歌曲', 'warning')
      } else {
        store.commit('song/setListOfSongs', res.data)
      }
    } catch (error) {
      console.error(error)
    }
  }
  return { getSong }
}
