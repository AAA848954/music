import { Module } from 'vuex'

export interface SongState {
  isPlay: boolean
  playButtonUrl: string
  id: number | null
  url: string
  duration: number
  curTime: number
  changeTime: number
  title: string
  artist: string
  picUrl: string
  autoNext: boolean
  lyric: any[]
  listOfSongs: any[]
  tempList: Record<string, any>
  listIndex: number | null
  volume: number
}

const song: Module<SongState, any> = {
  namespaced: true,
  state: {
    isPlay: false,
    playButtonUrl: '#icon-bofang',
    id: null,
    url: '',
    duration: 0,
    curTime: 0,
    changeTime: 0,
    title: '',
    artist: '',
    picUrl: '',
    autoNext: true,
    lyric: [],
    listOfSongs: [],
    tempList: {},
    listIndex: null,
    volume: 50
  },
  getters: {
    getPlayButtonUrl (state): string {
      return state.playButtonUrl || JSON.parse(sessionStorage.getItem('playButtonUrl') || '"#icon-bofang"')
    },
    getId (state): number | null {
      return state.id ?? JSON.parse(sessionStorage.getItem('id') || 'null')
    },
    getUrl (state): string {
      return state.url || JSON.parse(sessionStorage.getItem('url') || '""')
    },
    getDuration (state): number {
      return state.duration || JSON.parse(sessionStorage.getItem('duration') || '0')
    },
    getCurTime (state): number {
      return state.curTime || JSON.parse(sessionStorage.getItem('curTime') || '0')
    },
    getChangeTime (state): number {
      return state.changeTime || JSON.parse(sessionStorage.getItem('changeTime') || '0')
    },
    getTitle (state): string {
      return state.title || JSON.parse(sessionStorage.getItem('title') || '""')
    },
    getArtist (state): string {
      return state.artist || JSON.parse(sessionStorage.getItem('artist') || '""')
    },
    getPicUrl (state): string {
      return state.picUrl ?? JSON.parse(sessionStorage.getItem('picUrl') || '"http://localhost:8888/img/tubiao.jpg"')
    },
    getAutoNext (state): boolean {
      return state.autoNext ?? JSON.parse(sessionStorage.getItem('autoNext') || 'true')
    },
    getLyric (state): any[] {
      return state.lyric.length ? state.lyric : JSON.parse(sessionStorage.getItem('lyric') || '[]')
    },
    getTempList (state): Record<string, any> {
      return Object.keys(state.tempList).length ? state.tempList : JSON.parse(sessionStorage.getItem('tempList') || '{}')
    },
    getListOfSongs (state): any[] {
      return state.listOfSongs.length ? state.listOfSongs : JSON.parse(sessionStorage.getItem('listOfSongs') || '[]')
    },
    getListIndex (state): number | null {
      return state.listIndex ?? JSON.parse(sessionStorage.getItem('listIndex') || 'null')
    },
    getVolume (state): number {
      return state.volume ?? JSON.parse(sessionStorage.getItem('volume') || '50')
    },
    isPlay (state) {
      return state.isPlay
    }
  },
  mutations: {
    setIsPlay (state, val: boolean) {
      state.isPlay = val
      sessionStorage.setItem('isPlay', JSON.stringify(val))
    },
    setPlayButtonUrl (state, val: string) {
      state.playButtonUrl = val
      sessionStorage.setItem('playButtonUrl', JSON.stringify(val))
    },
    setId (state, val: number) {
      state.id = val
      sessionStorage.setItem('id', JSON.stringify(val))
    },
    setUrl (state, val: string) {
      state.url = val
      sessionStorage.setItem('url', JSON.stringify(val))
    },
    setDuration (state, val: number) {
      state.duration = val
      sessionStorage.setItem('duration', JSON.stringify(val))
    },
    setCurTime (state, val: number) {
      state.curTime = val
      sessionStorage.setItem('curTime', JSON.stringify(val))
    },
    setChangeTime (state, val: number) {
      state.changeTime = val
      sessionStorage.setItem('changeTime', JSON.stringify(val))
    },
    setTitle (state, val: string) {
      state.title = val
      sessionStorage.setItem('title', JSON.stringify(val))
    },
    setArtist (state, val: string) {
      state.artist = val
      sessionStorage.setItem('artist', JSON.stringify(val))
    },
    setPicUrl (state, val: string) {
      state.picUrl = val
      sessionStorage.setItem('picUrl', JSON.stringify(val))
    },
    setAutoNext (state, val: boolean) {
      state.autoNext = val
      sessionStorage.setItem('autoNext', JSON.stringify(val))
    },
    setLyric (state, val: any[]) {
      state.lyric = val
      sessionStorage.setItem('lyric', JSON.stringify(val))
    },
    setTempList (state, val: Record<string, any>) {
      state.tempList = val
      sessionStorage.setItem('tempList', JSON.stringify(val))
    },
    setListOfSongs (state, val: any[]) {
      state.listOfSongs = val
      sessionStorage.setItem('listOfSongs', JSON.stringify(val))
    },
    setListIndex (state, val: number) {
      state.listIndex = val
      sessionStorage.setItem('listIndex', JSON.stringify(val))
    },
    setVolume (state, val: number) {
      state.volume = val
      sessionStorage.setItem('volume', JSON.stringify(val))
    }
  },
  actions: {}
}

export default song

