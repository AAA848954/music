<template>
  <div class="home">
    <!-- 轮播图 -->
    <Swiper :swiperList="swiperList" />

    <!-- 热门歌单 -->
    <div class="section">
      <div class="section-title">歌单</div>
      <ContentList :contentList="songList" path="song-list-album" />
    </div>

    <!-- 热门歌手 -->
    <div class="section">
      <div class="section-title">歌手</div>
      <ContentList :contentList="singerList" path="singer-album" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { swiperList as localSwiperList } from '@/assets/data/swiper'
import Swiper from '@/components/Swiper.vue'
import ContentList from '@/components/ContentList.vue'
import { getSongList, getAllSinger } from '@/api'

const store = useStore()
const userId = store.getters['user/userId']

const swiperList = ref(localSwiperList)
const songList = ref<any[]>([])
const singerList = ref<any[]>([])

const fetchSongList = async (userId: number) => {
  try {
    const res = await getSongList(userId)
    songList.value = res.data.sort().slice(0, 10)
    console.log('歌单加载成功：', res)
  } catch (err) {
    console.error('获取歌单失败：', err)
  }
}

const fetchSingerList = async () => {
  try {
    const res = await getAllSinger()
    singerList.value = res.data.sort().slice(0, 10)
    console.log('歌手加载成功：', res)
  } catch (err) {
    console.error('获取歌手失败：', err)
  }
}

onMounted(() => {
  const userId = store.getters['user/userId'] // 此时再取值
  fetchSongList(userId)
  fetchSingerList()
})
</script>

<style scoped>
@import "@/assets/css/home.css";
</style>
