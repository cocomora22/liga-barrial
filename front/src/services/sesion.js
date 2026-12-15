// Copia local del usuario autenticado ({ id, username, nombre, rol }), SIN contraseña.
// La sesión real es la HttpSession del back (cookie JSESSIONID, http-only).
const CLAVE = "usuario";

export const guardarUsuario = (u) => localStorage.setItem(CLAVE, JSON.stringify(u));
export const limpiarSesion = () => localStorage.removeItem(CLAVE);

export function obtenerUsuario() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE));
  } catch {
    return null;
  }
}

export const estaAutenticado = () => obtenerUsuario() !== null;
export const esAdministrador = () => obtenerUsuario()?.rol === "ADMINISTRADOR";
