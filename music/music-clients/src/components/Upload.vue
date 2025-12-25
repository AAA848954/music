<template>
  <div class="upload">
    <p class="title">修改头像</p>
    <hr />
    <div class="section">
      <el-upload
          drag
          :action="uploadUrl"
          :show-file-list="false"
          @success="handleAvatarSuccess"
          :before-upload="beforeAvatarUpload"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">
          将文件拖到此处，或<em>修改头像</em>
        </div>
        <template v-slot:tip>
          <div class="el-upload__tip">只能上传jpg/png文件，且不超过10M</div>
        </template>
      </el-upload>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useStore } from 'vuex'
import { useNotify } from '../mixins'

const { notify } = useNotify()

const store = useStore()
const userId = computed(() => store.getters['user/userId'])
const imageUrl = ref('')

imageUrl.value = store.state.configure.HOST + store.state.user.avator

const uploadUrl = computed(() => {
  return `${store.state.configure.HOST}/user/avatar/update?id=${userId.value}`
})

function handleAvatarSuccess (res, file) {
  if (res.code === 1) {
    const host = store.state.configure.HOST
    const newAvatar = res.data
    imageUrl.value = host + newAvatar
    store.commit('user/setAvator', newAvatar)
    notify('修改成功', 'success')
  } else {
    notify('修改失败', 'error')
  }
}

function beforeAvatarUpload (file) {
  const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isJPG) {
    notify('上传头像图片只能是 JPG/PNG 格式!', 'error')
  }
  if (!isLt10M) {
    notify('上传头像图片大小不能超过 10MB!', 'error')
  }
  return isJPG && isLt10M
}
</script>

<style scoped lang="css">
@import '@/assets/css/upload.css';
</style>
