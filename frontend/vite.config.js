import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // In the devcontainer (DEVCONTAINER is set in its Dockerfile) listen on every interface, so the port forwarded
  // to the laptop can reach Vite. Elsewhere keep Vite's default, localhost only.
  server: { host: process.env.DEVCONTAINER === 'true' ? true : undefined, port: 5173, proxy: { '/api': 'http://localhost:8080' } },
  test: { include: ['src/**/*.test.js'] },
});
