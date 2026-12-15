import axios from "axios";
import { limpiarSesion } from "./sesion";

// Cliente HTTP único. Las rutas son relativas (/api/v1/...): el proxy de Vite las envía al back.
const api = axios.create({
  baseURL: "/api/v1",
  headers: { "Content-Type": "application/json" },
});

// Interceptor de respuesta: si el back responde 401 (sin sesión o expiró) -> al login.
api.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    const esAuth = error.config?.url?.startsWith("/auth/");
    if (error.response?.status === 401 && !esAuth) {
      limpiarSesion();
      window.location.replace("/login?expirada=1");
    }
    return Promise.reject(error);
  }
);

export default api;
