<template>
  <div>
    <el-dialog
        title="修改密码"
        :visible.sync="dialogFormPassword"
        @close="closeDialog"
        width="25%"
    >
      <el-form
          :model="ruleForm"
          status-icon
          ref="ruleFormRef"
          :rules="passRules"
          label-width="100px"
      >
        <el-form-item label="输入旧密码" prop="oldPassword">
          <el-input
              placeholder="请输入旧密码"
              type="password"
              v-model="ruleForm.oldPassword"
          ></el-input>
        </el-form-item>
        <el-form-item label="设置新密码" prop="newPassword">
          <el-input
              placeholder="6~12个字符"
              type="password"
              v-model="ruleForm.newPassword"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item label="再次输入密码" prop="confirmNewPassword">
          <el-input
              placeholder="请再次输入密码"
              type="password"
              v-model="ruleForm.confirmNewPassword"
              autocomplete="off"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">提交</el-button>
          <el-button @click="resetForm">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { updatePass } from "@/api/user"
import { useDialogStore } from '@/store/modules/dialog'
import { ElMessage } from 'element-plus' // 如果是 Element UI 则改为相应导入

// 1. 初始化 Store 和 引用
const dialogStore = useDialogStore()
const ruleFormRef = ref(null) // 对应模板中的 ref="ruleFormRef"
const dialogFormPassword = ref(false)

// 2. 表单数据模型
const ruleForm = reactive({
  oldPassword: "",
  newPassword: "",
  confirmNewPassword: "",
})

// 3. 校验规则 (注意：在 setup 中定义需要放在使用它们之前)
const validatePass = (rule, value, callback) => {
  if (value === "" || value.length < 6 || value.length > 12) {
    callback(new Error("请输入6-12位的密码"))
  } else {
    if (ruleForm.confirmNewPassword !== "") {
      ruleFormRef.value.validateField("confirmNewPassword")
    }
    callback()
  }
}

const validatePass2 = (rule, value, callback) => {
  if (value === "" || value.length < 6 || value.length > 12) {
    callback(new Error("请再次输入您的密码"))
  } else if (value !== ruleForm.newPassword) {
    callback(new Error("两次输入密码不一致!"))
  } else {
    callback()
  }
}

const passRules = {
  newPassword: [{ validator: validatePass, trigger: "blur" }],
  confirmNewPassword: [{ validator: validatePass2, trigger: "blur" }],
  oldPassword: [{ message: "请输入旧密码", trigger: "blur", required: true }],
}

// 4. 同步 Store 状态
watch(() => dialogStore.formpasswrod, (newVal) => {
  dialogFormPassword.value = newVal
})

// 5. 业务逻辑方法
const submitForm = () => {
  ruleFormRef.value.validate((valid) => {
    if (valid) {
      updatePass(ruleForm).then((res) => {
        if (res.code === 20000) {
          ElMessage.success(res.message)
          resetForm()
        } else {
          ElMessage.error(res.message)
        }
      })
    } else {
      console.log("error submit!!")
      return false
    }
  })
}

const resetForm = () => {
  ruleFormRef.value.resetFields()
  dialogStore.setformpasswrod(false)
}

const closeDialog = () => {
  dialogStore.setformpasswrod(false)
}
</script>