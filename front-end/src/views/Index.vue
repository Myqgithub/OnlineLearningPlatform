<template>
  <div>
    <header-common :avatar-url="avatarUrl" :username="data.username" />
    <main class="main-container">
      <router-view :avatar-url="avatarUrl" :username="data.username" @avatar-updated="loadAvatar(data.username)" />
    </main>
    <footer-common />
    <el-backtop :bottom="100" :visibility-height="50"></el-backtop>
  </div>
</template>

<script setup>
import headerCommon from "@/components/common/header-common.vue";
import footerCommon from "@/components/common/footer-common.vue";
import {reactive, ref, onMounted, onUnmounted} from "vue";
import request from "@/utils/request";
import {ElMessage} from "element-plus";

const data = reactive({
  token: localStorage.getItem('token') || '',
  role: localStorage.getItem('role') || '',
  id: localStorage.getItem('user-id') || '',
  username: localStorage.getItem('username') || ''
})
const avatarUrl = ref('')

if (!(data.token && data.role && data.id && data.username)) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const loadAvatar = async (username, isRetry = false) => {
  if (!username && !isRetry) {
    await loadAvatar('default', true)
    return
  }

  const timestamp = new Date().getTime()
  const url = `/api/user/avatar/${username}.png?t=${timestamp}`

  try {
    const response = await request.get(url, {
      responseType: 'blob',
    })

    if (response.type.includes('json')) {
      throw new Error('用户头像不存在')
    }

    const blobUrl = URL.createObjectURL(response)

    if (avatarUrl.value && avatarUrl.value.startsWith('blob:')) {
      URL.revokeObjectURL(avatarUrl.value)
    }

    avatarUrl.value = blobUrl
  } catch (err) {
    if (!isRetry && username !== 'default') {
      await loadAvatar('default', true)
    } else {
      ElMessage.error('系统头像服务异常')
    }
  }
}

onMounted(() => {
  loadAvatar(data.username, false)
})

onUnmounted(() => {
  if (avatarUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(avatarUrl.value)
  }
})
</script>

<style scoped>
.main-container {
  width: 100%;
  min-height: 800px;
  display: block;
  margin: 0;
  padding: 0;
}
</style>