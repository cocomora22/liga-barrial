/**
 * Validación REACTIVA del formulario (se ejecuta en cada cambio).
 * Son las mismas reglas que Bean Validation en JugadorRequest; el back vuelve a validar
 * porque el front se puede saltar (Insomnia, Postman...).
 * Devuelve { campo: mensaje } solo con los campos que tienen error.
 */
export function validarJugador(f) {
  const e = {};
  const hoy = new Date().toISOString().slice(0, 10);

  if (!f.codigo.trim()) e.codigo = "El código es obligatorio";
  else if (!/^JUG-\d{4}$/.test(f.codigo.trim().toUpperCase())) e.codigo = "Formato JUG-0001";

  if (!f.nombre.trim()) e.nombre = "El nombre es obligatorio";
  else if (f.nombre.trim().length < 3 || f.nombre.trim().length > 100) e.nombre = "Entre 3 y 100 caracteres";

  if (!f.cedula.trim()) e.cedula = "La cédula es obligatoria";
  else if (!/^\d{10}$/.test(f.cedula.trim())) e.cedula = "Debe tener exactamente 10 dígitos";

  if (!f.fechaNacimiento) e.fechaNacimiento = "La fecha de nacimiento es obligatoria";
  else if (f.fechaNacimiento >= hoy) e.fechaNacimiento = "Debe ser anterior a hoy";

  if (f.numeroCamiseta === "") e.numeroCamiseta = "El número de camiseta es obligatorio";
  else if (!Number.isInteger(Number(f.numeroCamiseta)) || Number(f.numeroCamiseta) < 1 || Number(f.numeroCamiseta) > 99)
    e.numeroCamiseta = "Entero entre 1 y 99";

  if (!["HABILITADO", "SANCIONADO"].includes(f.estado)) e.estado = "Seleccione un estado";

  if (!f.equipoId) e.equipoId = "Seleccione un equipo";

  return e;
}
