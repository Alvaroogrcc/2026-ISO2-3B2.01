package es.sescam.cliente.model;

import java.time.Instant;

/**
 * DTO de una encuesta de satisfacción de una prueba (CU-04).
 */
public class EncuestaSatisfaccionDTO {

    private Long id;
    private Long pacienteId;
    private Long solicitudId;
    private int puntuacion;
    private String comentario;
    private Instant fechaRespuesta;

    public EncuestaSatisfaccionDTO() {
    }

    public EncuestaSatisfaccionDTO(Long id, Long pacienteId, Long solicitudId, int puntuacion,
                                   String comentario, Instant fechaRespuesta) {
        this.id = id;
        this.pacienteId = pacienteId;
        this.solicitudId = solicitudId;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.fechaRespuesta = fechaRespuesta;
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

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Instant getFechaRespuesta() {
        return fechaRespuesta;
    }

    public void setFechaRespuesta(Instant fechaRespuesta) {
        this.fechaRespuesta = fechaRespuesta;
    }
}
