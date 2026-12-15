package edu.uio.ligabarrial.jugador.soap;

import edu.uio.ligabarrial.comun.RecursoNoEncontradoException;
import edu.uio.ligabarrial.jugador.JugadorResponse;
import edu.uio.ligabarrial.jugador.JugadorService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import org.springframework.stereotype.Component;

/**
 * Servicio SOAP (JAX-WS) publicado con Apache CXF en /ws/jugadores  (WSDL: /ws/jugadores?wsdl).
 * NO repite lógica: llama al MISMO JugadorService que usa el controller REST.
 */
@Component
@WebService(serviceName = "JugadorSoapService", portName = "JugadorSoapPort", targetNamespace = JugadorSoapService.NS)
public class JugadorSoapService {

    public static final String NS = "http://soap.ligabarrial.uio.edu/";

    private final JugadorService jugadorService;

    public JugadorSoapService(JugadorService jugadorService) {
        this.jugadorService = jugadorService;
    }

    @WebMethod(operationName = "consultarJugadorPorCodigo")
    @WebResult(name = "jugador")
    public JugadorSoap consultarJugadorPorCodigo(@WebParam(name = "codigo") String codigo) throws JugadorNoEncontradoFault {
        if (codigo == null || codigo.isBlank()) {
            throw new JugadorNoEncontradoFault("El código es obligatorio",
                    new ErrorSoap("CODIGO_VACIO", "Envíe un código con el formato JUG-0001"));
        }
        try {
            return aSoap(jugadorService.buscarPorCodigo(codigo));
        } catch (RecursoNoEncontradoException e) {
            throw new JugadorNoEncontradoFault(e.getMessage(), new ErrorSoap("JUGADOR_NO_ENCONTRADO", e.getMessage()));
        }
    }

    private JugadorSoap aSoap(JugadorResponse r) {
        JugadorSoap s = new JugadorSoap();
        s.setId(r.id());
        s.setCodigo(r.codigo());
        s.setNombre(r.nombre());
        s.setCedula(r.cedula());
        s.setFechaNacimiento(r.fechaNacimiento().toString());
        s.setNumeroCamiseta(r.numeroCamiseta());
        s.setEstado(r.estado());
        s.setEquipoId(r.equipoId());
        s.setEquipoNombre(r.equipoNombre());
        return s;
    }
}
