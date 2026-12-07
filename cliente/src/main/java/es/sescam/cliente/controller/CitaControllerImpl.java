package es.sescam.cliente.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import es.sescam.cliente.model.CitaDTO;
import es.sescam.cliente.service.CitaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.CitaView;

public class CitaControllerImpl implements CitaController {

    private final CitaApiClient citaApiClient;
    private final CitaView view;

    public CitaControllerImpl(CitaApiClient citaApiClient, CitaView view) {
        this.citaApiClient = Objects.requireNonNull(citaApiClient, "citaApiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void consultarMisCitas(es.sescam.cliente.service.auth.Solicitante solicitante, Long pacienteId) {
        try {
            List<CitaDTO> citas = citaApiClient.obtenerCitasPaciente(solicitante, pacienteId);
            view.mostrarCitas(citas);
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }

    @Override
    public void consultarDetalleCita(es.sescam.cliente.service.auth.Solicitante solicitante, Long citaId) {
        try {
            CitaDTO cita = citaApiClient.obtenerCita(solicitante, citaId);
            if (cita == null) {
                throw new ApiException(new es.sescam.cliente.service.error.ApiError("CITA_NOT_FOUND", "No se ha encontrado la cita con id " + citaId, 404));
            }
            view.mostrarCita(cita);
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }

    @Override
    public void mostrarCita(CitaDTO cita) {
        view.mostrarCita(cita);
    }

    @Override
    public void mostrarCitas(List<CitaDTO> citas) {
        view.mostrarCitas(citas);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        view.mostrarMensaje(mensaje);
    }

    @Override
    public void asignarCita(Solicitante solicitante, Long citaId, LocalDate fecha, LocalTime hora) {
        gestionar(() -> citaApiClient.asignarCita(solicitante, citaId, fecha, hora), "Cita asignada");
    }

    @Override
    public void reprogramarCita(Solicitante solicitante, Long citaId, LocalDate fecha, LocalTime hora) {
        gestionar(() -> citaApiClient.reprogramarCita(solicitante, citaId, fecha, hora), "Cita reprogramada");
    }

    @Override
    public void cancelarCita(Solicitante solicitante, Long citaId) {
        gestionar(() -> citaApiClient.cancelarCita(solicitante, citaId), "Cita cancelada");
    }

    @Override
    public void confirmarCita(Solicitante solicitante, Long citaId) {
        gestionar(() -> citaApiClient.confirmarCita(solicitante, citaId), "Cita confirmada");
    }

    @Override
    public void solicitarCambioCita(Solicitante solicitante, Long citaId, LocalDate fecha,
                                    LocalTime hora, String motivo) {
        gestionar(() -> citaApiClient.solicitarCambioCita(solicitante, citaId, fecha, hora, motivo),
                "Solicitud de cambio registrada");
    }

    @Override
    public void aceptarCambioCita(Solicitante solicitante, Long citaId) {
        gestionar(() -> citaApiClient.aceptarCambioCita(solicitante, citaId),
                "Cambio de cita aceptado");
    }

    @Override
    public void rechazarCambioCita(Solicitante solicitante, Long citaId) {
        gestionar(() -> citaApiClient.rechazarCambioCita(solicitante, citaId),
                "Cambio de cita rechazado");
    }

    private void gestionar(Supplier<CitaDTO> operacion, String mensaje) {
        try {
            view.mostrarCita(operacion.get());
            view.mostrarMensaje(mensaje);
        } catch (ApiException e) {
            view.mostrarMensaje(e.getError().getMessage());
        }
    }
}
