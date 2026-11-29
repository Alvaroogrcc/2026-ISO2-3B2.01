package es.sescam.cliente.model;

import java.time.Instant;

/**
 * Copia de una incidencia documentada durante la realización de una prueba
 * (CU-10) para viajar por la API del cliente.
 * <p>
 * Conserva los identificadores de la cita, la solicitud de prueba y el paciente
 * a los que queda vinculada, sin importar clases del servidor.
 * </p>
 */
public class IncidenciaDTO {

    private Long id;
    private Long citaId;
    private Long solicitudId;
    private Long pacienteId;
    private String descripcion;
    private Instant fechaHora;

    /**
     * Crea una incidencia vacía.
     */
    public IncidenciaDTO() {
    }

    /**
     * Crea una incidencia con todos sus datos.
     *
     * @param id identificador de la incidencia
     * @param citaId identificador de la cita
     * @param solicitudId identificador de la solicitud de prueba
     * @param pacienteId identificador del paciente
     * @param descripcion descripción de la incidencia
     * @param fechaHora fecha y hora en que se documentó
     */
    public IncidenciaDTO(Long id, Long citaId, Long solicitudId, Long pacienteId,
                         String descripcion, Instant fechaHora) {
        this.id = id;
        this.citaId = citaId;
        this.solicitudId = solicitudId;
        this.pacienteId = pacienteId;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
    }

    /** @return identificador de la incidencia */
    public Long getId() {
        return id;
    }

    /** @param id identificador de la incidencia */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return identificador de la cita */
    public Long getCitaId() {
        return citaId;
    }

    /** @param citaId identificador de la cita */
    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    /** @return identificador de la solicitud de prueba */
    public Long getSolicitudId() {
        return solicitudId;
    }

    /** @param solicitudId identificador de la solicitud de prueba */
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    /** @return identificador del paciente */
    public Long getPacienteId() {
        return pacienteId;
    }

    /** @param pacienteId identificador del paciente */
    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    /** @return descripción de la incidencia */
    public String getDescripcion() {
        return descripcion;
    }

    /** @param descripcion descripción de la incidencia */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return fecha y hora en que se documentó */
    public Instant getFechaHora() {
        return fechaHora;
    }

    /** @param fechaHora fecha y hora en que se documentó */
    public void setFechaHora(Instant fechaHora) {
        this.fechaHora = fechaHora;
    }
}
