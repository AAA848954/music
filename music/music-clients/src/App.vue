<template>
  <div id="app">
    <song-audio/>
    <the-header/>
    <the-aside></the-aside>
    <router-view class="music-content"/>
    <play-bar/>
    <scroll-top/>
    <the-footer/>
    <RmiDemo />
  </div>
</template>

<script>
import ScrollTop from './components/ScrollTop.vue'
import SongAudio from './components/SongAudio.vue'
import TheHeader from './layout/header/TheHeader.vue'
import TheFooter from './layout/footer/TheFooter.vue'
import PlayBar from './components/PlayBar.vue'
import TheAside from './components/TheAside.vue'
import RmiDemo from '@/components/RmiDemo.vue'

export default {
  name: 'App',
  components: {
    RmiDemo,
    ScrollTop,
    SongAudio,
    TheHeader,
    TheFooter,
    TheAside,
    PlayBar
  }
}
</script>

<style lang="css" scoped>
@import './assets/css/app.css';
</style>
