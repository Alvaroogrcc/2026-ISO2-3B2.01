package es.sescam.servidor.model;

/**
 * Resumen de adherencia de seguimientos para un médico (CU-11).
 */
public class AdherenciaSeguimientoMedico {

    private String estadoSeguimiento;
    private long cantidad;

    public AdherenciaSeguimientoMedico() {
    }

    public AdherenciaSeguimientoMedico(String estadoSeguimiento, long cantidad) {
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
