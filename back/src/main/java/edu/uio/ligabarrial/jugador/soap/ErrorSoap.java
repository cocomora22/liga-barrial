package edu.uio.ligabarrial.jugador.soap;

/** Detalle que viaja dentro del <detail> del SOAP Fault. */
public class ErrorSoap {

    private String codigo;
    private String mensaje;

    public ErrorSoap() {
    }

    public ErrorSoap(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
