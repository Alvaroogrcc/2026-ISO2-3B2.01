package es.sescam.servidor.integracion;

import java.util.List;
import java.util.Optional;

/**
 * Almacenamiento de los fallos de integración hospitalaria (CU-20).
 * <p>
 * Los fallos se conservan en memoria y son inmutables salvo por el estado y el
 * número de intentos que gestiona el servicio de integración.
 * </p>
 */
public interface FalloIntegracionRepository {

    /**
     * Guarda un fallo y devuelve el registro con su identificador asignado.
     *
     * @param fallo fallo a guardar; no puede ser {@code null}
     * @return fallo guardado
     */
    FalloIntegracion save(FalloIntegracion fallo);

    /**
     * Busca un fallo por su identificador.
     *
     * @param id identificador del fallo
     * @return fallo encontrado, o vacío si no existe
     */
    Optional<FalloIntegracion> findById(Long id);

    /**
     * Devuelve los fallos pendientes de reintento.
     *
     * @return fallos en estado {@code PENDIENTE} o {@code EN_REINTENTO}
     */
    List<FalloIntegracion> findPendientes();

    /**
     * Devuelve todos los fallos registrados.
     *
     * @return lista de fallos
     */
    List<FalloIntegracion> findAll();
}
