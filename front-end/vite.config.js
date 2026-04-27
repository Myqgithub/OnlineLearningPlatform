import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 导入对应包
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import ElementPlus from 'unplugin-element-plus/vite'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver({ importStyle: 'sass' })],
    }),
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'sass' })],
    }),

    // 按需定制主题配置
    ElementPlus({
      useSource: true,
    }),
  ],

  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },

  css: {
    preprocessorOptions: {
      scss: {
        // 自动导入定制化样式文件进行样式覆盖
        additionalData: `
          @use "@/assets/css/index.scss" as *;
        `,
      }
    }
  },

  // ==================== 新增：开发服务器代理配置 ====================
  server: {
    port: 5173,                    // 你的前端端口（保持不变）
    open: false,                   // 是否自动打开浏览器，可自行修改为 true
    proxy: {
      // 所有以 /api 开头的请求全部转发到后端 Spring Boot
      '/api': {
        target: 'http://localhost:8080',   // ← 请确认你的后端端口（通常是 8080）
        changeOrigin: true,                // 必须，解决跨域主机头问题
        secure: false,                     // 如果后端使用 https 则改为 true
        // 可选：打印代理日志，方便调试
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('proxy error', err);
          });
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('正在代理请求:', req.method, req.url, '→', proxyReq.path);
          });
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('代理响应状态:', proxyRes.statusCode, req.url);
          });
        }
      }
    }
  }
})