package es.sescam.cliente.service.api;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Contrato API de las listas de espera por prueba y prioridad (CU-15).
 * <p>
 * Todas las operaciones exigen un {@link Solicitante} autenticado con rol
 * {@code ADMINISTRADOR}. La autorización definitiva se aplica de nuevo en el
 * servidor; este contrato valida la petición antes de enviarla.
 * </p>
 */
public interface ListaEsperaApiClient {

    /**
     * Devuelve la URL base de la API.
     *
     * @return URL base configurada
     */
    String getBaseUrl();

    /**
     * Añade una solicitud a la lista de espera.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param solicitudId identificador de la solicitud de prueba
     * @param citaId identificador de la cita pendiente
     * @param prioridad prioridad clínica de la espera
     * @return entrada registrada en estado {@code EN_ESPERA}
     * @throws ApiException si el solicitante no está autorizado o faltan parámetros
     */
    ListaEsperaDTO agregar(Solicitante solicitante, Long solicitudId, Long citaId,
                           PrioridadSolicitud prioridad);

    /**
     * Lista las entradas pendientes de atención.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param tipoPruebaId identificador del tipo de prueba, o {@code null} para todas
     * @return entradas en estado {@code EN_ESPERA} ordenadas por prioridad y antigüedad
     * @throws ApiException si el solicitante no está autorizado
     */
    List<ListaEsperaDTO> listarPendientes(Solicitante solicitante, Long tipoPruebaId);

    /**
     * Cambia la prioridad de una entrada en espera.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param id identificador de la entrada
     * @param nuevaPrioridad nueva prioridad clínica
     * @return entrada actualizada
     * @throws ApiException si el solicitante no está autorizado, faltan parámetros o
     *         la entrada no existe
     */
    ListaEsperaDTO reordenar(Solicitante solicitante, Long id, PrioridadSolicitud nuevaPrioridad);

    /**
     * Retira una entrada de la lista de espera.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param id identificador de la entrada
     * @throws ApiException si el solicitante no está autorizado, falta el
     *         identificador o la entrada no existe
     */
    void retirar(Solicitante solicitante, Long id);

    /**
     * Busca el primer hueco libre de la agenda de un doctor.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que buscar el hueco
     * @return primer hueco libre, o {@link Optional#empty()} si no queda ninguno
     * @throws ApiException si el solicitante no está autorizado o faltan parámetros
     */
    Optional<LocalTime> buscarHueco(Solicitante solicitante, Long doctorId, LocalDate fecha);

    /**
     * Asigna la siguiente entrada en espera de una prueba a un hueco de agenda.
     *
     * @param solicitante usuario administrativo que realiza la petición
     * @param tipoPruebaId identificador del tipo de prueba
     * @param doctorId identificador del doctor
     * @param fecha fecha en la que se busca el hueco
     * @return entrada asignada
     * @throws ApiException si el solicitante no está autorizado, faltan parámetros
     *         o no hay entradas en espera
     */
    ListaEsperaDTO asignarSiguiente(Solicitante solicitante, Long tipoPruebaId, Long doctorId,
                                    LocalDate fecha);
}
