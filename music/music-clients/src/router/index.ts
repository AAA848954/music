import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [

  {
    path: '/login-in',
    name: 'login-in',
    component: () => import('@/views/LoginIn.vue')
  },
  {
    path: '/sign-up',
    name: 'sign-up',
    component: () => import('@/views/Signup.vue')
  },
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/song-list',
    name: 'song-list',
    component: () => import('@/views/SongList.vue')
  },
  {
    path: '/my-music',
    name: 'my-music',
    component: () => import('@/views/MyMusic.vue')
  },
  {
    path: '/song-list-album/:id',
    name: 'song-list-album',
    component: () => import('@/views/SongListAlbum.vue')
  },
  {
    path: '/singer',
    name: 'singer',
    component: () => import('@/views/Singer.vue')
  },
  {
    path: '/singer-album/:id',
    name: 'singer-album',
    component: () => import('@/views/SingerAlbum.vue')
  },
  {
    path: '/search',
    name: 'search',
    component: () => import('@/views/Search.vue')
  },
  {
    path: '/setting',
    name: 'setting',
    component: () => import('@/views/Setting.vue')
  },
  {
    path: '/404',
    component: () => import('@/views/404.vue')
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }

]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior () {
    return { left: 0, top: 0 }
  }
})

export default router
