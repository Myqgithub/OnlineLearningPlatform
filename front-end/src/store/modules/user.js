import { defineStore } from 'pinia'
import { login, logout, getInfo } from '@/api/user'
import eduApi from '@/api/edu'
// 导入其他 store 用于跨模块调用
import { useDialogStore } from './dialog'

const getDefaultState = () => ({
  user: {},
  token: '',
  msgCount: 0
})

export const useUserStore = defineStore('user', {
  state: () => getDefaultState(),

  actions: {
    // 1. 登录
    async login(userInfo) {
      try {
        const response = await login(userInfo)
        const { code, data } = response
        if (code === 20000) {
          // 调用本 Store 的其他 Action
          await this.getMsg()

          this.user = data.item
          this.token = data.item.token
          localStorage.setItem('token', data.item.token)
          return data
        }
      } catch (error) {
        throw error
      }
    },

    // 2. 获取用户信息
    async getInfo() {
      const token = localStorage.getItem('token')
      this.token = token

      try {
        const response = await getInfo()
        const { code, data } = response

        if (code !== 20000) {
          // 【跨模块调用】触发 dialog store 的显示逻辑
          const dialogStore = useDialogStore()
          dialogStore.setlogin(true)
          throw new Error('用户未认证，请登录！')
        }

        this.user = data.item
        return data
      } catch (error) {
        throw error
      }
    },

    // 3. 获取消息数量
    async getMsg() {
      try {
        const response = await eduApi.getMsgByList(1)
        const { code, data } = response
        if (code !== 20000) {
          throw new Error('用户未认证，请登录！')
        }
        this.msgCount = data.unread
        return data
      } catch (error) {
        throw error
      }
    },

    // 4. 设置用户信息
    setInfo(userInfo) {
      this.user = userInfo
    },

    // 5. 退出登录
    async logout() {
      try {
        await logout()
        localStorage.removeItem('token')

        // 重置当前 store 状态
        this.$reset()
        // 或者手动重置：Object.assign(this.$state, getDefaultState())

        return true
      } catch (error) {
        throw error
      }
    }
  }
})