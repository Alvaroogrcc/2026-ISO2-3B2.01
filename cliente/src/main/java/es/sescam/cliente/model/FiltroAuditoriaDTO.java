package es.sescam.cliente.model;

import java.time.Instant;

/**
 * Criterios de búsqueda enviados a la API de auditoría (CU-19).
 * <p>
 * Los campos {@code null} o vacíos no filtran. Las fechas son inclusivas.
 * </p>
 *
 * @param usuarioId identificador de usuario buscado
 * @param recurso texto buscado en el recurso o tipo de evento
 * @param accion texto buscado en la acción
 * @param desde fecha inferior inclusiva
 * @param hasta fecha superior inclusiva
 */
public record FiltroAuditoriaDTO(String usuarioId, String recurso, String accion,
                                 Instant desde, Instant hasta) {

    /**
     * Devuelve un filtro sin restricciones.
     *
     * @return filtro que no filtra ningún campo
     */
    public static FiltroAuditoriaDTO todo() {
        return new FiltroAuditoriaDTO(null, null, null, null, null);
    }
}
