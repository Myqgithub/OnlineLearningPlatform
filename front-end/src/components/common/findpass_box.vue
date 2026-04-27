<template>
  <div>
    <el-dialog
        title="找回密码"
        :visible.sync="dialogFormFindpass"
        @close="closeDialog"
        width="25%"
        center
    >
      <el-form :model="findForm" class="form-login">
        <el-form-item>
          <el-input
              style="background: #eef3f5"
              placeholder="请输入学号"
              v-model="findForm.stuId"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-input
              style="background: #eef3f5"
              placeholder="请输入绑定密码"
              type="password"
              v-model="findForm.password"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-input
              style="background: #eef3f5"
              placeholder="请输入绑定邮箱"
              v-model="findForm.email"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-input
              autocomplete="off"
              placeholder="请输入有效6位验证码"
              v-model="findForm.code"
          >
            <template slot="append">
              <div @click.prevent="getCode">
                <span style="cursor: pointer" v-show="iscodeShow">获取验证码</span>
                <span v-show="!iscodeShow" class="count">{{ codeCount }} s</span>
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
            @click="findPasswordClick"
        >确 定</el-button
        >
        <div class="button-wjmm" style="text-align: left">
          <a @click="backLoginClick" style="cursor: pointer">返回立即登录</a>
        </div>
      </span>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onBeforeUnmount } from 'vue'
import { findpass } from "@/api/user"
import { sendEmail } from "@/api/default"
import { useDialogStore } from '@/store/modules/dialog'
import { ElMessage } from 'element-plus'

// 1. Store 初始化
const dialogStore = useDialogStore()

// 2. 响应式状态
const dialogFormFindpass = ref(false)
const findForm = reactive({
  stuId: "",
  password: "",
  email: "",
  code: "",
})

const codeCount = ref(0)
const iscodeShow = ref(true)
let timer = null // 普通变量即可，不需要响应式

// 3. 监听 Pinia 状态同步到本地
watch(() => dialogStore.findpass, (newVal) => {
  dialogFormFindpass.value = newVal
})

// 4. 获取验证码逻辑
const getCode = () => {
  if (!findForm.email || !findForm.stuId) {
    ElMessage.error("请输入您的信息！")
    return
  }

  sendEmail(findForm).then((res) => {
    if (res.code === 20000) {
      ElMessage.success("发送成功！")
      startCountDown()
    }
  })
}

// 倒计时逻辑
const startCountDown = () => {
  if (!timer) {
    codeCount.value = 60
    iscodeShow.value = false
    timer = setInterval(() => {
      if (codeCount.value > 0) {
        codeCount.value--
      } else {
        resetTimer()
      }
    }, 1000)
  }
}

const resetTimer = () => {
  iscodeShow.value = true
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

// 5. 弹窗控制方法
const closeDialog = () => {
  dialogStore.setfindpass(false)
}

const findPasswordClick = () => {
  findpass(findForm).then((res) => {
    if (res.code === 20000) {
      ElMessage.success(res.message)
      dialogStore.setfindpass(false) // 建议统一通过 store 关闭
    } else {
      ElMessage.error(res.message)
    }
  })
}

const backLoginClick = () => {
  dialogStore.setlogin(true)
  dialogStore.setfindpass(false)
}

// 6. 生命周期钩子：卸载前清除定时器
onBeforeUnmount(() => {
  resetTimer()
})
</script>