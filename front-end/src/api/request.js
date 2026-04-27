import axios from 'axios'
import { ElMessage } from 'element-plus' // 1. 替换为 element-plus
// 2. 导入你定义的 Store
import { useUserStore } from '@/store/modules/user'
import { useDialogStore } from '@/store/modules/dialog'

const service = axios.create({
  baseURL: 'http://127.0.0.1:5173',
  timeout: 5000
})

// 请求拦截器
service.interceptors.request.use(
    config => {
      // 3. 在请求时获取最新的 userStore 实例
      const userStore = useUserStore()

      if (userStore.token) {
        config.headers['X-Token'] = userStore.token
      }
      return config
    },
    error => {
      console.log(error)
      return Promise.reject(error)
    }
)

// 响应拦截器
service.interceptors.response.use(
    response => {
      const res = response.data
      // 获取 store 实例用于处理逻辑
      const userStore = useUserStore()
      const dialogStore = useDialogStore()

      if (res.code !== 20000) {
        // 4. 这里的 Message 改为 ElMessage
        if (res.code === 20001) {
          ElMessage({
            message: res.message || 'Error',
            type: 'error',
            duration: 5 * 1000
          })
        }

        // 5. 替换 store.dispatch
        if (res.code === 20002) {
          dialogStore.setlogin(true)
        }

        return Promise.reject(new Error(res.message || 'Error'))
      } else {
        return res
      }
    },
    error => {
      console.log('err' + error)
      let { message } = error;
      if (error.response && error.response.data && error.response.data.errors) {
        message = error.response.data.errors[0]?.defaultMessage || error.message
      }

      // 6. 统一使用 ElMessage
      ElMessage({
        message: message,
        type: 'error',
        duration: 5 * 1000
      })
      return Promise.reject(error)
    }
)

export default service