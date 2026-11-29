package es.sescam.cliente.controller;

import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador de presentación de la auditoría (CU-19).
 * <p>
 * Traduce la acción de la vista en una llamada al cliente de la API y entrega el
 * resultado a la vista. No contiene reglas de negocio ni accede al servidor.
 * </p>
 */
public interface AuditoriaController {

    /**
     * Consulta las pistas que cumplen los filtros y las muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param filtro criterios de búsqueda, o {@code null} para todas las pistas
     */
    void consultarPistas(Solicitante solicitante, FiltroAuditoriaDTO filtro);
}
