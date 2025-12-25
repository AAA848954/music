<template>
  <transition name="slide-fade">
    <div class="the-aside" v-if="showAside" @click.stop>
      <h2 class="title">播放列表</h2>
      <ul class="menus">
        <li
            v-for="(item, index) in listOfSongs"
            :class="{ 'is-play': id === item.id }"
            :key="index"
            @click="toplay(item.id, item.url, item.pic, index, item.name, item.lyric)"
        >
          {{ replaceFName(item.name) }}
        </li>
      </ul>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { computed, onMounted, onBeforeUnmount } from 'vue'
import { useStore } from 'vuex'
import { usePlay, replaceFName } from '../mixins'

// vuex
const store = useStore()
const id = computed(() => store.getters['song/getId'])
const listOfSongs = computed(() => store.getters['song/getListOfSongs'])
const showAside = computed(() => store.getters['configure/showAside'])

// 使用 usePlay 的逻辑
const { toplay } = usePlay()

// 文档点击
const onDocClick = () => {
  store.commit('configure/setShowAside', false)
}

onMounted(() => {
  document.addEventListener('click', onDocClick, true)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onDocClick, true)
})
</script>

<style scoped lang="css">
@import "@/assets/css/the-aside.css";
</style>
