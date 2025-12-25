<template>
  <div class="signUp-page">
    <LoginLogo />
    <div class="signUp">
      <div class="signUp-head">
        <span>用户注册</span>
      </div>
      <el-form
          :model="registerForm"
          status-icon
          :rules="rules"
          ref="registerFormRef"
          label-width="70px"
          class="demo-ruleForm"
      >
        <el-form-item prop="username" label="用户名">
          <el-input v-model="registerForm.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item prop="password" label="密码">
          <el-input
              type="password"
              placeholder="密码"
              v-model="registerForm.password"
          />
        </el-form-item>
        <el-form-item prop="sex" label="性别">
          <el-radio-group v-model="registerForm.sex">
            <el-radio :label="0">女</el-radio>
            <el-radio :label="1">男</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="phoneNum" label="手机">
          <el-input placeholder="手机" v-model="registerForm.phoneNum" />
        </el-form-item>
        <el-form-item prop="email" label="邮箱">
          <el-input v-model="registerForm.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item prop="birth" label="生日">
          <el-date-picker
              type="date"
              placeholder="选择日期"
              v-model="registerForm.birth"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item prop="introduction" label="签名">
          <el-input
              type="textarea"
              placeholder="签名"
              v-model="registerForm.introduction"
          />
        </el-form-item>
        <el-form-item prop="location" label="地区">
          <el-select
              v-model="registerForm.location"
              placeholder="地区"
              style="width: 100%"
          >
            <el-option
                v-for="item in cities"
                :key="item.value"
                :label="item.label"
                :value="item.value"
            />
          </el-select>
        </el-form-item>
        <div class="login-btn">
          <el-button @click="goback(-1)">取消</el-button>
          <el-button type="primary" @click="SignUp">确定</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import LoginLogo from '../components/LoginLogo.vue'
import { rules, cities } from '../assets/data/form'
import { SignUp as signUpApi } from '../api/index'

const router = useRouter()
const registerFormRef = ref(null)

const registerForm = ref({
  username: '',
  password: '',
  sex: '',
  phoneNum: '',
  email: '',
  birth: null as Date | null,
  introduction: '',
  location: ''
})

const rulesRef = ref(rules)
const citiesRef = ref(cities)

function notify (message: string, type: 'success' | 'error') {
  ElMessage({
    message,
    type,
    duration: 2000
  })
}

async function SignUp () {
  if (!registerForm.value.birth) {
    notify('请选择生日', 'error')
    return
  }
  const d = registerForm.value.birth
  const datetime = `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`

  const params = new URLSearchParams()
  params.append('username', registerForm.value.username)
  params.append('password', registerForm.value.password)
  params.append('sex', registerForm.value.sex.toString())
  params.append('phone_num', registerForm.value.phoneNum)
  params.append('email', registerForm.value.email)
  params.append('birth', datetime)
  params.append('introduction', registerForm.value.introduction)
  params.append('location', registerForm.value.location)
  params.append('avator', '/img/user.jpg')

  try {
    const res = await signUpApi(params)
    if (res.code === 1) {
      notify('注册成功', 'success')
      setTimeout(() => {
        router.push({ path: '/' })
      }, 2000)
    } else {
      notify('注册失败', 'error')
    }
  } catch (err) {
    console.error(err)
    notify('请求失败，请稍后重试', 'error')
  }
}

function goback (index: number) {
  router.go(index)
}

onMounted(() => {
  // 如果需要初始化动作放这里
})
</script>

<style scoped>
@import '../assets/css/sign-up.css';
</style>

