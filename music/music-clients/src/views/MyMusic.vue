<template>
  <div class="my-music">
    <div class="album-slide">
      <div class="album-img">
        <img :src="avatarUrl" alt="头像" />
      </div>
      <ul class="album-info">
        <li>昵称：{{ username }}</li>
        <li>性别：{{ userSex }}</li>
        <li>生日：{{ birth }}</li>
        <li>故乡：{{ location }}</li>
      </ul>
    </div>
    <div class="album-content">
      <div class="album-title">个性签名: {{ introduction }}</div>
      <div class="songs-body">
        <album-content :songList="collectList">
          <template #title>我的收藏</template>
        </album-content>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import AlbumContent from '../components/AlbumContent.vue'
import { getCollectionOfUser, getUserOfId, getSongOfId } from '../api/index'
import { attachBirth } from '@/mixins'

// ------ 状态 ------
const avatar = ref('')
const username = ref('')
const userSex = ref('')
const birth = ref('')
const location = ref('')
const introduction = ref('')
const collection = ref<{ songId: number }[]>([])
const collectList = ref<any[]>([])

// ------ Vuex ------
const store = useStore()
const userId = computed(() => store.getters['user/userId'])

// 计算头像地址（带默认处理）
const avatarUrl = computed(() => {
  const host = store.state.configure?.HOST || ''
  return avatar.value ? host + avatar.value : '../assets/img/user.jpg'
})

// ------ 性别文字转换 ------
function parseSex (sex: number) {
  return sex === 0 ? '女' : sex === 1 ? '男' : ''
}

// ------ 获取用户信息 ------
async function fetchUserInfo (id: number) {
  try {
    const res = await getUserOfId(id)
    if (res?.data[0]) {
      username.value = res.data[0].username
      userSex.value = parseSex(res.data[0].sex)
      birth.value = attachBirth(res.data[0].birth)
      introduction.value = res.data[0].introduction
      location.value = res.data[0].location
      avatar.value = res.data[0].avator
    }
  } catch (error) {
    console.error('获取用户信息失败：', error)
  }
}

// ------ 获取收藏列表及歌曲详情 ------
async function fetchCollection (id: number) {
  try {
    const res = await getCollectionOfUser(id)
    if (res) {
      collection.value = res.data
      collectList.value = []
      for (const item of collection.value) {
        await fetchSongDetail(item.songId)
      }
      store.commit('song/setListOfSongs', collectList.value)
    }
  } catch (error) {
    console.error('获取收藏失败：', error)
  }
}

// ------ 获取单首歌曲详情 ------
async function fetchSongDetail (id: number) {
  try {
    const res = await getSongOfId(id)
    if (res?.data[0]) {
      collectList.value.push(res.data[0])
    }
  } catch (error) {
    console.error('获取歌曲详情失败：', error)
  }
}

// ------ 生命周期 ------
onMounted(() => {
  if (userId.value) {
    fetchUserInfo(userId.value)
    fetchCollection(userId.value)
  }
})
</script>

<style scoped>
@import '../assets/css/my-music.css';
</style>

