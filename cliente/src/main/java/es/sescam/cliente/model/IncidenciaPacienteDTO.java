package es.sescam.cliente.model;

import java.time.Instant;

/**
 * DTO de una incidencia registrada por un paciente (CU-04).
 */
public class IncidenciaPacienteDTO {

    private Long id;
    private Long pacienteId;
    private Long solicitudId;
    private String categoria;
    private String descripcion;
    private String estado;
    private Instant fechaRegistro;

    public IncidenciaPacienteDTO() {
    }

    public IncidenciaPacienteDTO(Long id, Long pacienteId, Long solicitudId, String categoria,
                                 String descripcion, String estado, Instant fechaRegistro) {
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Instant getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Instant fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
