<template>
  <div class="search-songs">
    <album-content :songList="listOfSongs" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useSearch } from '../../mixins'
import AlbumContent from '../AlbumContent.vue'
import { useRoute } from 'vue-router'

const store = useStore()
const route = useRoute()

// Vuex getter
const listOfSongs = computed(() => store.getters['song/getListOfSongs'])

// 从组合式函数里拿 getSong
const { getSong } = useSearch()

// 组件挂载时调用
onMounted(() => {
  const keywords = route.query.keywords
  if (typeof keywords === 'string') {
    getSong(keywords)
  } else {
    console.warn('keywords 无效：', keywords)
  }
})
</script>

<style scoped>
@import '@/assets/css/search-songs.css';
</style>

