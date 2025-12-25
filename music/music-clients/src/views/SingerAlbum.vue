<template>
  <div class="singer-album">
    <div class="album-slide">
      <div class="singer-img">
        <img v-if="singer && singer.pic" :src="attachImageUrl(singer.pic)" alt="">
      </div>
      <ul class="info" v-if="singer">
        <li v-if="singer.sex !== 2">性别：{{ attachSex(singer.sex) }}</li>
        <li>生日：{{ attachBirth(singer.birth) }}</li>
        <li>故乡：{{ singer.location }}</li>
      </ul>
    </div>
    <div class="album-content">
      <div class="intro" v-if="singer">
        <h2>{{ singer.name }}</h2>
        <span>{{ singer.introduction }}</span>
      </div>
      <div class="content">
        <album-content :songList="listOfSongs">
          <template #title>歌单</template>
        </album-content>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useStore } from 'vuex'

import AlbumContent from '../components/AlbumContent.vue'
import { getSongOfSingerId } from '../api/index'
import { attachImageUrl, attachBirth } from '../mixins'

const store = useStore()
const route = useRoute()

// 手动使用 computed 保持响应式
const tempList = computed(() => store.state.song.tempList)
const listOfSongs = computed(() => store.state.song.listOfSongs)

const singerId = ref(route.params.id as string)
const singer = ref<Record<string, any>>({})

onMounted(() => {
  if (tempList.value && Object.keys(tempList.value).length) {
    singer.value = tempList.value
  } else {
    const localTemp = sessionStorage.getItem('tempList')
    if (localTemp) {
      singer.value = JSON.parse(localTemp)
    }
  }
  getSongList()
})

function getSongList () {
  const id = Number(singerId.value) // 显式转换为数字
  getSongOfSingerId(id)
    .then((res) => {
      store.commit('song/setListOfSongs', res.data)
    })
    .catch((err) => {
      console.error('获取歌曲失败', err)
    })
}


function attachSex (value: number) {
  if (value === 0) return '女'
  if (value === 1) return '男'
  return ''
}
</script>



<style scoped>
@import '../assets/css/singer-album.css';
</style>


