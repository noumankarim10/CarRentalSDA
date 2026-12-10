import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Dev: http://localhost:5173 proxies /api -> Spring Boot on :8080.
// Build: output goes into the backend's static folder so Spring Boot serves the app on :8080.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } } },
  build: { outDir: '../backend/src/main/resources/static', emptyOutDir: true },
});
