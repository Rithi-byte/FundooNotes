import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The React app runs on port 5173; the Spring Boot backend runs on 8080
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true
  }
});
