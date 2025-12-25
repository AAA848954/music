<template>
  <div class="setting">
    <div class="leftCol">
      <div class="settingsMainHeader">设置</div>
      <ul class="setting-aside">
        <li
            v-for="(item, index) in settingList"
            :key="index"
            :class="{ activeColor: activeName === item.name }"
            @click="handleClick(item)"
        >
          {{ item.name }}
        </li>
      </ul>
    </div>
    <div class="contentCol">
      <component :is="componentSrc" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Info from '../components/Info.vue'
import Upload from '../components/Upload.vue'

const activeName = ref('个人信息')
const componentSrc = ref(Info)
const settingList = [
  { icon: '', name: '个人信息', path: Info },
  { icon: '', name: '修改头像', path: Upload }
]

function handleClick (item: { name: string; path: any }) {
  activeName.value = item.name
  componentSrc.value = item.path
}
</script>

<style scoped>
@import '../assets/css/setting.css';
</style>
