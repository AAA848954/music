<template>
  <div class="content-list">
    <ul class="section-content">
      <li class="content-item" v-for="(item, index) in contentList" :key="index">
        <div class="kuo" @click="goAlbum(item)">
        <img class="item-img" :src="attachImageUrl(item.pic)" alt="" />
          <div class="mask">
          <svg class="icon" aria-hidden="true">
              <use xlink:href="#icon-bofang"></use>
            </svg>
          </div>
        </div>
        <p class="item-name">{{ item.name || item.title }}</p>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { attachImageUrl } from '../mixins'

const props = defineProps<{
  contentList: any[]
  path: string
}>()

const store = useStore()
const router = useRouter()

function goAlbum (item: any) {
  if (!item || !item.id) {
    console.warn('goAlbum: invalid item or missing id', item)
    return
  }
  if (!props.path) {
    console.warn('goAlbum: missing path prop')
    return
  }
  store.commit('song/setTempList', item)
  router.push({ path: `/${props.path}/${item.id}` })
}
</script>


<style scoped lang="css">
@import "@/assets/css/content-list.css";
</style>

