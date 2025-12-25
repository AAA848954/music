import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createStore } from 'vuex'
import ElementPlus from 'element-plus'

import store from './store'

import 'element-plus/dist/index.css'
import './assets/css/index.css'

// iconfont
import '@/assets/icons/iconfont.js'
import '@/assets/icons/iconfont1.js'
import '@/assets/icons/iconfont2.js'
import '@/assets/icons/iconfont3.js'

const app = createApp(App)

app.use(store)
app.use(ElementPlus)
app.use(router)

app.mount('#app')

