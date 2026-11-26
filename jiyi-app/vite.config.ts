import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

// h5 开发时把 /api 代理到后端，省得配跨域；小程序那边只能直连，地址写在 request.ts 里
export default defineConfig({
  plugins: [uni()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
