import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  base: '/home/',
  build: {
    outDir: '../src/main/resources/static/home',
    emptyOutDir: true,
  },
  server: {
    proxy: {
      '/gateways': 'http://localhost:8080',
      '/lights': 'http://localhost:8080',
      '/state': 'http://localhost:8080',
    },
  },
});
