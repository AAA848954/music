import { createStore } from 'vuex'
import user from './user'
import configure from './configure'
import song from './song'

export default createStore({
  modules: {
    user,
    configure,
    song
  }
})
