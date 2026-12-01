package es.sescam.servidor.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Vista del estado de tramitación de una solicitud de prueba para el médico
 * (CU-08).
 * <p>
 * Resume la solicitud, el paciente, la prueba, la prioridad y el estado, junto
 * con la cita asociada cuando consta. Es un modelo de lectura sin lógica.
 * </p>
 */
public class SolicitudEstado {

    private Long solicitudId;
    private Long pacienteId;
    private String pacienteNombre;
    private Long tipoPruebaId;
    private String tipoPruebaNombre;
    private Prioridad prioridad;
    private EstadoSolicitud estado;
    private Instant fechaSolicitud;
    private Long citaId;
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private String estadoCita;

    /**
     * Crea una vista de estado de solicitud vacía.
     */
    public SolicitudEstado() {
    }

    /**
     * Crea una vista de estado de solicitud con todos sus datos.
     *
     * @param solicitudId identificador de la solicitud
     * @param pacienteId identificador del paciente
     * @param pacienteNombre nombre del paciente
     * @param tipoPruebaId identificador del tipo de prueba
     * @param tipoPruebaNombre nombre del tipo de prueba
     * @param prioridad prioridad de la solicitud
     * @param estado estado de tramitación
     * @param fechaSolicitud fecha de la solicitud
     * @param citaId identificador de la cita, o {@code null}
     * @param fechaCita fecha de la cita, o {@code null}
     * @param horaCita hora de la cita, o {@code null}
     * @param estadoCita estado de la cita, o {@code null}
     */
    public SolicitudEstado(Long solicitudId, Long pacienteId, String pacienteNombre,
                           Long tipoPruebaId, String tipoPruebaNombre, Prioridad prioridad,
                           EstadoSolicitud estado, Instant fechaSolicitud, Long citaId,
                           LocalDate fechaCita, LocalTime horaCita, String estadoCita) {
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
    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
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
