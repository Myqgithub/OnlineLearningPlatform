<template>
  <div>
    <el-dialog
        title="学生登录"
        :visible.sync="dialogFormLogin"
        @close="closeDialog"
        width="25%"
        center
    >
      <el-form
          ref="loginFormRef"
          :rules="loginRules"
          :model="loginForm"
          class="form-login"
          v-loading="loading"
          element-loading-text="正在登录……"
      >
        <el-form-item prop="stuId">
          <el-input
              style="background: #eef3f5"
              placeholder="请输入学号"
              v-model="loginForm.stuId"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
              style="background: #eef3f5"
              placeholder="请输入6~12位的密码"
              v-model="loginForm.password"
              autocomplete="off"
              type="password"
          ></el-input>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button style="width: 100%" type="primary" round @click="loginClick"
        >确 定</el-button
        >
        <div class="button-wjmm">
          <a @click="goFindClick" style="cursor: pointer">忘记密码</a>
        </div>
      </span>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useDialogStore } from '@/store/modules/dialog'
import { useUserStore } from '@/store/modules/user'

// 1. 初始化 Store 和 路由
const dialogStore = useDialogStore()
const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

// 2. 响应式状态
const loginFormRef = ref(null)
const loading = ref(false)
const dialogFormLogin = ref(false)

const loginForm = reactive({
  stuId: "2117317338",
  password: "123456",
})

const loginRules = {
  stuId: [{ required: true, trigger: "blur", message: "请输入学号" }],
  password: [{ required: true, trigger: "blur", message: "请输入密码" }],
}

// 3. 监听 Store 状态同步弹窗
watch(() => dialogStore.login, (val) => {
  dialogFormLogin.value = val
})

// 4. 方法逻辑
const closeDialog = () => {
  dialogStore.setlogin(false)
}

const loginClick = () => {
  loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 直接调用 userStore 的 login action
        await userStore.login(loginForm)

        // 登录成功后的逻辑
        const redirect = route.query?.redirect || "/"
        router.push({ path: redirect })

        dialogStore.setlogin(false)
      } catch (err) {
        console.error("登录失败:", err)
      } finally {
        loading.value = false
      }
    } else {
      console.log("error submit!!")
      return false
    }
  })
}

const goFindClick = () => {
  dialogStore.setlogin(false)
  dialogStore.setfindpass(true)
}
</script>

<style>
.form-login .el-input__inner {
  height: 45px;
  line-height: 45px;
  background: #eef3f5;
}
</style>