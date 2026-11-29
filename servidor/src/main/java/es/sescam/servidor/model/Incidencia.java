package es.sescam.servidor.model;

import java.time.Instant;

/**
 * Incidencia documentada durante la realización de una prueba (CU-10).
 * <p>
 * Queda vinculada a la cita, a la solicitud de prueba (prueba) y al paciente,
 * para poder localizarla desde cualquiera de esos tres ejes. Es una clase de
 * datos sin lógica de negocio.
 * </p>
 */
public class Incidencia {

    private Long id;
    private Long citaId;
    private Long solicitudId;
    private Long pacienteId;
    private String descripcion;
    private Instant fechaHora;

    /**
     * Crea una incidencia vacía.
     */
    public Incidencia() {
    }

    /**
     * Crea una incidencia con todos sus datos.
     *
     * @param id identificador interno de la incidencia
     * @param citaId identificador de la cita en la que se documentó
     * @param solicitudId identificador de la solicitud de prueba realizada
     * @param pacienteId identificador del paciente afectado
     * @param descripcion descripción de la incidencia
     * @param fechaHora fecha y hora en que se documentó
     */
    public Incidencia(Long id, Long citaId, Long solicitudId, Long pacienteId,
                      String descripcion, Instant fechaHora) {
        this.id = id;
        this.citaId = citaId;
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Instant fechaHora) {
        this.fechaHora = fechaHora;
    }
}
