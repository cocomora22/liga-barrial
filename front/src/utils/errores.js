/** Mensaje legible a partir de un error de axios (usa el ApiError del back). */
export function mensajeError(error) {
  const r = error?.response;
  if (!r) return "No se pudo conectar con el servidor. ¿Está levantado el back (puerto 8080)?";
  const mensaje = r.data?.mensaje ?? "Error inesperado";
  return `${r.status} · ${mensaje}`;
}

/** Errores por campo que devuelve el back en un 400 ({ campo: mensaje }). */
export const erroresDeCampo = (error) => error?.response?.data?.errores ?? {};
