import { URL, fileURLToPath } from 'node:url';
import { readFileSync } from 'node:fs';
import tailwindcss from '@tailwindcss/vite';
import viteReact from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

import { tanstackRouter } from '@tanstack/router-plugin/vite';

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    tanstackRouter({
      target: 'react',
      autoCodeSplitting: true,
    }),
    viteReact(),
    tailwindcss(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    https: {
      cert: readFileSync('../192.168.18.20.pem'),
      key: readFileSync('../192.168.18.20-key.pem'),
    },
    cors: {
      origin: [
        'http://localhost:8080',
        'https://localhost:8080',
        'http://192.168.18.20:8080',
        'https://192.168.18.20:8080',
      ],
    },
  },
  build: {
    manifest: true,
    modulePreload: {
      polyfill: false,
    },
    rollupOptions: {
      input: './src/main.tsx',
      jsx: 'react-jsx',
    },
  },
});
