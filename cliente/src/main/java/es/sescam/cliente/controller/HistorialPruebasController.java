package es.sescam.cliente.controller;

import java.util.List;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.auth.Solicitante;

/**
 * Contrato del controlador de presentación del historial de pruebas (CU-03).
 */
public interface HistorialPruebasController {

    /**
     * Consulta el historial del paciente autenticado.
     *
     * @param solicitante paciente autenticado
     */
    void consultarMisPruebas(Solicitante solicitante);

    /**
     * Consulta el detalle de una prueba del historial propio.
     *
     * @param solicitante paciente autenticado
     * @param solicitudId identificador de la solicitud
     */
    void consultarDetalle(Solicitante solicitante, Long solicitudId);

    /**
     * Muestra el historial completo.
     *
     * @param historial entradas del historial
     */
    void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial);

    /**
     * Muestra el detalle de una entrada del historial.
     *
     * @param entrada entrada del historial
     */
    void mostrarDetalle(EntradaHistorialPruebaDTO entrada);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto del mensaje
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
