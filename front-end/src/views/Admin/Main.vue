<template>
  <div>
    <div class="header">
      &emsp; 在线学习平台|管理界面
    </div>
    <div class="body">
      <div class="liner">
        <el-menu
            router
            style="border: none"
            :default-active="router.currentRoute.value.path"
        >
          <el-menu-item index="/admin/home">
            <el-icon>
              <HomeFilled/>
            </el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-menu-item index="/admin/manage">
            <el-icon>
              <User/>
            </el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/statistic">
            <el-icon>
              <DataAnalysis/>
            </el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/info">
            <el-icon>
              <Avatar/>
            </el-icon>
            <span>个人中心</span>
          </el-menu-item>
          <el-menu-item @click="logout">
            <el-icon>
              <SwitchButton/>
            </el-icon>
            <span>退出系统</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div class="main" style="background-color: #f8f8ff">
        <router-view>

        </router-view>
      </div>
    </div>
  </div>
</template>


<script setup>
import {reactive} from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";

const data = reactive({
  token: localStorage.getItem('token') || '',
  role: localStorage.getItem('role') || '',
  id: localStorage.getItem('user-id') || ''
})

if (!(data.token && data.role && data.id)) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const logout = () => {
  ElMessage.success('退出成功')
  router.push('/login')

  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('user-id')
}
</script>

<style scoped>
.header {
  width: 100%;
  height: 10vh;
  line-height: 10vh;
  font-size: 50px;
  font-weight: 800;
  font-family: 宋体;
  color: #ffffff;
  background-color: #930d14;
}

.body {
  width: 100%;
  height: 648px;
  display: flex;
  justify-content: space-around;
}

.liner {
  width: 20%;
  height: 100%;
  background-color: #545c64;
}

.main {
  width: 80%;
}
</style>