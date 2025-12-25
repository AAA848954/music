<template>
  <div class="play-bar-toggle" @click="toggle = !toggle" :class="{ turn: !toggle }">
    <svg class="icon" aria-hidden="true">
      <use xlink:href="#icon-jiantou-xia-cuxiantiao"></use>
    </svg>
  </div>
  <div class="play-bar" :class="{ show: !toggle }">
    <div class="kongjian">
      <!-- 上一首 -->
      <div class="item" @click="prev">
        <svg class="icon" aria-hidden="true">
          <use xlink:href="#icon-ziyuanldpi"></use>
        </svg>
      </div>
      <!-- 播放按钮片段 -->
      <div class="item" @click="togglePlay">
        <svg class="icon" aria-hidden="true">
          <use :xlink:href="isPlay ? '#icon-zanting' : '#icon-bofang'" />
        </svg>
      </div>

      <!-- 下一首 -->
      <div class="item" @click="next">
        <svg class="icon" aria-hidden="true">
          <use xlink:href="#icon-ziyuanldpi1"></use>
        </svg>
      </div>

      <!-- 歌曲图片 -->
      <div class="item-img" @click="goPlayerPage">
        <img :src="picUrl" alt="" />
      </div>

      <!-- 播放进度 -->
      <div class="playing-speed">
        <div class="current-time">{{ nowTime }}</div>
        <div class="progress-box">
          <div class="item-song-title">
            <div>{{ title }}</div>
            <div>{{ artist }}</div>
          </div>
          <div ref="progress" class="progress" @mousemove="mousemove">
            <div ref="bg" class="bg" @click="updatemove">
              <div ref="curProgress" class="cur-progress" :style="{ width: curLength + '%' }"></div>
            </div>
            <div ref="idot" class="idot" :style="{ left: curLength + '%' }" @mousedown="mousedown" @mouseup="mouseup"></div>
          </div>
        </div>
        <div class="left-time">{{ songTime }}</div>
      </div>

      <!-- 音量 -->
      <div class="item icon-volume">
        <svg v-if="volume !== 0" class="icon" aria-hidden="true">
          <use xlink:href="#icon-yinliang1"></use>
        </svg>
        <svg v-else class="icon" aria-hidden="true">
          <use xlink:href="#icon-yinliangjingyinheix"></use>
        </svg>
        <el-slider class="volume" v-model="volume" :vertical="true" />
      </div>

      <!-- 收藏 -->
      <div class="item" @click="collection">
        <svg :class="{ active: isActive }" class="icon" aria-hidden="true">
          <use xlink:href="#icon-xihuan-shi"></use>
        </svg>
      </div>

      <!-- 下载 -->
      <div class="item" @click="download">
        <svg class="icon" aria-hidden="true">
          <use xlink:href="#icon-xiazai"></use>
        </svg>
      </div>

      <!-- 歌曲列表 -->
      <div class="item" @click="changeAside">
        <svg class="icon" aria-hidden="true">
          <use xlink:href="#icon-liebiao"></use>
        </svg>
      </div>
    </div>

    <!-- audio 播放器 -->
    <audio
      ref="player"
      :src="url"
      @canplay="onCanPlay"
      @loadedmetadata="onLoadedMetadata"
      @timeupdate="onTimeUpdate"
      @ended="onEnded"
      preload="auto"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { setCollection, download as downloadApi } from '../api/index'
import {
  useNotify,
  replaceFName,
  replaceLName,
  parseLyric
} from '../mixins'

const { notify } = useNotify()
const store = useStore()
const router = useRouter()

const tag = ref(false)
const nowTime = ref('00:00')
const songTime = ref('00:00')
const curLength = ref(0)
const progressLength = ref(0)
const mouseStartX = ref(0)
const toggle = ref(true)
const volume = ref(50)

const player = ref<HTMLAudioElement | null>(null)
const progress = ref<HTMLElement | null>(null)
const bg = ref<HTMLElement | null>(null)
const curProgress = ref<HTMLElement | null>(null)
const idot = ref<HTMLElement | null>(null)

