import api from "./api";

/** GET /api/v1/equipos -> [{ id, nombre, maxJugadores, inscritos }] para el select */
export const listarEquipos = async () => (await api.get("/equipos")).data;

/** POST /api/v1/equipos { nombre, maxJugadores } -> 201 */
export const crearEquipo = async (datos) => (await api.post("/equipos", datos)).data;
