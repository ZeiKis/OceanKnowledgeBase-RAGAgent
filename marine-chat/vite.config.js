// 导入 Node.js 文件路径处理模块
import { fileURLToPath, URL } from 'node:url'
// 导入 Vite 配置函数
import { defineConfig } from 'vite'
// 导入 Vue 插件
import vue from '@vitejs/plugin-vue'

// 导出配置
export default defineConfig({
  // 插件列表：Vite 会按顺序应用这些插件
  plugins: [
    vue()  // 启用 Vue 单文件组件支持
  ],
  
  // 路径解析配置
  resolve: {
    // 别名配置：简化导入路径
    alias: {
      // @ 符号指向 src 目录
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  
  // 开发服务器配置
  server: {
    // 服务器端口
    port: 5173,
    
    // 代理配置：解决开发环境跨域问题
    proxy: {
      // 匹配所有以 /ai 开头的请求
      '/ai': {
        // 目标服务器地址
        target: 'http://localhost:9090',
        
        // 修改请求源，解决跨域
        // 设置为 true 后，请求头中的 Origin 会变成 target 的地址
        changeOrigin: true,
        
        // 重写路径：保持原路径不变
        // 如果不需要重写，可以省略或直接写 (path) => path
        rewrite: (path) => path
      },
      // 代理所有后端接口
      '/api': {
        target: 'http://localhost:9090',
        changeOrigin: true,
        secure: false,
        rewrite: (path) => path
      }
    }
  }
})