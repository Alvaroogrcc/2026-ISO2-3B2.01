package es.sescam.cliente.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.service.api.IntegracionHospitalariaApiClient;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.IntegracionHospitalariaView;

/**
 * Implementación del controlador de presentación de la integración hospitalaria
 * (CU-20).
 */
public class IntegracionHospitalariaControllerImpl implements IntegracionHospitalariaController {

    private final IntegracionHospitalariaApiClient apiClient;
    private final IntegracionHospitalariaView view;

    /**
     * Crea el controlador con el cliente de la API y la vista.
     *
     * @param apiClient cliente de la API de integración hospitalaria
     * @param view vista de integración hospitalaria
     */
    public IntegracionHospitalariaControllerImpl(IntegracionHospitalariaApiClient apiClient,
                                                 IntegracionHospitalariaView view) {
        this.apiClient = Objects.requireNonNull(apiClient, "apiClient");
        this.view = Objects.requireNonNull(view, "view");
    }

    @Override
    public void obtenerAntecedentes(Solicitante solicitante, Long pacienteId) {
        try {
            List<AntecedenteClinicoDTO> antecedentes =
                    apiClient.obtenerAntecedentes(solicitante, pacienteId);
            view.mostrarAntecedentes(antecedentes);
            view.mostrarConfirmacion("Antecedentes recuperados de la HCE");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void listarImagenes(Solicitante solicitante, MensajeIntegracionDTO mensajeDicom) {
        try {
            List<ImagenMedicaDTO> imagenes = apiClient.listarImagenes(solicitante, mensajeDicom);
            view.mostrarImagenes(imagenes);
            view.mostrarConfirmacion("Imágenes recuperadas del RIS/PACS");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void enviarSolicitud(Solicitante solicitante, SolicitudPruebaDTO solicitud) {
        try {
            apiClient.enviarSolicitud(solicitante, solicitud);
            view.mostrarConfirmacion("Solicitud enviada a la HCE como mensaje HL7");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void enviarInforme(Solicitante solicitante, InformeClinicoDTO informe) {
        try {
            apiClient.enviarInforme(solicitante, informe);
            view.mostrarConfirmacion("Informe enviado a la HCE como recurso FHIR");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void sincronizarPaciente(Solicitante solicitante, PacienteDTO paciente,
                                    OperacionAdmision operacion) {
        try {
            apiClient.sincronizarPaciente(solicitante, paciente, operacion);
            view.mostrarConfirmacion("Paciente sincronizado con Admisión");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void consultarFallos(Solicitante solicitante) {
        try {
            List<FalloIntegracionDTO> fallos = apiClient.consultarFallos(solicitante);
            view.mostrarFallos(fallos);
            view.mostrarMensaje("Fallos de integración registrados: " + fallos.size());
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void reintentar(Solicitante solicitante, Long falloId) {
        try {
            FalloIntegracionDTO fallo = apiClient.reintentar(solicitante, falloId);
            view.mostrarFallo(fallo);
            view.mostrarConfirmacion("Reintento de integración completado");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }

    @Override
    public void reintentarPendientes(Solicitante solicitante) {
        try {
            int resueltos = apiClient.reintentarPendientes(solicitante);
            view.mostrarMensaje("Fallos resueltos: " + resueltos);
            view.mostrarConfirmacion("Reintento de fallos pendientes completado");
        } catch (ApiException e) {
            view.mostrarError(e.getError().getMessage());
        }
    }
}
