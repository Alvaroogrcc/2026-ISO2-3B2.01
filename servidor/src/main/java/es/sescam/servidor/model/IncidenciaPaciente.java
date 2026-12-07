package es.sescam.servidor.model;

import java.time.Instant;

/**
 * Incidencia registrada por un paciente sobre el servicio (CU-04).
 * <p>
 * Es una clase de datos sin lógica de negocio. El identificador actúa como
 * número de seguimiento de la incidencia.
 * </p>
 */
public class IncidenciaPaciente {

    private Long id;
    private Long pacienteId;
    private Long solicitudId;
    private String categoria;
    private String descripcion;
    private EstadoIncidencia estado;
    private Instant fechaRegistro;

    /**
     * Crea una incidencia vacía.
     */
    public IncidenciaPaciente() {
    }

    /**
     * Crea una incidencia con todos sus datos.
     *
     * @param id identificador y número de seguimiento
     * @param pacienteId identificador del paciente que registra la incidencia
     * @param solicitudId identificador de la solicitud o prueba relacionada, si aplica
     * @param categoria categoría de la incidencia
     * @param descripcion descripción de la incidencia
     * @param estado estado actual de la incidencia
     * @param fechaRegistro fecha y hora de registro
     */
    public IncidenciaPaciente(Long id, Long pacienteId, Long solicitudId, String categoria,
                              String descripcion, EstadoIncidencia estado, Instant fechaRegistro) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.solicitudId = solicitudId;
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public EstadoIncidencia getEstado() {
        return estado;
    }

    public void setEstado(EstadoIncidencia estado) {
        this.estado = estado;
    }

    public Instant getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Instant fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
