import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite dev server на порту 5173: саме ця адреса дозволена в CORS бекенду
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    strictPort: true,
  },
})
