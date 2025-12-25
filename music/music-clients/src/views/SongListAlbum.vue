<template>
  <div class="song-list-album">
    <div class="album-slide">
      <div class="album-img">
        <img :src="attachImageUrl(singers.pic)" alt="" />
      </div>
      <div class="album-info">
        <h2>简介：</h2>
        <span>{{ singers.introduction }}</span>
      </div>
    </div>
    <div class="album-content">
      <div class="album-title">
        <p>{{ singers.title }}</p>
      </div>
      <!--评分-->
      <div class="album-score">
        <div>
          <h3>歌单评分：</h3>
          <div>
            <el-rate v-model="value5" disabled></el-rate>
          </div>
        </div>
        <span>{{ value5 * 2 }}</span>
        <div>
          <h3>评价：</h3>
          <div @click="pushValue">
            <el-rate v-model="value3" show-text allow-half></el-rate>
          </div>
        </div>
      </div>
      <!--歌曲-->
      <div class="songs-body">
        <AlbumContent :songList="listOfSongs">
          <template #title>歌单</template>
        </AlbumContent>
        <Comment v-if="songListId" :playId="Number(songListId)" :type="1" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import AlbumContent from '../components/AlbumContent.vue'
import Comment from '../components/Comment.vue'
import { getRankOfSongListId, setRank, getSongOfId, getListSongOfSongId } from '../api/index'
import { attachImageUrl, useNotify } from '../mixins'

const store = useStore()
const { notify } = useNotify()

const value3 = ref(0)
const value5 = ref(0)
const songLists = ref([])
const singers = ref({})
const songListId = ref('')

const tempList = computed(() => store.getters['song/getTempList'])
const loginIn = computed(() => store.getters['configure/loginIn'])
const listOfSongs = computed(() => store.getters['song/getListOfSongs'])
const userId = store.getters['user/userId']
async function getSongId () {
  try {
    // 获取歌单下所有歌曲的 ID
    const res = await getListSongOfSongId(songListId.value)

    // 使用 Promise.all 确保所有请求完成
    const promises = res.data.map(item =>
      getSongOfId(item.songId).then(res => res.data[0]) // 获取每首歌的详情
    )

    // 等待所有请求完成
    const songDetails = await Promise.all(promises)

    // 将每首歌的信息（包括完整 URL 和封面）添加到 songLists
    songLists.value = songDetails.map(song => ({
      ...song,
      url: song.url?.startsWith('http') ? song.url : store.state.configure.HOST + song.url,
      pic: song.pic?.startsWith('http') ? song.pic : store.state.configure.HOST + song.pic
    }))

    // 提交歌曲列表到 store
    store.commit('song/setListOfSongs', songLists.value)
  } catch (error) {
    console.error('获取歌单歌曲失败:', error)
  }
}

function getRank (id) {
  getRankOfSongListId(id)
    .then(res => {
      value5.value = res.data / 2
    })
    .catch(console.log)
}

function pushValue () {
  if (loginIn.value) {
    const params = new URLSearchParams()
    params.append('songListId', songListId.value)
    params.append('consumerId', userId)
    params.append('score', (value3.value * 2).toString())

    setRank(params)
      .then(res => {
        if (res.code === 1) {
          getRank(songListId.value)
          notify('评分成功', 'success')
        } else {
          notify('评分失败', 'error')
        }
      })
      .catch(console.log)
  } else {
    value3.value = 0
    notify('请先登录', 'warning')
  }
}

onMounted(() => {
  songListId.value = tempList.value.id
  singers.value = tempList.value
  getSongId()
  getRank(songListId.value)
})
</script>

<style scoped>
@import '../assets/css/song-list-album.css';
</style>


