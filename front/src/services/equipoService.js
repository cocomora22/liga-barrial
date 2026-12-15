import api from "./api";

/** GET /api/v1/equipos -> [{ id, nombre, maxJugadores, inscritos }] para el select */
export const listarEquipos = async () => (await api.get("/equipos")).data;
