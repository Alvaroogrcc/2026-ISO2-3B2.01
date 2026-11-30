package es.sescam.cliente.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Copia simplificada de la regla de seguimiento aplicada por el médico (CU-07).
 */
public class ReglaSeguimientoDTO {

    private Long id;
    private Long solicitudId;
    private Long pacienteId;
    private Long doctorId;
    private Long tipoPruebaId;
    private PeriodicidadDTO periodicidad;
    private int numeroSeguimientos;
    private LocalDate fechaInicio;
    private String estado;
    private String usuarioCreador;
    private Instant fechaCreacion;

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
    public PeriodicidadDTO getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(PeriodicidadDTO periodicidad) { this.periodicidad = periodicidad; }
    public int getNumeroSeguimientos() { return numeroSeguimientos; }
    public void setNumeroSeguimientos(int numeroSeguimientos) { this.numeroSeguimientos = numeroSeguimientos; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getUsuarioCreador() { return usuarioCreador; }
    public void setUsuarioCreador(String usuarioCreador) { this.usuarioCreador = usuarioCreador; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(Instant fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
