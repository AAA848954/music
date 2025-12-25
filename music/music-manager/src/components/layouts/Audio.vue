<template>
  <audio
      controls
      preload="auto"
      :ref="player" :src="attachImageUrl(url)"
      @canplay="startPlay"
      @ended="ended">
  </audio>
</template>

<script lang="ts">
import { defineComponent, getCurrentInstance, computed, watch, ref } from "vue";
import { useStore } from "vuex";
import { HttpManager } from "@/api";

export default defineComponent({
  setup() {
    const { proxy } = getCurrentInstance();
    const store = useStore();
    const divRef = ref<HTMLAudioElement>();
    const player = (el:any) => {
      divRef.value = el;
    };

    const url = computed(() => store.getters.url); // 音乐链接
    const isPlay = computed(() => store.getters.isPlay); // 播放状态
    // 监听播放还是暂停
    watch(isPlay, () => {
      togglePlay();
    });

    // 开始/暂停
    function togglePlay() {
      isPlay.value ? divRef.value.play() : divRef.value.pause();
    }

    function startPlay() {
      divRef.value.play();
    }
    // 音乐播放结束时触发
    function ended() {
      proxy.$store.commit("setIsPlay", false);
    }
    return {
      url,
      isPlay,
      player,
      startPlay,
      ended,
      attachImageUrl: HttpManager.attachImageUrl,
    };
  },
});
</script>

<style>

audio {
   position: fixed; /* 固定在页面底部 */
   bottom: 0;
   left: 0;
   width: 100%; /* 占满宽度 */
   z-index: 9999; /* 避免被其他元素遮挡 */
   background: #f5f5f5;
   padding: 8px 0;
 }
</style>
<!--audio {-->
<!--display: none;-->
<!--}-->
