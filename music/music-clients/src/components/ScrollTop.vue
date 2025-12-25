<template>
  <div class="scroll-top" @click="returnTop">
    <div class="box-in"></div>
  </div>
</template>

<script setup>
function returnTop () {
  const start = document.documentElement.scrollTop || document.body.scrollTop
  const duration = 500
  const startTime = performance.now()

  function step (timestamp) {
    const elapsed = timestamp - startTime
    const progress = Math.min(elapsed / duration, 1)
    const ease = 1 - Math.pow(1 - progress, 3) // 缓动效果，三次方缓出

    const scrollTo = start * (1 - ease)
    document.documentElement.scrollTop = document.body.scrollTop = scrollTo

    if (progress < 1) {
      requestAnimationFrame(step)
    }
  }
  requestAnimationFrame(step)
}
</script>

<style scoped lang="css">
@import "@/assets/css/scroll-top.css";
</style>
