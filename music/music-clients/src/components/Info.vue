<template>
  <div class="info">
    <p class="title">编辑个人资料</p>
    <hr />
    <div class="personal">
      <el-form :model="registerForm" class="demo-ruleForm" label-width="80px">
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
        <el-form-item label="性别">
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
          <el-select v-model="registerForm.location" placeholder="地区" style="width: 100%">
            <el-option
                v-for="item in cities"
                :key="item.value"
                :label="item.label"
                :value="item.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <div class="btn">
        <div @click="saveMsg">保存</div>
        <div @click="goback">取消</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { cities } from '../assets/data/form'
import { updateUserMsg, getUserOfId } from '../api/index'
import { useNotify } from '../mixins'

const { notify } = useNotify()

// Vuex 和 Router
const store = useStore()
const router = useRouter()

// 用户表单类型
interface UserForm {
  username: string
  password: string
  sex: number
  phoneNum: string
  email: string
  birth: string
  introduction: string
  location: string
}

// 响应式数据
const registerForm = ref<UserForm>({
  username: '',
  password: '',
  sex: 0,
  phoneNum: '',
  email: '',
  birth: '',
  introduction: '',
  location: ''
})

const citiesList = ref(cities)

// 从 store 取用户 id
const userId = store.getters['user/userId'] as number

// 组件挂载时获取用户信息
onMounted(async () => {
  try {
    const res = await getUserOfId(userId)
    if (res.data && res.data[0]) {
      const user = res.data[0]
      registerForm.value = {
        username: user.username || '',
        password: user.password || '',
        sex: user.sex ?? 0,
        phoneNum: user.phoneNum || '',
        email: user.email || '',
        birth: user.birth || '',
        introduction: user.introduction || '',
        location: user.location || ''
      }
    }
  } catch (err) {
    console.error(err)
  }
})

// 返回上一页
function goback () {
  router.go(-1)
}

// 保存个人信息
async function saveMsg () {
  try {
    const d = new Date(registerForm.value.birth)
    const datetime = `${d.getFullYear()}-${d.getMonth() + 1}-${d.getDate()}`

    const params = new URLSearchParams()
    params.append('id', userId.toString())
    params.append('username', registerForm.value.username)
    params.append('password', registerForm.value.password)
    params.append('sex', registerForm.value.sex.toString())
    params.append('phone_num', registerForm.value.phoneNum)
    params.append('email', registerForm.value.email)
    params.append('birth', datetime)
    params.append('introduction', registerForm.value.introduction)
    params.append('location', registerForm.value.location)

    const res = await updateUserMsg(params)

    if (res.code === 1) {
      store.commit('user/setUsername', registerForm.value.username)
      notify('编辑成功', 'success')
      setTimeout(() => {
        router.go(-1)
      }, 2000)
    } else {
      notify('编辑失败', 'error')
    }
  } catch (err) {
    console.error(err)
    notify('编辑失败', 'error')
  }
}
</script>


<style scoped lang="css">
@import "@/assets/css/info.css";
</style>

