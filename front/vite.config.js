import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// El front corre en http://localhost:5173. El PROXY reenvía /api y /ws al back (8080):
// para el navegador todo es el mismo origen, así la cookie JSESSIONID viaja sin configurar CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      "/api": "http://localhost:8080",
      "/ws": "http://localhost:8080",
    },
  },
});
