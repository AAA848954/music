<template>
  <div class="song-list">
    <ul class="song-list-header">
      <li
          v-for="(item, index) in songStyle"
          :key="index"
          :class="{ active: item.name === activeName }"
          @click="handleChangeView(item.name)"
      >
        {{ item.name }}
      </li>
    </ul>
    <div class="song-content">
      <ContentList :contentList="data" path="song-list-album" />
      <div class="pagination">
        <el-pagination
            @current-change="handleCurrentChange"
            background
            layout="total, prev, pager, next"
            :current-page="currentPage"
            :page-size="pageSize"
            :total="albumDatas.length"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import ContentList from '../components/ContentList.vue'
import { songStyle } from '../assets/data/songList'
import { getAllSongList, getSongListOfStyle } from '../api/index'

const songStyleRef = ref(songStyle)
const activeName = ref('全部歌单')
const pageSize = ref(15)
const currentPage = ref(1)
const albumDatas = ref<any[]>([])

// 计算当前页数据
const data = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = currentPage.value * pageSize.value
  return albumDatas.value.slice(start, end)
})

function handleCurrentChange (val: number) {
  currentPage.value = val
}

async function handleChangeView (name: string) {
  activeName.value = name
  albumDatas.value = []
  currentPage.value = 1

  if (name === '全部歌单') {
    await getSongList()
  } else {
    await fetchSongListOfStyle(name)
  }
}

async function getSongList () {
  try {
    const res = await getAllSongList()
    albumDatas.value = res.data
    currentPage.value = 1
  } catch (err) {
    console.error(err)
  }
}

async function fetchSongListOfStyle (style: string) {
  try {
    const res = await getSongListOfStyle(style) // 调用导入的api函数
    albumDatas.value = res.data
    currentPage.value = 1
  } catch (err) {
    console.error(err)
  }
}


onMounted(() => {
  handleChangeView('全部歌单')
})
</script>

<style scoped>
@import '../assets/css/song-list.css';
</style>

