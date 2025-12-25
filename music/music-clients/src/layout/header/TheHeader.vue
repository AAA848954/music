<template>
  <div class="the-header">
    <!--图标-->
    <div class="header-logo" @click="goHome">
      <svg class="icon" aria-hidden="true">
        <use xlink:href="#icon-erji"></use>
      </svg>
      <span>{{ musicName }}</span>
    </div>
    <ul class="navbar" ref="navbarRef">
      <li
        v-for="item in navMsgRef"
        :key="item.path"
        :class="{ active: item.name === activeName }"
        @click="goPage(String(item.path), item.name)"
      >
        {{ item.name }}
      </li>
      <li>
        <div class="header-search">
          <input
            type="text"
            placeholder="搜索音乐"
            v-model="keywords"
            @keyup.enter="goSearch"
          />
          <div class="search-btn" @click="goSearch">
            <svg class="icon" aria-hidden="true">
              <use xlink:href="#icon-sousuo"></use>
            </svg>
          </div>
        </div>
      </li>
      <li
        v-for="item in loginMsgRef"
        v-show="!loginIn"
        :key="item.name"
        :class="{ active: item.name === activeName }"
        @click="goPage(String(item.path), item.name)"
      >
        {{ item.name }}
      </li>
    </ul>
    <!--设置-->
    <div class="header-right" v-show="loginIn">
      <div id="user" ref="userRef">
        <img :src="attachImageUrl(avator)" alt="" />
      </div>
      <ul class="menu" ref="menuRef">
        <li v-for="(item, index) in menuListRef" :key="index" @click="goMenuList(item.path)">
          {{ item.name }}
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { navMsg, loginMsg, menuList } from '@/assets/data/header'

// 直接导入纯函数
import { attachImageUrl, useNotify } from '@/mixins'

const { notify } = useNotify()

const store = useStore()
const router = useRouter()

// 响应式变量
const musicName = ref('Delta-music')
const navMsgRef = ref(navMsg)
const loginMsgRef = ref(loginMsg)
const menuListRef = ref(menuList)
const keywords = ref('')

// 从 Vuex 读取
const activeName = computed(() => store.getters['configure/activeName'])
const avator = computed(() => store.getters['user/avator'])
const loginIn = computed(() => store.getters['configure/loginIn'])

// DOM refs
const userRef = ref<HTMLElement | null>(null)
const menuRef = ref<HTMLElement | null>(null)
const navbarRef = ref<HTMLElement | null>(null)

// 显示菜单函数
function showMenu () {
  menuRef.value?.classList.add('show')
}

// 隐藏菜单函数
function hideMenu () {
  menuRef.value?.classList.remove('show')
}

// 点击事件处理
function onUserClick (event: Event) {
  event.stopPropagation()
  showMenu()
}

function onMenuClick (event: Event) {
  event.stopPropagation()
}

function onDocumentClick () {
  hideMenu()
}

// 生命周期绑定事件
onMounted(() => {
  userRef.value?.addEventListener('click', onUserClick)
  menuRef.value?.addEventListener('click', onMenuClick)
  document.addEventListener('click', onDocumentClick)
})

onBeforeUnmount(() => {
  userRef.value?.removeEventListener('click', onUserClick)
  menuRef.value?.removeEventListener('click', onMenuClick)
  document.removeEventListener('click', onDocumentClick)
})

// 路由跳转方法
function goHome () {
  router.push({ path: '/' })
}

function goPage (path: string, value: string) {
  store.commit('configure/setActiveName', value)
  console.log('goPage loginIn:', loginIn.value, 'path:', path)
  if (!loginIn.value && path === '/my-music') {
    notify('请先登录', 'warning')
  } else {
    router.push({ path })
  }
}

// 这里 path 可以是 string 或 number，统一转成字符串处理
function goMenuList (path: string | number) {
  if (path === 0) {
    store.commit('configure/setIsActive', false)
  }
  hideMenu()
  if (path) {
    router.push({ path: path.toString() })
  } else {
    store.commit('configure/setLoginIn', false)
    router.go(0)
  }
}

function goSearch () {
  store.commit('configure/setSearchword', keywords.value)
  router.push({ path: '/search', query: { keywords: keywords.value } })
}
</script>

<style lang="css" scoped>
@import '@/assets/css/the-header.css';
</style>