const loginIn = computed(() => store.getters['configure/loginIn'])
const userId = computed(() => store.getters['user/userId'])
const isPlay = computed(() => store.getters['song/isPlay'])
const playButtonUrl = computed(() => store.getters['song/getPlayButtonUrl'])
const id = computed(() => store.getters['song/getId'])
const url = computed(() => store.getters['song/getUrl'])
const title = computed(() => store.getters['song/getTitle'])
const artist = computed(() => store.getters['song/getArtist'])
const picUrl = computed(() => store.getters['song/getPicUrl'])
const curTime = computed(() => store.getters['song/getCurTime'])
const duration = computed(() => store.getters['song/getDuration'])
const listOfSongs = computed(() => store.getters['song/getListOfSongs'])
const listIndex = computed(() => store.getters['song/getListIndex'])
const showAside = computed(() => store.getters['configure/showAside'])
const autoNext = computed(() => store.getters['song/getAutoNext'])
const isActive = computed(() => store.getters['configure/isActive'])

watch(isPlay, val => {
  store.commit('song/setPlayButtonUrl', val ? '#icon-zanting' : '#icon-bofang')
})

watch(volume, val => {
  store.commit('song/setVolume', val / 100)
  if (player.value) {
    player.value.volume = val / 100
  }
})

watch([curTime, duration], () => {
  nowTime.value = formatSeconds(curTime.value)
  songTime.value = formatSeconds(duration.value)
  curLength.value = duration.value ? (curTime.value / duration.value) * 100 : 0
})

watch(autoNext, () => next())

onMounted(() => {
  progressLength.value = progress.value?.getBoundingClientRect().width ?? 0
  const volumeIcon = document.querySelector('.icon-volume')
  const volumeSlider = document.querySelector('.volume')

  volumeIcon?.addEventListener('click', e => {
    volumeSlider?.classList.add('show-volume')
    e.stopPropagation()
  })
  volumeSlider?.addEventListener('click', e => e.stopPropagation())
  document.addEventListener('click', () => {
    volumeSlider?.classList.remove('show-volume')
  })
})

function formatSeconds (value: number) {
  let sec = Math.floor(value)
  const min = Math.floor(sec / 60)
  sec %= 60
  return `${min < 10 ? '0' + min : min}:${sec < 10 ? '0' + sec : sec}`
}

function mousedown (e: MouseEvent) {
  mouseStartX.value = e.clientX
  tag.value = true
}

function mouseup () {
  tag.value = false
  changeTime(curLength.value)
}

function mousemove (e: MouseEvent) {
  if (!duration.value || duration.value <= 0 || isNaN(duration.value)) return
  if (tag.value) {
    const movementX = e.clientX - mouseStartX.value
    const curLengthWidth = curProgress.value?.getBoundingClientRect().width ?? 0
    progressLength.value = progress.value?.getBoundingClientRect().width ?? 0
    let newPercent = ((curLengthWidth + movementX) / progressLength.value) * 100
    newPercent = Math.min(Math.max(newPercent, 0), 100)
    curLength.value = newPercent
    mouseStartX.value = e.clientX
    // 这里可以暂不调用 changeTime，改为 mouseup 里调用
  }
}

function onLoadedMetadata () {
  if (player.value && !isNaN(player.value.duration)) {
    console.log('loaded metadata duration:', player.value.duration)
    store.commit('song/setDuration', player.value.duration)
  } else {
    console.warn('duration is NaN or player not ready')
  }
}

function updatemove (e: MouseEvent) {
  if (tag.value) return
  const bgLeft = bg.value?.offsetLeft ?? 0
  progressLength.value = progress.value?.getBoundingClientRect().width ?? 0
  let newPercent = ((e.clientX - bgLeft) / progressLength.value) * 100
  newPercent = Math.min(Math.max(newPercent, 0), 100)
  curLength.value = newPercent
  changeTime(newPercent)
}

function changeTime (percent: number) {
  if (!duration.value || duration.value <= 0 || isNaN(duration.value)) {
    console.warn('无效的 duration，无法跳转时间:', duration.value)
    return
  }
  const newCurTime = duration.value * (percent * 0.01)
  if (player.value && !isNaN(newCurTime) && isFinite(newCurTime)) {
    player.value.currentTime = newCurTime
    store.commit('song/setCurTime', newCurTime)
  } else {
    console.warn('无效的 currentTime 值:', newCurTime)
  }
}

// function togglePlay () {
//   store.commit('song/setIsPlay', !isPlay.value)
// }

