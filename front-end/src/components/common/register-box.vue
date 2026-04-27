<template>
  <div>
    <el-dialog
        title="注册"
        :visible.sync="dialogFormRegister"
        @close="closeDialog"
        width="25%"
        center
    >
      <el-form
          :model="registerForm"
          status-icon
          ref="registerFormRef"
          :rules="registerRules"
          label-width="100px"
          v-loading="loading"
      >
        <el-form-item label="学号" prop="stuId">
          <el-input
              placeholder="请输入学号"
              v-model="registerForm.stuId"
          ></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input
              placeholder="请输入邮箱"
              v-model="registerForm.email"
          ></el-input>
        </el-form-item>

        <el-form-item label="设置密码" prop="password">
          <el-input
              placeholder="6~12个字符"
              type="password"
              v-model="registerForm.password"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <el-input
              autocomplete="off"
              placeholder="请输入有效6位验证码"
              v-model="registerForm.code"
          >
            <template slot="append">
              <div @click.prevent="getRegisterCode" style="cursor: pointer">
                <span v-show="isRegistercodeShow">获取验证码</span>
                <span v-show="!isRegistercodeShow" class="count"
                >{{ codeegisterCount }} s</span
                >
              </div>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button
            style="width: 100%"
            type="primary"
            round
            @click="registerClick"
        >确 定</el-button
        >
        <div class="button-wjmm" style="text-align: left; margin-top: 10px;">
          <a @click="gologinClick" style="cursor: pointer; font-size: 12px; color: #409EFF;">已激活，去登录</a>
        </div>
      </span>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onBeforeUnmount } from 'vue'
import { register } from "@/api/user"
import { sendRegisterEmail } from "@/api/default"
import { useDialogStore } from '@/store/modules/dialog'
import { ElMessage } from 'element-plus'

// 1. Store 和 状态初始化
const dialogStore = useDialogStore()
const registerFormRef = ref(null)
const loading = ref(false)
const dialogFormRegister = ref(false)

const isRegistercodeShow = ref(true)
const codeegisterCount = ref(0)
let timer = null

const registerForm = reactive({
  stuId: "",
  email: "",
  password: "",
  code: "",
})

const registerRules = {
  stuId: [{ required: true, trigger: "blur", message: "请输入学号" }],
  password: [{ required: true, trigger: "blur", message: "请输入密码" }],
  email: [{ required: true, trigger: "blur", message: "请输入邮箱" }],
  code: [{ required: true, trigger: "blur", message: "请输入验证码" }],
}

// 2. 监听 Pinia 状态
watch(() => dialogStore.register, (val) => {
  dialogFormRegister.value = val
})

// 3. 验证码逻辑
const getRegisterCode = () => {
  if (!registerForm.email || !registerForm.stuId) {
    ElMessage.error("请输入您的信息！")
    return
  }
  sendRegisterEmail(registerForm).then((res) => {
    if (res.code === 20000) {
      ElMessage.success("发送成功！")
      startCountdown()
    }
  })
}

const startCountdown = () => {
  if (!timer) {
    codeegisterCount.value = 60
    isRegistercodeShow.value = false
    timer = setInterval(() => {
      if (codeegisterCount.value > 0) {
        codeegisterCount.value--
      } else {
        stopTimer()
      }
    }, 1000)
  }
}

const stopTimer = () => {
  isRegistercodeShow.value = true
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

// 4. 弹窗控制与注册逻辑
const closeDialog = () => {
  dialogStore.setregister(false)
}

const gologinClick = () => {
  dialogStore.setregister(false)
  dialogStore.setlogin(true)
}

const registerClick = () => {
  registerFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      register(registerForm).then((res) => {
        if (res.code === 20000) {
          ElMessage.success(res.message)
          dialogStore.setregister(false)
        } else {
          ElMessage.error(res.message)
        }
      }).finally(() => {
        loading.value = false
      })
    } else {
      console.log("error submit!!")
      return false
    }
  })
}

// 5. 生命周期钩子
onBeforeUnmount(() => {
  stopTimer()
})
</script>