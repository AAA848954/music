<template>
  <div class="content">
    <h1 class="title">
      <slot name="title"></slot>
    </h1>
    <hr />
    <ul>
      <li class="list-title">
        <div class="song-item">
          <span class="item-index"></span>
          <span class="item-title">歌曲名</span>
          <span class="item-name">艺人</span>
          <span class="item-intro">专辑</span>
        </div>
      </li>
      <li class="list-content" v-for="(item, index) in songList" :key="index">
        <div
          class="song-item"
          :class="{ 'is-play': id === item.id }"
          @click="toplay(item.id, item.url, item.pic, index, item.name, item.lyric); $event.stopPropagation()"
        >
          <span class="item-index">
            <span v-if="id !== item.id">{{ index + 1 }}</span>
            <svg v-else class="icon" aria-hidden="true">
              <use xlink:href="#icon-yinliang"></use>
            </svg>
          </span>
          <span class="item-title">{{ replaceFName(item.name) }}</span>
          <span class="item-name">{{ replaceLName(item.name) }}</span>
          <span class="item-intro">{{ item.introduction }}</span>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { usePlay, replaceFName, replaceLName } from '../mixins'

const props = defineProps({
  songList: Array
})

const store = useStore()
const id = computed(() => store.getters['song/getId'])
const { toplay } = usePlay()

</script>

<style scoped lang="css">
@import '@/assets/css/album-content.css';
</style>
