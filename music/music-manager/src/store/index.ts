import { createStore } from 'vuex'

export default createStore({
  state: {
    isPlay: false,
    url: '',
    id: '',
    breadcrumbList: [],
    user: null
  },
  getters: {
    isPlay: state => state.isPlay,
    url: state => state.url,
    id: state => state.id,
    breadcrumbList: state => state.breadcrumbList,
    isLoggedIn: state => !!state.user
  },
  mutations: {
    setIsPlay: (state, isPlay) => { state.isPlay = isPlay },
    setUrl: (state, url) => { state.url = url },
    setId: (state, id) => { state.id = id },
    setBreadcrumbList: (state, breadcrumbList)=> { state.breadcrumbList = breadcrumbList },
    setUser: (state, user) => { state.user = user },
    clearUser: (state) => { state.user = null }
  }
})
