<template>
  <div class="form-container">
    <div class="left-side">
      <div class="login-logo">
        <img style="width:100px" src="../../assets/imgs/logo.png">
      </div>
      <div class="login-content">
        <div style="margin-left: 100px;margin-top: 100px">
          <div class="title">
            <div>欢迎你的加入！</div>
          </div>
          <div style="margin-top:20px;color:#181818;font-family:'黑体'">
            <div>| 教育的意义在于让人明白作为人类</div>
            <div>| 社会中的一员所应承担的责任与义务。</div>
          </div>
          <div style="margin-top:20px;color:#181818;font-family:'黑体'">
            <div>| 只有当一个人明白了自己的责任与义务，</div>
            <div>| 才能成为对社会有用的人，</div>
            <div>| 只有完成了自己的责任与义务，</div>
            <div>| 才能最终成为真正有用的人。</div>
          </div>
          <div style="margin-top:30px;display:flex;justify-content: space-between">
            <img style="width:20%" src="../../assets/imgs/login_image.png">
            <img style="width:25%;padding-right:30px" src="../../assets/imgs/login-arrow.png">
          </div>
        </div>
      </div>
    </div>
    <div class="register-form">
      <div class="arrow1">
        <img src="../../assets/imgs/arrow1.png">
      </div>
      <div class="arrow2">
        <img src="../../assets/imgs/arrow2.png">
      </div>
      <div class="circle">
        <img src="../../assets/imgs/circle.png">
      </div>
      <div class="form">
        <div class="register-title">教师入驻</div>
        <div style="width:100%">
          <el-form :model="data.form" ref="formRef" :rules="data.rules" label-width="100px">
            <el-form-item label="用户名：" prop="username">
              <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入用户名"/>
            </el-form-item>
            <el-form-item label="电话号码：" prop="phone">
              <el-input :prefix-icon="Phone" size="large" v-model="data.form.phone" placeholder="请输入电话号码"/>
            </el-form-item>
            <el-form-item label="密码：" prop="password">
              <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码"
                        show-password/>
              <password-meter :password="data.form.password" @score="onScore"/>
              <span v-if="data.form.password && data.score === 0" style="color: #f95e68">非常弱</span>
              <span v-if="data.score === 1" style="color: #fb964d">弱</span>
              <span v-if="data.score === 2" style="color: #fdd244">中等</span>
              <span v-if="data.score === 3" style="color: #b0dc53">强</span>
              <span v-if="data.score === 4" style="color: #35cc62">非常强</span>
            </el-form-item>
            <el-form-item label="学校：" prop="school">
              <el-input :prefix-icon="School" size="large" v-model="data.form.school" placeholder="您任职的学校"/>
            </el-form-item>
            <el-form-item label="学科：" prop="subject">
              <el-select size="large" style="width: 100%" v-model="data.form.subject" placeholder="您的任教学科"
                         clearable="true">
                <el-option value="语文" label="语文"></el-option>
                <el-option value="数学" label="数学"></el-option>
                <el-option value="英语" label="英语"></el-option>
                <el-option value="物理" label="物理"></el-option>
                <el-option value="化学" label="化学"></el-option>
                <el-option value="生物学" label="生物学"></el-option>
                <el-option value="思想政治" label="思想政治"></el-option>
                <el-option value="历史" label="历史"></el-option>
                <el-option value="地理" label="地理"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="教龄：" prop="years">
              <el-input :prefix-icon="CollectionTag" size="large" v-model="data.form.years" placeholder="您的教龄"
                        type="number" min="0"/>
            </el-form-item>
            <el-form-item label="职称：" prop="title">
              <el-select size="large" style="width: 100%" v-model="data.form.title" placeholder="您的职称"
                         clearable="true">
                <el-option value="正高级教师" label="正高级教师"></el-option>
                <el-option value="高级教师" label="高级教师"></el-option>
                <el-option value="一级教师" label="一级教师"></el-option>
                <el-option value="二级教师" label="二级教师"></el-option>
                <el-option value="三级教师" label="三级教师"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="验证码：" prop="captcha" class="captcha-row">
              <div class="captcha-container">
                <el-input
                    size="large"
                    v-model="data.form.captcha"
                    placeholder="请输入验证码"
                    class="captcha-input"
                />
                <div class="captcha-img-wrapper" @click="refreshCaptcha">
                  <img :src="captchaImageUrl" alt="验证码" class="captcha-img"/>
                  <div class="captcha-tip">点击图片刷新</div>
                </div>
              </div>
            </el-form-item>
          </el-form>
          <div style="display: flex; justify-content: center; padding-bottom: 5%">
            <el-button size="large" type="primary" style="width: 50%" @click="register">注 册</el-button>
          </div>
          <div class="link-row">
            <div class="link-left">
              已有账号？返回 <a href="/login">登录</a>
            </div>
            <div class="link-right">
              <a href="/findBack">忘记密码</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {User, Lock, School, Phone, CollectionTag} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";
