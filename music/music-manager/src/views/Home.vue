<template>
  <Header></Header>
  <Aside></Aside>
  <div class="content-box" :class="{ 'content-collapse': collapse }">
    <router-view></router-view>
  </div>
  <Audio></Audio>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import Header from "@/components/layouts/Header.vue";
import Audio from "@/components/layouts/Audio.vue";
import Aside from "@/components/layouts/Aside.vue";
import emitter from "@/utils/index";

const collapse = ref(false);
emitter.on("collapse", (msg) => {
  collapse.value = msg as boolean;
});
</script>

<style scoped>
.content-box {
  position: absolute;
  left: 150px;
  right: 0;
  top: 60px;
  bottom: 0;
  overflow-y: scroll;
  transition: left 0.3s ease-in-out;
  padding: 20px;
}

.content-collapse {
  left: 65px;
}
</style>
