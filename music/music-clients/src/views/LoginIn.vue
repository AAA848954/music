<template>
  <div class="login-in">
    <LoginLogo />
    <div class="login">
      <div class="login-head">
        <span>帐号登录</span>
      </div>
      <el-form
          :model="loginForm"
          status-icon
          :rules="rules"
          ref="loginFormRef"
          class="demo-ruleForm"
      >
        <el-form-item prop="username">
          <el-input
              placeholder="用户名"
              v-model="loginForm.username"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
              type="password"
              placeholder="密码"
              v-model="loginForm.password"
              @keyup.enter="handleleLoginIn"
          ></el-input>
        </el-form-item>
        <div class="login-btn">
          <el-button @click="goSignUp">注册</el-button>
          <el-button type="primary" @click="handleleLoginIn">登录</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElNotification } from 'element-plus'

import LoginLogo from '../components/LoginLogo.vue'
import { loginIn } from '../api/index'

const loginForm = ref({
  username: '',
  password: ''
})

const validateName = (rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('用户名不能为空'))
  } else {
    callback()
  }
}

const validatePassword = (rule: any, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('请输入密码'))
  } else {
    callback()
  }
}


const rules = {
  username: [{ validator: validateName, trigger: 'blur' }],
  password: [{ validator: validatePassword, trigger: 'blur' }]
}

const loginFormRef = ref(null)

const router = useRouter()
const store = useStore()

const changeIndex = (value: string) => {
  store.commit('configure/setActiveName', value)
}

const setUserMsg = (item: any) => {
  store.commit('user/setUserId', Number(item.id))
  store.commit('user/setUsername', item.username)
  store.commit('user/setAvator', item.avator)
}

const handleleLoginIn = () => {
  const params = new URLSearchParams()
  params.append('username', loginForm.value.username)
  params.append('password', loginForm.value.password)

  loginIn(params)
    .then(res => {
      console.log('登录接口返回:', res.data[0])
      if (res.code === 1) {
        setUserMsg(res.data[0])
        store.commit('configure/setLoginIn', true)
        ElMessage.success('登录成功')
        setTimeout(() => {
          changeIndex('首页')
          router.push({ path: '/' })
        }, 2000)
      } else {
        ElNotification.error({
          title: '错误',
          message: '用户名或密码错误'
        })
      }
    })
    .catch(() => {
      ElNotification.error({
        title: '错误',
        message: '请求失败，请稍后重试'
      })
    })
}

const goSignUp = () => {
  router.push({ path: '/sign-up' })
}

onMounted(() => {
  changeIndex('登录')
})
</script>

<style scoped>
@import '../assets/css/login-in.css';
</style>

