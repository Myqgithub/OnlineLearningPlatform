import { createPinia } from 'pinia'

const pinia = createPinia()

// 以后如果需要持久化存储，可以在这里安装插件
// import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
// pinia.use(piniaPluginPersistedstate)

export default pinia