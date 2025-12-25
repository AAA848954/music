import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import store from '@/store'

const routes: Array<RouteRecordRaw> = [
  {
    path: '/Home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '/Info',
        name: 'Info',
        component: () => import('@/views/InfoPage.vue'),
      },
      {
        path: '/song',
        name: 'Song',
        component: () => import('@/views/SongPage.vue'),
      },
      {
        path: '/singer',
        name: 'Singer',
        component: () => import('@/views/SingerPage.vue'),
      },
      {
        path: '/SongList',
        name: 'SongList',
        component: () => import('@/views/SongListPage.vue'),
      },
      {
        path: '/ListSong',
        name: 'ListSong',
        component: () => import('@/views/ListSongPage.vue'),
      },
      {
        path: '/Comment',
        name: 'Comment',
        component: () => import('@/views/CommentPage.vue'),
      },
      {
        path: '/Consumer',
        name: 'Consumer',
        component: () => import('@/views/ConsumerPage.vue'),
      },
      {
        path: '/Collect',
        name: 'Collect',
        component: () => import('@/views/CollectPage.vue'),
      }
    ]
  },
  {
    path: '/',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  }
]

const router = createRouter({
  history: createWebHistory("/"),
  routes
})

// 全局前置守卫：检查登录状态
router.beforeEach((to, from, next) => {
  console.log('[路由守卫] 导航拦截:', from.path, '→', to.path)
  const isLoggedIn = store.getters.isLoggedIn
  // 需要登录的页面
  if (to.meta.requiresAuth) {
    if (!isLoggedIn) {
      console.log('[路由守卫] 未登录，重定向到登录页')
      next({
        name: 'Login',
        query: { redirect: to.fullPath }
      })
    } else {
      console.log('[路由守卫] 已登录，允许访问')
      next()
    }
  }
  // 登录页访问控制
  else if (to.name === 'Login') {
    if (isLoggedIn) {
      console.log('[路由守卫] 已登录，重定向到主页')
      next({ name: 'Info' })
    } else {
      next()
    }
  }
  // 其他页面直接访问
  else {
    console.log('[路由守卫] 公共页面，允许访问')
    next()
  }
})


export default router
