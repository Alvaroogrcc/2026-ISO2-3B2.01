package es.sescam.servidor.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Pista de auditoría inmutable (CU-19).
 * <p>
 * Es un dato del negocio sin lógica: una vez creado, ningún campo puede
 * modificarse desde la aplicación. El identificador lo asigna el repositorio.
 * </p>
 *
 * @param id identificador asignado por el repositorio; {@code null} antes de guardarlo
 * @param tipo {@code ACCESO} o {@code EVENTO}
 * @param usuarioId identificador del usuario, o {@code anonimo} si no se identificó
 * @param fechaHora fecha y hora del acceso o evento
 * @param recurso recurso consultado o tipo de evento
 * @param accion acción realizada
 * @param descripcion texto libre del evento, o {@code null} en los accesos
 */
public record RegistroAuditoria(Long id, String tipo, String usuarioId, Instant fechaHora,
                                String recurso, String accion, String descripcion) {

    /**
     * Crea un registro validando los campos obligatorios.
     */
    public RegistroAuditoria {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(fechaHora, "fechaHora");
    }
}
