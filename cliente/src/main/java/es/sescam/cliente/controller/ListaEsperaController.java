package es.sescam.cliente.controller;

import java.time.LocalDate;

import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Controlador de presentación de las listas de espera (CU-15).
 * <p>
 * Traduce las acciones de la vista en llamadas al cliente de la API y comunica
 * los resultados a la vista. No contiene reglas de negocio ni accede al modelo
 * del servidor.
 * </p>
 */
public interface ListaEsperaController {

    /**
     * Añade una solicitud a la lista de espera y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita pendiente
     * @param prioridad prioridad clínica de la espera
     */
    void agregar(Solicitante solicitante, Long solicitudId, Long citaId,
                 PrioridadSolicitud prioridad);

    /**
     * Solicita el listado de entradas pendientes y lo muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param tipoPruebaId identificador del tipo de prueba, o {@code null} para todas
     */
    void listarPendientes(Solicitante solicitante, Long tipoPruebaId);

    /**
     * Cambia la prioridad de una entrada y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param id identificador de la entrada
     * @param nuevaPrioridad nueva prioridad clínica
     */
    void reordenar(Solicitante solicitante, Long id, PrioridadSolicitud nuevaPrioridad);

    /**
     * Retira una entrada de la lista de espera y muestra la confirmación.
     *
     * @param solicitante usuario que realiza la petición
     * @param id identificador de la entrada
     */
    void retirar(Solicitante solicitante, Long id);

    /**
     * Busca el primer hueco libre de la agenda y lo muestra.
     *
     * @param solicitante usuario que realiza la petición
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que buscar el hueco
     */
    void buscarHueco(Solicitante solicitante, Long doctorId, LocalDate fecha);

    /**
     * Asigna la siguiente entrada en espera y muestra el resultado.
     *
     * @param solicitante usuario que realiza la petición
     * @param tipoPruebaId identificador del tipo de prueba
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que se busca el hueco
     */
    void asignarSiguiente(Solicitante solicitante, Long tipoPruebaId, Long doctorId,
                          LocalDate fecha);
}
