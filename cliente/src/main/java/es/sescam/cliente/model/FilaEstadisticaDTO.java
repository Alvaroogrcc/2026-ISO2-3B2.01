package es.sescam.cliente.model;

/**
 * Fila de una estadística global para el cliente (CU-21).
 */
public class FilaEstadisticaDTO {

    private String modulo;
    private String rol;
    private String tipoPrueba;
    private String estado;
    private long cantidad;

    /**
     * Crea una fila vacía.
     */
    public FilaEstadisticaDTO() {
    }

    /**
     * Crea una fila con todos sus datos.
     *
     * @param modulo módulo del sistema
     * @param rol rol aplicable
     * @param tipoPrueba tipo de prueba aplicable
     * @param estado estado aplicable
     * @param cantidad cantidad agregada
     */
    public FilaEstadisticaDTO(String modulo, String rol, String tipoPrueba, String estado,
                              long cantidad) {
        this.modulo = modulo;
        this.rol = rol;
        this.tipoPrueba = tipoPrueba;
        this.estado = estado;
        this.cantidad = cantidad;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getTipoPrueba() {
        return tipoPrueba;
    }

    public void setTipoPrueba(String tipoPrueba) {
        this.tipoPrueba = tipoPrueba;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public long getCantidad() {
        return cantidad;
    }

    public void setCantidad(long cantidad) {
        this.cantidad = cantidad;
    }
}
