<template>
  <div>
    <div class="comment">
      <h2>
        <span>评论</span>
        <span class="part__tit_desc">共 {{ commentList.length }} 条评论</span>
      </h2>
      <div class="comment-msg">
        <el-input
          class="comment-input"
          type="textarea"
          placeholder="期待您的精彩评论..."
          :rows="2"
          v-model="textarea"
        />
      </div>
      <el-button type="primary" class="sub-btn" @click="postComment">发表评论</el-button>
    </div>
    <ul class="popular" v-for="(item, index) in commentList" :key="index">
      <li>
        <div class="popular-img">
          <img :src="attachImageUrl(userPic[index])" alt="" />
        </div>
        <div class="popular-msg">
          <ul>
            <li class="name">{{ userName[index] }}</li>
            <li class="content">{{ item.content }}</li>
            <li class="time">{{ item.createTime }}</li>
          </ul>
        </div>
        <div class="up" ref="up" @click="postUp(item.id, item.up, index)">
          <svg class="icon" aria-hidden="true">
            <use xlink:href="#icon-zan"></use>
          </svg>
          {{ item.up }}
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useStore } from 'vuex'
import { getUserOfId, setComment, setLike, getAllComment } from '../api/index'
import { attachImageUrl, useNotify } from '../mixins'

const props = defineProps({
  playId: Number,
  type: Number
})

const store = useStore()
const { notify } = useNotify()

const commentList = ref([])
const userPic = ref([])
const userName = ref([])
const textarea = ref('')

const loginIn = computed(() => store.getters['configure/loginIn'])
const userId = computed(() => store.getters['user/userId'])
const id = computed(() => store.getters['song/getId'])

function getUsers (id) {
  getUserOfId(id)
    .then(res => {
      userPic.value.push(res.data[0].avator)
      userName.value.push(res.data[0].username)
    })
    .catch(console.log)
}

function getComment () {
  userPic.value = []
  userName.value = []
  getAllComment(props.type, props.playId)
    .then(res => {
      commentList.value = res.data
      for (const item of res.data) {
        getUsers(item.userId)
      }
    })
    .catch(console.log)
}

function postComment () {
  if (loginIn.value) {
    const params = new URLSearchParams()
    if (props.type === 1) params.append('songListId', props.playId)
    else if (props.type === 0) params.append('songId', props.playId)
    params.append('userId', userId.value)
    params.append('type', props.type)
    params.append('content', textarea.value)
    setComment(params)
      .then(res => {
        console.log('评论接口返回结果:', res)
        if (res.code === 1) {
          textarea.value = ''
          getComment()
          notify('评论成功', 'success')
        } else {
          notify('评论失败', 'error')
        }
      })
      .catch(console.log)
  } else {
    notify('请先登录', 'warning')
  }
}

const upRefs = ref([])

function postUp (id, up, index) {
  if (loginIn.value) {
    const params = new URLSearchParams()
    params.append('id', id)
    params.append('up', (up + 1).toString())

    setLike(params)
      .then(res => {
        if (res.code === 1) {
          if (upRefs.value[index]?.children[0]) {
            upRefs.value[index].children[0].style.color = '#2796dd'
          }
          getComment()
        }
      })
      .catch(console.log)
  } else {
    notify('请先登录', 'warning')
  }
}

watch(id, () => {
  getComment()
})

onMounted(() => {
  getComment()
})
</script>


<style scoped lang="css">
@import "@/assets/css/comment.css";
</style>

