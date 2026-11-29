package es.sescam.servidor.repository;

import java.util.List;
import java.util.Optional;

import es.sescam.servidor.model.PoliticaNotificacion;

/**
 * Repositorio de políticas de notificación (CU-02).
 * <p>
 * Solo almacena y recupera políticas; las reglas de envío y reintento se aplican
 * en el servicio.
 * </p>
 */
public interface PoliticaNotificacionRepository {

    /**
     * Recupera todas las políticas registradas.
     *
     * @return lista de políticas
     */
    List<PoliticaNotificacion> findAll();

    /**
     * Busca una política por su identificador.
     *
     * @param id identificador de la política
     * @return política encontrada o {@link Optional#empty()} si no existe
     */
    Optional<PoliticaNotificacion> findById(Long id);

    /**
     * Guarda una política. Si no tiene identificador, se le asigna uno nuevo.
     *
     * @param politica política a guardar
     * @return política guardada
     */
    PoliticaNotificacion save(PoliticaNotificacion politica);

    /**
     * Devuelve la primera política activa.
     *
     * @return política activa o {@link Optional#empty()} si no hay ninguna
     */
    Optional<PoliticaNotificacion> findActiva();
}
