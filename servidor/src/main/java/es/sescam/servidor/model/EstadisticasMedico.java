package es.sescam.servidor.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Estadísticas personales de un médico (CU-11).
 * <p>
 * Incluye tiempos de espera de sus solicitudes, uso de recursos asociado a sus
 * pruebas y adherencia de pacientes al seguimiento, filtradas por periodo.
 * Modelo de datos sin lógica de negocio.
 * </p>
 */
public class EstadisticasMedico {

    private Long doctorId;
    private String doctorNombre;
    private LocalDate desde;
    private LocalDate hasta;
    private long totalSolicitudes;
    private long solicitudesConEspera;
    private double tiempoEsperaMedioDias;
    private List<UsoRecursoMedico> usoRecursos = new ArrayList<>();
    private long totalSeguimientos;
    private long seguimientosAdheridos;
    private double porcentajeAdherencia;
    private List<AdherenciaSeguimientoMedico> adherenciaPorEstado = new ArrayList<>();

    public EstadisticasMedico() {
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorNombre() {
        return doctorNombre;
    }

    public void setDoctorNombre(String doctorNombre) {
        this.doctorNombre = doctorNombre;
    }

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }

    public long getTotalSolicitudes() {
        return totalSolicitudes;
    }

    public void setTotalSolicitudes(long totalSolicitudes) {
        this.totalSolicitudes = totalSolicitudes;
    }

    public long getSolicitudesConEspera() {
        return solicitudesConEspera;
    }

    public void setSolicitudesConEspera(long solicitudesConEspera) {
        this.solicitudesConEspera = solicitudesConEspera;
    }

    public double getTiempoEsperaMedioDias() {
        return tiempoEsperaMedioDias;
    }

    public void setTiempoEsperaMedioDias(double tiempoEsperaMedioDias) {
        this.tiempoEsperaMedioDias = tiempoEsperaMedioDias;
    }

    public List<UsoRecursoMedico> getUsoRecursos() {
        return usoRecursos;
    }

    public void setUsoRecursos(List<UsoRecursoMedico> usoRecursos) {
        this.usoRecursos = usoRecursos == null ? new ArrayList<>() : new ArrayList<>(usoRecursos);
    }

    public long getTotalSeguimientos() {
        return totalSeguimientos;
    }

    public void setTotalSeguimientos(long totalSeguimientos) {
        this.totalSeguimientos = totalSeguimientos;
    }

    public long getSeguimientosAdheridos() {
        return seguimientosAdheridos;
    }

    public void setSeguimientosAdheridos(long seguimientosAdheridos) {
        this.seguimientosAdheridos = seguimientosAdheridos;
    }

    public double getPorcentajeAdherencia() {
        return porcentajeAdherencia;
    }

    public void setPorcentajeAdherencia(double porcentajeAdherencia) {
        this.porcentajeAdherencia = porcentajeAdherencia;
    }

    public List<AdherenciaSeguimientoMedico> getAdherenciaPorEstado() {
        return adherenciaPorEstado;
    }

    public void setAdherenciaPorEstado(List<AdherenciaSeguimientoMedico> adherenciaPorEstado) {
        this.adherenciaPorEstado = adherenciaPorEstado == null ? new ArrayList<>()
                : new ArrayList<>(adherenciaPorEstado);
    }
}
