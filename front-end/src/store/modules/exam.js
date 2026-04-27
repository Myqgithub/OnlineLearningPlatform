import { defineStore } from 'pinia'
import subjectApi from '@/api/subject'

export const useExamStore = defineStore('exam', {
  // 1. 状态定义
  state: () => ({
    subjects: []
  }),

  // 2. Getter 逻辑迁移
  getters: {
    // 同样采用返回函数的模式以支持传参
    subjectEnumFormat: (state) => {
      return (key) => {
        const item = state.subjects.find(s => s.id === key)
        return item ? `${item.name} ( ${item.levelName} )` : null
      }
    }
  },

  // 3. 异步逻辑直接写在 actions 中
  actions: {
    async initSubject() {
      try {
        const re = await subjectApi.list()
        // 直接赋值，不再需要 commit
        this.subjects = re.response
      } catch (error) {
        console.error('初始化科目失败:', error)
      }
    }

    // 或者保持原有的 Promise 写法：
    /*
    initSubject() {
      return subjectApi.list().then(re => {
        this.subjects = re.response
      })
    }
    */
  }
})