package es.sescam.cliente.model;

/**
 * Resumen de adherencia de seguimientos para un médico (CU-11).
 */
public class AdherenciaSeguimientoMedicoDTO {

    private String estadoSeguimiento;
    private long cantidad;

    public AdherenciaSeguimientoMedicoDTO() {
    }

    public AdherenciaSeguimientoMedicoDTO(String estadoSeguimiento, long cantidad) {
        this.estadoSeguimiento = estadoSeguimiento;
        this.cantidad = cantidad;
    }

    public String getEstadoSeguimiento() {
        return estadoSeguimiento;
    }

    public void setEstadoSeguimiento(String estadoSeguimiento) {
        this.estadoSeguimiento = estadoSeguimiento;
    }

    public long getCantidad() {
        return cantidad;
    }

    public void setCantidad(long cantidad) {
        this.cantidad = cantidad;
    }
}
