package es.sescam.cliente.view.contratos;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.cliente.model.ListaEsperaDTO;

/**
 * Contrato de vista de las listas de espera (CU-15).
 * <p>
 * La vista solo muestra datos y mensajes; no aplica reglas de negocio ni accede
 * a servicios del servidor.
 * </p>
 */
public interface ListaEsperaView {

    /**
     * Muestra las entradas pendientes de la lista de espera.
     *
     * @param entradas entradas a mostrar
     */
    void mostrarListaEspera(List<ListaEsperaDTO> entradas);

    /**
     * Muestra una entrada concreta de la lista de espera.
     *
     * @param entrada entrada a mostrar
     */
    void mostrarEntrada(ListaEsperaDTO entrada);

    /**
     * Muestra el resultado de la búsqueda de un hueco.
     *
     * @param hueco primer hueco libre, o {@link Optional#empty()} si no queda ninguno
     */
    void mostrarHueco(Optional<LocalTime> hueco);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación de operación correcta.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error de operación.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