import PasswordMeter from "vue-simple-password-meter";

const data = reactive({
  form: {
    username: null,
    phone: null,
    password: null,
    school: null,
    subject: null,
    years: null,
    title: null,
    captcha: null,
  },
  score: null,
  rules: {
    username: [
      {required: true, message: '请输入用户名', trigger: 'blur'},
    ],
    phone: [
      {required: true, message: '请输入电话号码', trigger: 'blur'},
    ],
    password: [
      {required: true, message: '请输入密码', trigger: ['blur', 'change']},
    ],
    captcha: [
      {required: true, message: '请输入验证码', trigger: 'blur'},
    ]
  }
})

const formRef = ref()
const captchaImageUrl = ref('')

const register = () => {
  formRef.value.validate((valid => {
    if (valid) {
      //if(data.score < 2){
      //  ElMessage.error("密码过于简单")
      //  refreshCaptcha()
      //  return
      //}
      request.post('/api/auth/register/teacher', data.form).then(res => {
        if (res.code === 200) {
          ElMessage.success("注册成功")
          router.push({
            path: '/login',
            query: {
              username: data.form.username,
              registered: 'true'
            }
          })
        } else {
          ElMessage.error(res.msg)
          refreshCaptcha()
        }
      })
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
  const url = `/api/auth/captcha?type=${type}&t=${timestamp}`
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
    data.form.captcha = ""
  } catch (err) {
    ElMessage.error('验证码加载失败，请刷新重试')
  }
}

refreshCaptcha()
</script>

<style scoped>
.form-container {
  background-image: url('@/assets/imgs/bg1.png');
  width: 100%;
  height: 100vh;
  display: flex;
}

.left-side {
  width: 55%;
  height: 100%;
  position: relative;
  padding: 40px 0 0 60px;
}

.login-logo {
  text-align: center;
  display: flex;
  align-items: center;
}

.login-content {
  width: 100%;
  height: 100%;
  display: flex;
}

.register-form {
  background-image: url('@/assets/imgs/bg1.png');
  position: relative;
  display: flex;
  justify-content: center;
  width: 60%;
  height: 95%;
  background-color: #ffffff;
  margin-top: 1.5%;
}

.title {
  font-family: '黑体';
  font-size: 55px;
  font-weight: bold;
}

.arrow1 {
  position: absolute;
  left: 10px;
  top: 20px;
}

.arrow2 {
  position: absolute;
  left: 10px;
  bottom: 100px;
}

.circle {
  position: absolute;
  right: 10px;
  bottom: 200px;
}

.form {
  width: 60%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.3);
  padding: 2rem;
  box-sizing: border-box;
  border-radius: 5px;
}

.register-title {
  font-size: 35px;
  font-weight: bold;
  height: 5%;
  display: flex;
  align-items: center;
  padding-bottom: 10%;
}

.link-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.link-left, .link-right {
  padding: 0 5px;
}

.captcha-container {
  display: flex;
  align-items: flex-start;
  gap: 5%;
  width: 100%;
}

.captcha-input {
  flex: 0 0 50%;
  max-width: 50%;
}

.captcha-img-wrapper {
  flex: 0 0 45%;
  max-width: 45%;
  cursor: pointer;
  user-select: none;
  text-align: center;
}

.captcha-img {
  width: 100%;
  height: auto;
  min-height: 40px;
  display: block;
  object-fit: contain;
}

.captcha-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  line-height: 1.2;
}
</style>