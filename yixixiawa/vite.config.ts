import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { resolve } from 'path';
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  // 添加 base 路径，根据你的部署路径调整
  base: '/',

  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],

  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    // 使用新的 rollup 配置方式
    rollupOptions: {
      output: {
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
        assetFileNames: (assetInfo) => {
          // 使用 assetInfo.names?.[0] 或 assetInfo.originalFileNames?.[0] 替代 name
          const fileName = assetInfo.names?.[0] || assetInfo.originalFileNames?.[0] || 'unknown'
          const info = fileName.split('.')
          const extType = info[info.length - 1]

          if (/\.(png|jpe?g|gif|svg|webp|ico)(\?.*)?$/i.test(fileName)) {
            return `assets/img/[name]-[hash][extname]`
          }
          if (/\.(woff2?|eot|ttf|otf)(\?.*)?$/i.test(fileName)) {
            return `assets/fonts/[name]-[hash][extname]`
          }
          if (/\.css$/i.test(extType)) {
            return `assets/css/[name]-[hash][extname]`
          }
          return `assets/[name]-[hash][extname]`
        }
      }
    }
  },

  server: {
    host: '0.0.0.0',
    port: 23357,
    allowedHosts: ['yixixiawa.top', 'localhost'],
    cors: true,
    // 移除代理配置，让前端直接请求后端
  },

  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
    }
  }
});