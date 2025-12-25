<template>
  <div class="search">
    <nav class="searchList-nav">
      <span
        :class="{ isActive: toggle === 'Songs' }"
        @click="handleChangeView('Songs')"
      >歌曲</span>
      <span
        :class="{ isActive: toggle === 'SongLists' }"
        @click="handleChangeView('SongLists')"
      >歌单</span>
    </nav>
    <component :is="currentView" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { getSongOfSingerName } from '../api/index'
import { ElNotification } from 'element-plus'

// ✅ 引入你定义的两个组件
import SearchSongs from '@/components/search/SearchSongs.vue'
import SearchSongLists from '@/components/search/SearchSongLists.vue'

// --- Vuex
const store = useStore()

// --- 当前选中的标签
const toggle = ref<'Songs' | 'SongLists'>('Songs')

// ✅ 当前组件（注意，不是字符串，而是组件对象）
const currentView = ref<any>(SearchSongs)

// --- 搜索关键字
const searchword = computed(() => store.getters['configure/searchword'])

// --- 公共 notify 方法
function notify (title: string, type: 'success' | 'warning' | 'error') {
  ElNotification({
    title,
    type
  })
}

// --- 获取歌曲
async function getSong () {
  console.log('getSong 执行，关键词:', searchword.value)
  if (!searchword.value) {
    store.commit('song/setListOfSongs', [])
    return
  }
  try {
    const res = await getSongOfSingerName(searchword.value)
    console.log('接口返回:', res)
    if (!res.data.length) {
      store.commit('song/setListOfSongs', [])
      notify('系统暂无该歌曲', 'warning')
    } else {
      store.commit('song/setListOfSongs', res.data)
    }
  } catch (err) {
    console.error('请求失败:', err)
  }
}

// --- 监听关键词变化
watch(searchword, (newVal, oldVal) => {
  console.log('watch 搜索关键字变化:', oldVal, '=>', newVal)
  getSong()
})

// ✅ 修改：点击歌曲标签时触发搜索
function handleChangeView (component: 'Songs' | 'SongLists') {
  currentView.value = component === 'Songs' ? SearchSongs : SearchSongLists
  toggle.value = component

  // 当切换到歌曲标签时，手动触发搜索
  if (component === 'Songs') {
    getSong()
  }
}

// ✅ 确保组件加载时执行一次搜索
onMounted(() => {
  getSong()
})
</script>

<style scoped>
@import '../assets/css/search.css';
</style>
