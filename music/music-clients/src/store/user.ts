import { Module } from 'vuex'

// 定义模块内部 state 的类型
interface UserState {
  userId: number
  username: string
  avator: string
}

const user: Module<UserState, any> = {
  namespaced: true,
  state: (): UserState => ({
    userId: 0, // 初始为 0 表示未登录
    username: '',
    avator: ''
  }),

  getters: {
    userId: (state): number => {
      if (state.userId && state.userId !== 0) return state.userId
      return parseInt(localStorage.getItem('userId') || '0')
    },
    username: (state): string => {
      if (state.username) return state.username
      return localStorage.getItem('username') || ''
    },
    avator: (state): string => {
      if (state.avator) return state.avator
      return localStorage.getItem('avator') || ''
    }
  },

  mutations: {
    setUserId (state: UserState, userId: number) {
      state.userId = userId
      localStorage.setItem('userId', userId.toString())
    },
    setUsername (state: UserState, username: string) {
      state.username = username
      localStorage.setItem('username', username)
    },
    setAvator (state: UserState, avator: string) {
      state.avator = avator
      localStorage.setItem('avator', avator)
    }
  },

  actions: {}
}

export default user


