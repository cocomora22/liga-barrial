package edu.uio.ligabarrial.jugador.soap;

import jakarta.xml.bind.annotation.XmlType;

/**
 * JavaBean que viaja en la respuesta SOAP (constructor vacío + getters/setters, como pide JAXB).
 * La fecha va como texto AAAA-MM-DD para que el WSDL sea simple.
 */
@XmlType(name = "jugador", propOrder = {"id", "codigo", "nombre", "cedula", "fechaNacimiento",
        "numeroCamiseta", "estado", "equipoId", "equipoNombre"})
public class JugadorSoap {

    private Long id;
    private String codigo;
    private String nombre;
    private String cedula;
    private String fechaNacimiento;
    private Integer numeroCamiseta;
    private String estado;
    private Long equipoId;
    private String equipoNombre;

    public JugadorSoap() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public Integer getNumeroCamiseta() { return numeroCamiseta; }
    public void setNumeroCamiseta(Integer numeroCamiseta) { this.numeroCamiseta = numeroCamiseta; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }
    public String getEquipoNombre() { return equipoNombre; }
    public void setEquipoNombre(String equipoNombre) { this.equipoNombre = equipoNombre; }
}
