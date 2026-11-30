package es.sescam.cliente.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Copia de una pista de auditoría para viajar por la API del cliente (CU-19).
 * <p>
 * Es inmutable: la vista solo puede mostrarla, nunca modificarla.
 * </p>
 */
public class AuditoriaDTO {

    private final Long id;
    private final String tipo;
    private final String usuarioId;
    private final Instant fechaHora;
    private final String recurso;
    private final String accion;
    private final String descripcion;

    /**
     * Crea una pista de auditoría con todos sus datos.
     *
     * @param id identificador de la pista
     * @param tipo {@code ACCESO} o {@code EVENTO}
     * @param usuarioId usuario que realizó la acción
     * @param fechaHora fecha y hora de la acción
     * @param recurso recurso consultado o tipo de evento
     * @param accion acción realizada
     * @param descripcion texto libre del evento, o {@code null} en los accesos
     */
    public AuditoriaDTO(Long id, String tipo, String usuarioId, Instant fechaHora,
                        String recurso, String accion, String descripcion) {
        this.id = Objects.requireNonNull(id, "id");
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.usuarioId = Objects.requireNonNull(usuarioId, "usuarioId");
        this.fechaHora = Objects.requireNonNull(fechaHora, "fechaHora");
        this.recurso = Objects.requireNonNull(recurso, "recurso");
        this.accion = Objects.requireNonNull(accion, "accion");
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public String getRecurso() {
        return recurso;
    }

    public String getAccion() {
        return accion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
