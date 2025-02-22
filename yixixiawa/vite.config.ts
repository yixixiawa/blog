import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  server:{
    port: 23356,
  },
  resolve: {
    alias: {
      '@': '/src',
    },
  },
});