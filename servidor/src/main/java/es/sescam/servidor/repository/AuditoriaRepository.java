package es.sescam.servidor.repository;

import java.time.Instant;
import java.util.List;

import es.sescam.servidor.model.RegistroAuditoria;

/**
 * Almacenamiento de pistas de auditoría (CU-19).
 * <p>
 * Es de solo añadido: no expone operaciones de modificación ni de borrado.
 * La retención se aplica en la implementación según la política configurada.
 * Las consultas se resuelven en memoria para cumplir RNF-EF-01.
 * </p>
 */
public interface AuditoriaRepository {

    /**
     * Añade una pista y devuelve el registro con su identificador asignado.
     *
     * @param registro pista a conservar, no {@code null}
     * @return pista almacenada con identificador
     */
    RegistroAuditoria guardar(RegistroAuditoria registro);

    /**
     * Devuelve las pistas que cumplen todos los filtros informados.
     * <p>
     * Un filtro {@code null} o vacío no restringe la búsqueda. Los filtros de
     * texto se comparan de forma parcial y sin distinción de mayúsculas;
     * {@code desde} y {@code hasta} son inclusivos.
     * </p>
     *
     * @param usuarioId identificador de usuario, o {@code null} para cualquier usuario
     * @param recurso texto del recurso o tipo de evento, o {@code null} para cualquier valor
     * @param acción texto de la acción, o {@code null} para cualquier valor
     * @param desde fecha inferior inclusiva, o {@code null} sin límite inferior
     * @param hasta fecha superior inclusiva, o {@code null} sin límite superior
     * @return lista inmutable de pistas ordenadas por fecha de registro
     */
    List<RegistroAuditoria> consultar(String usuarioId, String recurso, String accion,
                                      Instant desde, Instant hasta);
}
