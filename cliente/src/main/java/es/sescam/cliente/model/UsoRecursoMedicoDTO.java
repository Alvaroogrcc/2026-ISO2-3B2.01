package es.sescam.cliente.model;

/**
 * Agregado de uso de recursos por tipo de prueba para un médico (CU-11).
 */
public class UsoRecursoMedicoDTO {

    private String tipoPrueba;
    private String recurso;
    private long cantidadSolicitudes;
    private long duracionTotalMinutos;

    public UsoRecursoMedicoDTO() {
    }

    public UsoRecursoMedicoDTO(String tipoPrueba, String recurso, long cantidadSolicitudes,
                               long duracionTotalMinutos) {
        this.tipoPrueba = tipoPrueba;
        this.recurso = recurso;
        this.cantidadSolicitudes = cantidadSolicitudes;
        this.duracionTotalMinutos = duracionTotalMinutos;
    }

    public String getTipoPrueba() {
        return tipoPrueba;
    }

    public void setTipoPrueba(String tipoPrueba) {
        this.tipoPrueba = tipoPrueba;
    }

    public String getRecurso() {
        return recurso;
    }

    public void setRecurso(String recurso) {
        this.recurso = recurso;
    }

    public long getCantidadSolicitudes() {
        return cantidadSolicitudes;
    }

    public void setCantidadSolicitudes(long cantidadSolicitudes) {
        this.cantidadSolicitudes = cantidadSolicitudes;
    }

    public long getDuracionTotalMinutos() {
        return duracionTotalMinutos;
    }

    public void setDuracionTotalMinutos(long duracionTotalMinutos) {
        this.duracionTotalMinutos = duracionTotalMinutos;
    }
}
