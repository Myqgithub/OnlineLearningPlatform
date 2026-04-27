import { defineStore } from 'pinia'
import { routes, asyncRoutes, constantRoutes } from '@/router/index'

// 保持原有的辅助函数不变
function hasPermission(roles, route) {
  if (route.meta && route.meta.roles) {
    return roles.some(role => route.meta.roles.indexOf(role) >= 0)
  } else {
    return true
  }
}

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    routers: routes,
    addRouters: []
  }),

  actions: {
    // Pinia 中 Action 不需要 commit 也不强制返回 Promise
    // 但为了兼容原有的路由守卫（router.beforeEach）调用，建议保留 Promise 风格
    generateRoutes(data) {
      return new Promise(resolve => {
        const { roles } = data

        // 注意：这里 filter 内部逻辑由于会修改 v.children (副作用)
        // 在生产环境下建议先对 asyncRoutes 进行深拷贝，避免污染原始定义
        const accessedRouters = asyncRoutes.filter(v => {
          // 管理员权限 (假设角色 '1' 为超级管理员)
          if (roles.indexOf('1') >= 0) return true

          if (hasPermission(roles, v)) {
            if (v.children && v.children.length > 0) {
              v.children = v.children.filter(child => {
                return hasPermission(roles, child)
              })
              return v
            } else {
              return v
            }
          }
          return false
        })

        // 直接修改 state
        this.addRouters = accessedRouters
        // 假设 constantRoutes 是从 router 导入的静态路由
        this.routers = constantRoutes.concat(accessedRouters)

        resolve(accessedRouters)
      })
    },

    resetRouters() {
      this.addRouters = []
      this.routers = constantRoutes
    }
  }
})