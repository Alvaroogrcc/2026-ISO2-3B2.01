package es.sescam.servidor.model;

import java.time.Instant;

/**
 * Encuesta de satisfacción respondida por un paciente tras una prueba (CU-04).
 * <p>
 * Es una clase de datos sin lógica de negocio. Se vincula a una solicitud de
 * prueba para evitar envíos duplicados para la misma prueba.
 * </p>
 */
public class EncuestaSatisfaccion {

    private Long id;
    private Long pacienteId;
    private Long solicitudId;
    private int puntuacion;
    private String comentario;
    private Instant fechaRespuesta;

    /**
     * Crea una encuesta vacía.
     */
    public EncuestaSatisfaccion() {
    }

    /**
     * Crea una encuesta con todos sus datos.
     *
     * @param id identificador de la encuesta
     * @param pacienteId identificador del paciente que responde
     * @param solicitudId identificador de la prueba evaluada
     * @param puntuacion puntuación de satisfacción
     * @param comentario comentario opcional
     * @param fechaRespuesta fecha y hora de respuesta
     */
    public EncuestaSatisfaccion(Long id, Long pacienteId, Long solicitudId, int puntuacion,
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
