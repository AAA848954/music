import { Module } from 'vuex'

// State 类型定义
export interface ConfigureState {
  HOST: string
  loginIn: boolean
  searchword: string
  showAside: boolean
  activeName: string
  index: number
  isActive: boolean
}

const configure: Module<ConfigureState, any> = {
  namespaced: true,
  state: {
    HOST: 'http://localhost:8888',
    loginIn: false,
    searchword: '',
    showAside: false,
    activeName: '',
    index: 0,
    isActive: false
  },
  getters: {

    host: (state) => state.HOST,

    isActive (state): boolean {
      let isActive = state.isActive
      if (!isActive) {
        const item = window.sessionStorage.getItem('isActive')
        isActive = item ? JSON.parse(item) : false
      }
      return isActive
    },
    loginIn (state): boolean {
      let loginIn = state.loginIn
      if (!loginIn) {
        const item = window.sessionStorage.getItem('loginIn')
        loginIn = item ? JSON.parse(item) : false
      }
      return loginIn
    },
    activeName (state): string {
      let activeName = state.activeName
      if (!activeName) {
        const item = window.sessionStorage.getItem('activeName')
        activeName = item ? JSON.parse(item) : ''
      }
      return activeName
    },
    showAside (state): boolean {
      let showAside = state.showAside
      if (!showAside) {
        const item = window.sessionStorage.getItem('showAside')
        showAside = item ? JSON.parse(item) : false
      }
      return showAside
    },
    index (state): number {
      let index = state.index
      if (!index) {
        const item = window.sessionStorage.getItem('index')
        index = item ? JSON.parse(item) : 0
      }
      return index
    },
    searchword (state): string {
      return state.searchword
    }
  },
  mutations: {
    setIsActive (state, isActive: boolean) {
      state.isActive = isActive
      window.sessionStorage.setItem('isActive', JSON.stringify(isActive))
    },
    setLoginIn (state, loginIn: boolean) {
      state.loginIn = loginIn
      window.sessionStorage.setItem('loginIn', JSON.stringify(loginIn))
    },
    setActiveName (state, activeName: string) {
      state.activeName = activeName
      window.sessionStorage.setItem('activeName', JSON.stringify(activeName))
    },
    setShowAside (state, showAside: boolean) {
      state.showAside = showAside
      window.sessionStorage.setItem('showAside', JSON.stringify(showAside))
    },
    setIndex (state, index: number) {
      state.index = index
      window.sessionStorage.setItem('index', JSON.stringify(index))
    },
    setSearchword (state, searchword: string) {
      state.searchword = searchword
    }
  },
  actions: {}
}

export default configure


