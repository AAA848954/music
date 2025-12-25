<template>
  <div class="song-audio">
    <audio
      :src="url"
      controls
      ref="player"
      preload="true"
      @timeupdate="timeupdate"
      @ended="ended"
      @canplay="startPlay"
    ></audio>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useStore } from 'vuex'

const store = useStore()
const player = ref(null)

const url = computed(() => store.getters['song/getUrl'])
const isPlay = computed(() => store.getters['song/isPlay'])
const volume = computed(() => store.getters['song/getVolume'])
const changeTime = computed(() => store.getters['song/getChangeTime'])
const autoNext = computed(() => store.getters['song/getAutoNext'])

// 音频准备好后自动播放
function startPlay () {
  if (!player.value) return
  store.commit('song/setDuration', player.value.duration)
}

// 更新时间
function timeupdate () {
  if (!player.value) return
  store.commit('song/setCurTime', player.value.currentTime)
}

// 播放结束自动下一首
function ended () {
  store.commit('song/setCurTime', 0)
  store.commit('song/setAutoNext', !autoNext.value)
}

// 音量
watch(volume, (val) => {
  if (player.value) player.value.volume = val
})

// 进度跳转
watch(changeTime, (val) => {
  if (player.value && val != null) {
    player.value.currentTime = val
  }
})

// 监听 isPlay，控制实际播放行为
watch(isPlay, async (val) => {
  if (!player.value) return
  try {
    if (val) {
      await player.value.play()
    } else {
      player.value.pause()
    }
  } catch (err) {
    store.commit('song/setIsPlay', false)
    console.warn('播放失败:', err)
  }
})

// 播放器真实事件 -> 写入 store，保证状态一致
onMounted(() => {
  player.value?.addEventListener('play', () => {
    store.commit('song/setIsPlay', true)
  })
  player.value?.addEventListener('pause', () => {
    store.commit('song/setIsPlay', false)
  })

  if (player.value && volume.value != null) {
    player.value.volume = volume.value / 100
  }
})
</script>


<style lang="css" scoped>
@import "@/assets/css/song-audio.css";
</style>

