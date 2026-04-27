import { defineStore } from 'pinia'

export const useDialogStore = defineStore('dialog', {
  // 1. state 必须是一个返回初始状态的函数
  state: () => ({
    login: false,
    register: false,
    findpass: false,
    formpasswrod: false
  }),

  // 2. getters 在这里可以省略，因为 state 属性会被自动暴露
  getters: {},

  // 3. actions 现在可以直接修改 state，不再需要 commit 
  actions: {
    setlogin(login) {
      this.login = login
    },
    setregister(register) {
      this.register = register
    },
    setfindpass(findpass) {
      this.findpass = findpass
    },
    setformpasswrod(formpasswrod) {
      this.formpasswrod = formpasswrod
    },

    // 技巧：如果只是简单的切换显隐，你甚至可以写一个通用的方法
    // toggleDialog(key, value) {
    //   this[key] = value
    // }
  }
})