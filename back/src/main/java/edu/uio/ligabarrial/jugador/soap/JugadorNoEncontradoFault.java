package edu.uio.ligabarrial.jugador.soap;

import jakarta.xml.ws.WebFault;

/**
 * Excepción declarada en la operación SOAP. JAX-WS la convierte en un SOAP Fault
 * (<soap:Fault><faultstring>...</faultstring><detail><JugadorNoEncontrado>...).
 */
@WebFault(name = "JugadorNoEncontrado", targetNamespace = JugadorSoapService.NS)
public class JugadorNoEncontradoFault extends Exception {

    private final ErrorSoap faultInfo;

    public JugadorNoEncontradoFault(String mensaje, ErrorSoap faultInfo) {
        super(mensaje);
        this.faultInfo = faultInfo;
    }

    public ErrorSoap getFaultInfo() {
        return faultInfo;
    }
}
