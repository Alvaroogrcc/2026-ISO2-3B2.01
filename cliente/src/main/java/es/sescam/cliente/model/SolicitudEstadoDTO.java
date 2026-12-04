package es.sescam.cliente.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Estado de tramitación de una solicitud de prueba para el cliente (CU-08).
 */
public class SolicitudEstadoDTO {

    private Long solicitudId;
    private Long pacienteId;
    private String pacienteNombre;
    private Long tipoPruebaId;
    private String tipoPruebaNombre;
    private PrioridadSolicitud prioridad;
    private EstadoSolicitud estado;
    private Instant fechaSolicitud;
    private Long citaId;
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private String estadoCita;

    /**
     * Crea un estado de solicitud vacío.
     */
    public SolicitudEstadoDTO() {
    }

    /**
     * Crea un estado de solicitud con todos sus datos.
     *
     * @param solicitudId identificador de la solicitud
     * @param pacienteId identificador del paciente
     * @param pacienteNombre nombre del paciente
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param prioridad prioridad de la solicitud
     * @param estado estado de tramitación
     * @param fechaSolicitud fecha de la solicitud
     * @param citaId identificador de la cita
     * @param fechaCita fecha de la cita
     * @param horaCita hora de la cita
     * @param estadoCita estado de la cita
     */
    public SolicitudEstadoDTO(Long solicitudId, Long pacienteId, String pacienteNombre,
                              Long tipoPruebaId, String tipoPruebaNombre,
                              PrioridadSolicitud prioridad, EstadoSolicitud estado,
                              Instant fechaSolicitud, Long citaId, LocalDate fechaCita,
                              LocalTime horaCita, String estadoCita) {
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.pacienteNombre = pacienteNombre;
        this.tipoPruebaId = tipoPruebaId;
        this.tipoPruebaNombre = tipoPruebaNombre;
        this.prioridad = prioridad;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
        this.citaId = citaId;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.estadoCita = estadoCita;
    }

    public Long getSolicitudId() { return solicitudId; }
    public void setSolicitudId(Long solicitudId) { this.solicitudId = solicitudId; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public String getPacienteNombre() { return pacienteNombre; }
    public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }
    public Long getTipoPruebaId() { return tipoPruebaId; }
    public void setTipoPruebaId(Long tipoPruebaId) { this.tipoPruebaId = tipoPruebaId; }
    public String getTipoPruebaNombre() { return tipoPruebaNombre; }
    public void setTipoPruebaNombre(String tipoPruebaNombre) { this.tipoPruebaNombre = tipoPruebaNombre; }
    public PrioridadSolicitud getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadSolicitud prioridad) { this.prioridad = prioridad; }
    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud estado) { this.estado = estado; }
    public Instant getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(Instant fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public Long getCitaId() { return citaId; }
    public void setCitaId(Long citaId) { this.citaId = citaId; }
    public LocalDate getFechaCita() { return fechaCita; }
    public void setFechaCita(LocalDate fechaCita) { this.fechaCita = fechaCita; }
    public LocalTime getHoraCita() { return horaCita; }
    public void setHoraCita(LocalTime horaCita) { this.horaCita = horaCita; }
    public String getEstadoCita() { return estadoCita; }
    public void setEstadoCita(String estadoCita) { this.estadoCita = estadoCita; }
}
