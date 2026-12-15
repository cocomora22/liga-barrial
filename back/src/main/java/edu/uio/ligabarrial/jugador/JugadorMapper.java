package edu.uio.ligabarrial.jugador;

/** Convierte entre DTO y entidad (así el controller nunca ve la entidad). */
final class JugadorMapper {

    private JugadorMapper() {
    }

    static JugadorResponse aResponse(Jugador j) {
        return new JugadorResponse(
                j.getId(), j.getCodigo(), j.getNombre(), j.getCedula(), j.getFechaNacimiento(),
                j.getNumeroCamiseta(), j.getEstado(), j.getEquipo().getId(), j.getEquipo().getNombre());
    }

    static void copiar(JugadorRequest r, Jugador j, Equipo equipo) {
        j.setCodigo(r.codigo().trim().toUpperCase());
        j.setNombre(r.nombre().trim());
        j.setCedula(r.cedula().trim());
        j.setFechaNacimiento(r.fechaNacimiento());
        j.setNumeroCamiseta(r.numeroCamiseta());
        j.setEstado(r.estado());
        j.setEquipo(equipo);
    }
}
