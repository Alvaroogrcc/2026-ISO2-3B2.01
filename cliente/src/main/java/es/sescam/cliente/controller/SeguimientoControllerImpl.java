package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.service.api.SeguimientoApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.SeguimientoView;

/**
 * Implementación del controlador de seguimientos del cliente (CU-07).
 */
public class SeguimientoControllerImpl implements SeguimientoController {

    private final SeguimientoApiClient apiClient;
    private final SeguimientoView view;

    public SeguimientoControllerImpl(SeguimientoApiClient apiClient, SeguimientoView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void programar(Solicitante solicitante, Long solicitudId, PeriodicidadDTO periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio) {
        ejecutar(() -> apiClient.programar(solicitante, solicitudId, periodicidad,
                numeroSeguimientos, fechaInicio), "No se ha podido programar el seguimiento");
    }

    @Override
    public void consultarMisSeguimientos(Solicitante solicitante, Long pacienteId) {
        ejecutar(() -> apiClient.listarPorPaciente(solicitante, pacienteId),
                "No se han podido consultar los seguimientos");
    }

    @Override
    public void consultarReglas(Solicitante solicitante, Long pacienteId) {
        ejecutar(() -> apiClient.listarReglasPorPaciente(solicitante, pacienteId),
                "No se han podido consultar las reglas de seguimiento");
    }

    @Override
    public void cancelar(Solicitante solicitante, Long seguimientoId) {
        ejecutar(() -> apiClient.cancelar(solicitante, seguimientoId),
                "No se ha podido cancelar el seguimiento");
    }

    @Override
    public void reprogramar(Solicitante solicitante, Long seguimientoId, LocalDate nuevaFecha) {
        ejecutar(() -> apiClient.reprogramar(solicitante, seguimientoId, nuevaFecha),
                "No se ha podido reprogramar el seguimiento");
    }

    private void ejecutar(Supplier<Object> operacion, String mensajeError) {
        try {
            Object resultado = operacion.get();
            mostrar(resultado);
        } catch (ApiException excepcion) {
            view.mostrarMensaje(mensajeError + ": " + excepcion.getMessage());
        }
    }

    private void mostrar(Object resultado) {
        if (resultado instanceof ReglaSeguimientoDTO regla) {
            view.mostrarRegla(regla);
        } else if (resultado instanceof SeguimientoDTO seguimiento) {
            view.mostrarSeguimiento(seguimiento);
        } else if (resultado instanceof List<?> lista) {
            if (!lista.isEmpty() && lista.get(0) instanceof ReglaSeguimientoDTO) {
                @SuppressWarnings("unchecked")
                List<ReglaSeguimientoDTO> reglas = (List<ReglaSeguimientoDTO>) lista;
                view.mostrarReglas(reglas);
            } else {
                @SuppressWarnings("unchecked")
                List<SeguimientoDTO> seguimientos = (List<SeguimientoDTO>) lista;
                view.mostrarSeguimientos(seguimientos);
            }
        }
    }
}
