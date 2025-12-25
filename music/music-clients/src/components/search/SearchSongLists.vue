<template>
  <div class="search-song-Lists">
    <content-list :contentList="albumDatas" path="song-list-album" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import ContentList from '../ContentList.vue'
import { getSongListOfLikeTitle } from '../../api/index'

// 命名导入 useNotify
import { useNotify } from '../../mixins'

const albumDatas = ref<any[]>([])
const route = useRoute()

// 调用 useNotify 得到 notify
const { notify } = useNotify()

async function getSearchList () {
  const keywords = route.query.keywords
  console.log('关键词是：', keywords)
  if (!keywords || typeof keywords !== 'string') return

  try {
    const res = await getSongListOfLikeTitle(keywords)
    console.log('搜索结果返回：', res.data)
    if (!res.data.length) {
      notify('暂无该歌曲内容', 'warning')
    } else {
      albumDatas.value = res.data
    }
  } catch (error) {
    console.error(error)
    notify('获取歌曲失败', 'error')
  }
}

onMounted(() => {
  console.log('搜索页面挂载了！')
  getSearchList()
})
</script>


<style scoped>
@import '@/assets/css/search-song-Lists.css';
</style>


