package es.sescam.servidor.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Regla de seguimiento periódico definida por un médico a partir de una solicitud
 * de prueba (CU-07). Es una clase de datos sin lógica de negocio.
 */
public class ReglaSeguimiento {

    private Long id;
    private Long solicitudId;
    private Long pacienteId;
    private Long doctorId;
    private Long tipoPruebaId;
    private Periodicidad periodicidad;
    private int numeroSeguimientos;
    private LocalDate fechaInicio;
    private EstadoReglaSeguimiento estado;
    private String usuarioCreador;
    private Instant fechaCreacion;

    public ReglaSeguimiento() {
    }

    public ReglaSeguimiento(Long id, Long solicitudId, Long pacienteId, Long doctorId,
            Long tipoPruebaId, Periodicidad periodicidad, int numeroSeguimientos,
            LocalDate fechaInicio, EstadoReglaSeguimiento estado, String usuarioCreador,
            Instant fechaCreacion) {
        this.id = id;
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.doctorId = doctorId;
        this.tipoPruebaId = tipoPruebaId;
        this.periodicidad = periodicidad;
        this.numeroSeguimientos = numeroSeguimientos;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
        this.usuarioCreador = usuarioCreador;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public Long getTipoPruebaId() { return tipoPruebaId; }
    public void setTipoPruebaId(Long tipoPruebaId) { this.tipoPruebaId = tipoPruebaId; }
    public Periodicidad getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(Periodicidad periodicidad) { this.periodicidad = periodicidad; }
    public int getNumeroSeguimientos() { return numeroSeguimientos; }
    public void setNumeroSeguimientos(int numeroSeguimientos) { this.numeroSeguimientos = numeroSeguimientos; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public EstadoReglaSeguimiento getEstado() { return estado; }
    public void setEstado(EstadoReglaSeguimiento estado) { this.estado = estado; }
    public String getUsuarioCreador() { return usuarioCreador; }
    public void setUsuarioCreador(String usuarioCreador) { this.usuarioCreador = usuarioCreador; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Instant fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
