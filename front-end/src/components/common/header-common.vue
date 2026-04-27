<template>
  <div>
    <keep-alive>
      <div class="header-ct">
        <div class="header-logo">
          <img src="../../assets/imgs/logo.png" alt="" />
        </div>
        <ul class="header-nav">
          <li
              v-for="(item, index) in menuList"
              :key="index"
              :class="{ 'active': defaultSelectPage === item.id }"
              @click="handleMenuClick(item)"
          >
            {{ item.label }}
            <span class="active-span"></span>
          </li>
        </ul>

        <div class="header-user">
          <el-dropdown trigger="click" class="avatar-dropdown">
            <div class="user-avatar">
              <img :src="props.avatarUrl" class="avatar-img" alt="avatar" />
            </div>

            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/student/info')">
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item @click="handleUpdatePasswordClick">
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item @click="logout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </keep-alive>
    <el-dialog
        v-model="showChangePasswordDialog"
        title="修改密码"
        width="420px"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        @close="resetForm"
    >
      <el-form
          ref="passwordFormRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          @submit.prevent
      >
        <el-form-item label="用户名：">
          <el-input v-model="props.username" disabled />
        </el-form-item>

        <el-form-item label="旧密码：" prop="oldPassword">
          <el-input
              v-model="form.oldPassword"
              type="password"
              placeholder="请输入旧密码"
              show-password
              autocomplete="off"
          />
        </el-form-item>

        <el-form-item label="新密码：" prop="newPassword">
          <el-input
              v-model="form.newPassword"
              type="password"
              placeholder="请输入新密码"
              show-password
              autocomplete="new-password"
          />
          <password-meter :password="form.newPassword" @score="onScore"/>
          <span v-if="form.newPassword && score === 0" style="color: #f95e68">非常弱</span>
          <span v-if="score === 1" style="color: #fb964d">弱</span>
          <span v-if="score === 2" style="color: #fdd244">中等</span>
          <span v-if="score === 3" style="color: #b0dc53">强</span>
          <span v-if="score === 4" style="color: #35cc62">非常强</span>
        </el-form-item>
        <el-form-item label="验证码：" prop="captcha" class="captcha-row">
          <div class="captcha-container">
            <el-input
                size="large"
                v-model="form.captcha"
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

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showChangePasswordDialog = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            确定修改
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, watch, onMounted, reactive} from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {ElMessage} from "element-plus";
import request from "@/utils/request";
import PasswordMeter from "vue-simple-password-meter";


// 1. 初始化
const props = defineProps({
  avatarUrl: String,
  username: String
})
const router = useRouter()
const route = useRoute()

const showChangePasswordDialog = ref(false)
const submitting = ref(false)
const passwordFormRef = ref(null)
const score = ref(0)
const captchaImageUrl = ref('')

const form = reactive({
  oldPassword: '',
  newPassword: '',
  captcha: ''
})

const rules = reactive({
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入密码', trigger: ['blur', 'change'] },
  ],
  captcha: [
    {required: true, message: '请输入验证码', trigger: 'blur'},
  ]
})

const resetForm = () => {
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

const onScore = (payload) => {
  score.value = payload.score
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
    form.captcha = ""
  } catch (err) {
    ElMessage.error('验证码加载失败，请刷新重试')
  }
}

const handleUpdatePasswordClick = () => {
  score.value = 0
  refreshCaptcha()
  showChangePasswordDialog.value = true
}

const handleSubmit = () => {
  passwordFormRef.value.validate((valid => {
    if (valid) {
      // if(score.value < 2){
      //   ElMessage.error("密码过于简单")
      //   refreshCaptcha()
      //   return
      // }
      request.post('/api/user/updatePassword', form).then(res => {
        if (res.code === 200) {
          ElMessage.success("修改成功")
          router.push({
            path: '/login',
            query: {
              username: props.username,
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

// 2. 菜单数据
const defaultSelectPage = ref(0)
const menuList = [
  { label: "首页", id: 1, path: "/student/home" },
  { label: "学习资源", id: 2, path: "/student/resource" },
  { label: "学习中心", id: 3, path: "/learnCenter" },
  { label: "讲师", id: 4, path: "/student/teachers" },
  { label: "AI问答", id: 5, path: "/student/chat" },
]

// 3. 路由监听：更新高亮菜单
watch(() => route.path, (newPath) => {
  const item = menuList.find(m => m.path === newPath)
  if (item) {
    defaultSelectPage.value = item.id
  }
}, { immediate: true })

// 4. 生命周期
onMounted(() => {
  //userStore.getInfo()
  //userStore.getMsg()
})

// 5. 交互方法
const handleMenuClick = (item) => {
  defaultSelectPage.value = item.id
  router.push(item.path)
}

const logout = () => {
  ElMessage.success('退出成功')
  router.push('/login')

  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('user-id')
  localStorage.removeItem('username')
}
</script>

<style lang="scss">
@import "@/assets/css/common.scss";

.avatar-dropdown {
  margin-right: 100px;
}

.user-avatar {
  display: flex;
  align-items: center;
  cursor: pointer;
  user-select: none;
}

.avatar-img {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #ddd;
}



.el-dropdown-link {
  width: 50px;
  cursor: pointer;
  img {
    width: 32px;
    height: 32px;
    display: inline-block;
    vertical-align: middle;
  }
}
.header-ct {
  width: 1200px;
  height: 60px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  letter-spacing: 2px;
  color: #9aabb8;

  .header-logo {
    display: flex;
    align-items: center;
    padding-left: 10px;
    box-sizing: border-box;
    img {
      height: 20%;
      width: 20%;
      margin-left: 100px;
      display: block;
    }
  }

  .header-nav {
    list-style: none;
    flex: 1;
    display: flex;
    height: 60px;
    padding-left: 10px;
    font-size: 16px;
    line-height: 60px;
    -webkit-box-sizing: border-box;
    box-sizing: border-box;
    li {
      width: auto;
      padding: 0 20px;
      text-align: center;
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;

      &::before {
        content: "";
        width: 6px;
        height: 6px;
        background-color: #9aabb8;
        border-radius: 50%;
        margin-right: 8px;
        display: inline-block;
        transition: all 0.3s;
      }

      &.active {
        color: $theme-color-font;
        font-size: 18px;
        font-weight: 700;
        position: relative;
        .active-span {
          width: 3.5em;
        }
        &::before {
          background-color: $theme-color-font;
          transform: scale(1.2);
        }
      }

      .active-span {
        height: 4px;
        display: block;
        border-radius: 4px;
        -webkit-transition: all 0.3s;
        transition: all 0.3s;
        position: absolute;
        z-index: 2;
        bottom: -4px;
        left: 50%;
        -webkit-transform: translateX(-50%);
        transform: translateX(-50%);

        // background: linear-gradient(90deg, #0059c5, #49d9e3);
        background: $theme-color-bg;
      }
    }
  }
  .header-user {
    display: flex;
    align-items: center;
  }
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