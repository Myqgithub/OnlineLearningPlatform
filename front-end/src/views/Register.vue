<template>
  <div class="form-container">
    <div class="register-box">
      <div style="font-weight: bold; font-size: 30px; text-align: center; margin-bottom: 30px; color: #1967e3">注册</div>
      <el-form :model="data.form"  ref="formRef" :rules="data.rules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input :prefix-icon="PhoneFilled" size="large" v-model="data.form.phone" placeholder="请输入电话号码" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
          <password-meter :password="data.form.password" @score="onScore"/>
          <span v-if="data.form.password && data.score === 0" style="color: #f95e68">非常弱</span>
          <span v-if="data.score === 1" style="color: #fb964d">弱</span>
          <span v-if="data.score === 2" style="color: #fdd244">中等</span>
          <span v-if="data.score === 3" style="color: #b0dc53">强</span>
          <span v-if="data.score === 4" style="color: #35cc62">非常强</span>
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" style="width: 100%" v-model="data.form.role" placeholder="请选择你的身份" clearable="true">
            <el-option value=1 label="学生"></el-option>
            <el-option value=0 label="教师"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item prop="captcha">
          <el-input size="large" v-model="data.code" placeholder="请输入验证码" />
          <div class="captcha-img" @click="refreshCaptcha">
            <img :src="captchaImageUrl" alt="验证码" />
            <div class="captcha-tip">点击刷新</div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button size="large" type="primary" style="width: 100%" @click="register">注册</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align: right;">
        已有账号？请 <a href="/Index/Login">登录</a>
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import {User, Lock, PhoneFilled} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";
import PasswordMeter from "vue-simple-password-meter";

const data = reactive({
  form: {
    username: null,
    phone: null,
    password: null,
    role: null
  },
  code: "",
  score: null,
  rules: {
    username: [
      { required: true, message: '请输入用户名', trigger: 'blur' },
    ],
    phone: [
      { required: true, message: '请输入电话号码', trigger: 'blur' },
    ],
    password: [
      { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
    ],
    role: [
      { required: true, message: '请选择身份', trigger: 'blur' },
    ]
  }
})

const formRef = ref()
const captchaImageUrl = ref('')

const register = () => {
  formRef.value.validate((valid => {
    if (valid) {
      if(data.score < 2){
        ElMessage.error("密码过于简单")
        refreshCaptcha()
      }
      else{
        request.post('/register?code=' + encodeURIComponent(data.code), data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success("注册成功")
            router.push({
              path: '/login',
              state: {
                registeredData: data.form
              }
            })
          } else {
            ElMessage.error(res.msg)
            refreshCaptcha()
          }
        })
      }
    }
  })).catch(error => {
    console.error(error)
    refreshCaptcha()
  })
}

const onScore = (payload) => {
  data.score = payload.score
}

const refreshCaptcha = async () => {
  const type = Math.random() < 0.5 ? "math" : "char"
  const timestamp = new Date().getTime()
  const url = `/captcha?type=${type}&t=${timestamp}`
  try {
    const response = await request.get(url, {
      responseType: 'blob',
      withCredentials: true
    })
    const blobUrl = URL.createObjectURL(response)

    if (captchaImageUrl.value.startsWith('blob:')) {
      URL.revokeObjectURL(captchaImageUrl.value)
    }

    captchaImageUrl.value = blobUrl
    data.code = ""
  } catch (err) {
    ElMessage.error('验证码加载失败，请刷新重试')
  }
}

refreshCaptcha()
</script>

<style scoped>
.form-container {
  height: 100vh;
  overflow:hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #2e3143;
  background-size: cover;
}
.register-box {
  width: 350px;
  padding: 50px 30px;
  border-radius: 5px;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.3);
  background-color: #fff;
}
.po-password-strength-bar.risky {
  background-color: #f95e68;
  width: 17%;
}
.po-password-strength-bar.guessable {
  background-color: #fb964d;
  width: 34%;
}
.po-password-strength-bar.weak {
  background-color: #fdd244;
  width: 51%;
}
.po-password-strength-bar.safe {
  background-color: #b0dc53;
  width: 68%;
}
.po-password-strength-bar.secure {
  background-color: #35cc62;
  width: 85%;
}
</style>