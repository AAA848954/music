<template>
  <div class="the-footer">
    <p v-for="(item, index) in footerList" :key="index">
      {{ item }}
    </p>
  </div>
</template>

<script setup lang="ts">
const footerList = [
  '关于 | 帮助 | 条款 | 反馈',
  'Copyright © 2025 Delta-Force'
]
</script>

<style scoped>
@import "@/assets/css/the-footer.css";
</style>
