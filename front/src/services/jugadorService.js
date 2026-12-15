import api from "./api";

// CRUD de /api/v1/jugadores. Los componentes solo usan estas funciones.
const RUTA = "/jugadores";

export const listarJugadores = async () => (await api.get(RUTA)).data;
export const obtenerJugador = async (id) => (await api.get(`${RUTA}/${id}`)).data;
export const crearJugador = async (datos) => (await api.post(RUTA, datos)).data; // 201
export const actualizarJugador = async (id, datos) => (await api.put(`${RUTA}/${id}`, datos)).data; // 200
export const eliminarJugador = async (id) => {
  await api.delete(`${RUTA}/${id}`); // 204
};
