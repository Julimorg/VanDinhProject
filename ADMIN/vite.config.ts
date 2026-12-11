import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

export default defineConfig(({ command }) => ({
  plugins: [react()],
  base: './',
  esbuild: {
    // Xoa toan bo console.*/debugger khoi build production, tranh lo du lieu
    // qua DevTools console o moi truong thuc dung. Van giu nguyen khi chay
    // `vite dev` (moi truong dev can log de debug).
    drop: command === 'build' ? ['console', 'debugger'] : [],
  },
  build: {
    chunkSizeWarningLimit: 1000,
    rollupOptions: {
      output: {
        manualChunks: {
          antd: ['antd'],
          mui: ['@mui/material', '@mui/icons-material'],
          vendor: ['react', 'react-dom'],
        },
      },
    },
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src') // alias @ trỏ về thư mục src
    }
  },
  // define: {
  //   global: 'globalThis',
  // },
}))
