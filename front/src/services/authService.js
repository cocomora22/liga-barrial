import api from "./api";
import { guardarUsuario, limpiarSesion } from "./sesion";

/** POST /auth/login -> el back crea la HttpSession y responde { id, username, nombre, rol } */
export async function login(username, password) {
  const { data } = await api.post("/auth/login", { username, password });
  guardarUsuario(data);
  return data;
}

/** GET /auth/me -> usuario de la sesión, o null si responde 401. */
export async function usuarioDeLaSesion() {
  try {
    const { data } = await api.get("/auth/me");
    guardarUsuario(data);
    return data;
  } catch (error) {
    if (error.response?.status === 401) {
      limpiarSesion();
      return null;
    }
    throw error;
  }
}

/** POST /auth/logout -> 204, el back invalida la sesión. */
export async function logout() {
  try {
    await api.post("/auth/logout");
  } finally {
    limpiarSesion();
  }
}