function togglePlay () {
  if (!player.value) return
  if (isPlay.value) {
    player.value.pause()
    store.commit('song/setIsPlay', false)
  } else {
    player.value.play()
    store.commit('song/setIsPlay', true)
  }
}

function onCanPlay () {
  if (isPlay.value) player.value?.play()
}
function onTimeUpdate () {
  store.commit('song/setCurTime', player.value?.currentTime || 0)
}
function onEnded () {
  store.commit('song/setAutoNext', true)
}

function prev () {
  if (listIndex.value !== -1 && listOfSongs.value.length > 1) {
    const newIndex = listIndex.value > 0 ? listIndex.value - 1 : listOfSongs.value.length - 1
    store.commit('song/setListIndex', newIndex)
    toPlay(listOfSongs.value[newIndex].url)
  }
}

function next () {
  if (listIndex.value !== -1 && listOfSongs.value.length > 1) {
    const newIndex = listIndex.value < listOfSongs.value.length - 1 ? listIndex.value + 1 : 0
    store.commit('song/setListIndex', newIndex)
    toPlay(listOfSongs.value[newIndex].url)
  }
}

// function toPlay (urlToPlay: string) {
//   console.log('toPlay:', urlToPlay)
//   if (urlToPlay && urlToPlay !== url.value) {
//     const song = listOfSongs.value[listIndex.value]
//     store.commit('song/setId', song.id)
//     store.commit('song/setUrl', urlToPlay)
//     store.commit('song/setPicUrl', song.pic)
//     store.commit('song/setTitle', replaceFName(song.name))
//     store.commit('song/setArtist', replaceLName(song.name))
//     store.commit('song/setLyric', parseLyric(song.lyric))
//     store.commit('song/setIsPlay', true)
//   }
// }
// 封装 URL 前缀补全工具函数
function completeUrl (path: string | undefined | null): string {
  if (!path) return '' // 处理空值情况

  const basePrefix = 'http://localhost:8888/'
  // 如果路径已包含完整前缀，则直接返回；否则补全前缀
  return path.startsWith(basePrefix)
    ? path
    : basePrefix + path.replace(/^\/+/, '') // 移除可能的前导斜杠，避免重复
}
function toPlay (urlToPlay: string) {
  console.log('原始 urlToPlay:', urlToPlay)

  // 补全播放地址前缀
  const fullUrl = completeUrl(urlToPlay)
  console.log('补全后的 url:', fullUrl)

  if (fullUrl && fullUrl !== url.value) {
    const song = listOfSongs.value[listIndex.value]
    // 补全图片地址前缀
    const fullPicUrl = completeUrl(song.pic)

    store.commit('song/setId', song.id)
    store.commit('song/setUrl', fullUrl)
    store.commit('song/setPicUrl', fullPicUrl) // 使用补全后的图片 URL
    store.commit('song/setTitle', replaceFName(song.name))
    store.commit('song/setArtist', replaceLName(song.name))
    store.commit('song/setLyric', parseLyric(song.lyric))
    store.commit('song/setIsPlay', true)
  }
}

function goPlayerPage () {
}

function collection () {
  if (!loginIn.value) {
    notify('请先登录', 'warning')
    return
  }
  const params = new URLSearchParams()
  params.append('userId', userId.value)
  params.append('type', '0')
  params.append('songId', id.value)
  setCollection(params)
    .then(res => {
      if (res.code === 1) {
        store.commit('configure/setIsActive', true)
        notify('收藏成功', 'success')
      } else if (res.code === 2) {
        notify('已收藏', 'warning')
      } else {
        notify('收藏失败', 'error')
      }
    })
    .catch(console.error)
}

function download () {
  downloadApi(url.value)
    .then(res => {
      const content = res.data
      const eleLink = document.createElement('a')
      eleLink.download = `${artist.value}-${title.value}.mp3`
      eleLink.style.display = 'none'
      const blob = new Blob([content])
      eleLink.href = URL.createObjectURL(blob)
      document.body.appendChild(eleLink)
      eleLink.click()
      document.body.removeChild(eleLink)
    })
    .catch(console.error)
}

function changeAside () {
  store.commit('configure/setShowAside', !showAside.value)
}
</script>


<style scoped lang="css">
@import "@/assets/css/play-bar.css";
</style>
