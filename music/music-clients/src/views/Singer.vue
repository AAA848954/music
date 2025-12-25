<template>
  <div class="singer">
    <ul class="singer-header">
      <li
          v-for="(item, index) in singerStyle"
          :key="index"
          :class="{ active: item.name === activeName }"
          @click="handleChangeView(item)"
      >
        {{ item.name }}
      </li>
    </ul>
    <ContentList :contentList="data" path="singer-album" />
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
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import ContentList from '../components/ContentList.vue'
import { singerStyle } from '../assets/data/singer'
import type { SingerStyleItem } from '../assets/data/singer'
import { getAllSinger, getSingerOfSex } from '../api/index'

const singerStyleRef = ref(singerStyle)
const activeName = ref('全部歌手')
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

function handleChangeView (item: SingerStyleItem) {
  activeName.value = item.name
  albumDatas.value = []
  currentPage.value = 1

  if (item.name === '全部歌手') {
    getAllSingerList()
  } else {
    getSingerBySex(Number(item.type))
  }
}

async function getAllSingerList () {
  try {
    const res = await getAllSinger()
    albumDatas.value = res.data
    currentPage.value = 1
  } catch (err) {
    console.error(err)
  }
}

async function getSingerBySex (sex: number) {
  try {
    const res = await getSingerOfSex(sex)
    albumDatas.value = res.data
    currentPage.value = 1
  } catch (err) {
    console.error(err)
  }
}

onMounted(() => {
  getAllSingerList()
})
</script>

<style scoped>
@import '../assets/css/singer.css';
</style>

