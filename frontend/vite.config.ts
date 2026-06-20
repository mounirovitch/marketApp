import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Le frontend tourne sur http://localhost:5173 (origine autorisee cote backend, cf. WebConfig).
// Les appels API ciblent VITE_API_URL (defaut http://localhost:8080) — voir src/api/client.ts.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
  },
});
