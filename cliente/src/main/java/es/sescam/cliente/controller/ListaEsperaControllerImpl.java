package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.api.ListaEsperaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.ListaEsperaView;

/**
 * Implementación del controlador de presentación de listas de espera (CU-15).
 * <p>
 * Captura los errores de la API y los comunica a la vista mediante
 * {@link ListaEsperaView#mostrarError(String)}. Las operaciones correctas se
 * confirman con {@link ListaEsperaView#mostrarConfirmacion(String)}.
 * </p>
 */
public class ListaEsperaControllerImpl implements ListaEsperaController {

    private final ListaEsperaApiClient listaEsperaApiClient;
    private final ListaEsperaView view;

    /**
     * Crea el controlador con el cliente de la API y la vista.
     *
     * @param listaEsperaApiClient cliente de la API de listas de espera
     * @param view vista de listas de espera
     */
    public ListaEsperaControllerImpl(ListaEsperaApiClient listaEsperaApiClient,
                                     ListaEsperaView view) {
        this.listaEsperaApiClient = Objects.requireNonNull(listaEsperaApiClient,
                "listaEsperaApiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void agregar(Solicitante solicitante, Long solicitudId, Long citaId,
                        PrioridadSolicitud prioridad) {
        try {
            ListaEsperaDTO entrada = listaEsperaApiClient.agregar(solicitante, solicitudId,
                    citaId, prioridad);
            view.mostrarEntrada(entrada);
            view.mostrarConfirmacion("Entrada añadida a la lista de espera");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void listarPendientes(Solicitante solicitante, Long tipoPruebaId) {
        try {
            view.mostrarListaEspera(listaEsperaApiClient.listarPendientes(solicitante, tipoPruebaId));
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void reordenar(Solicitante solicitante, Long id, PrioridadSolicitud nuevaPrioridad) {
        try {
            ListaEsperaDTO entrada = listaEsperaApiClient.reordenar(solicitante, id,
                    nuevaPrioridad);
            view.mostrarEntrada(entrada);
            view.mostrarConfirmacion("Entrada reordenada correctamente");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void retirar(Solicitante solicitante, Long id) {
        try {
            listaEsperaApiClient.retirar(solicitante, id);
            view.mostrarConfirmacion("Entrada retirada de la lista de espera");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void buscarHueco(Solicitante solicitante, Long doctorId, LocalDate fecha) {
        try {
            Optional<LocalTime> hueco = listaEsperaApiClient.buscarHueco(solicitante, doctorId,
                    fecha);
            view.mostrarHueco(hueco);
            if (hueco.isPresent()) {
                view.mostrarConfirmacion("Hueco disponible a las " + hueco.orElseThrow());
            } else {
                view.mostrarMensaje("No hay hueco disponible en la agenda");
            }
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void asignarSiguiente(Solicitante solicitante, Long tipoPruebaId, Long doctorId,
                                 LocalDate fecha) {
        try {
            ListaEsperaDTO entrada = listaEsperaApiClient.asignarSiguiente(solicitante,
                    tipoPruebaId, doctorId, fecha);
            view.mostrarEntrada(entrada);
            view.mostrarConfirmacion("Cita asignada desde la lista de espera");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }
}
