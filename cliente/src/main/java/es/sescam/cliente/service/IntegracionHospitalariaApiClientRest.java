package es.sescam.cliente.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.EstadoIntegracion;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.SistemaHospitalario;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.model.TipoMensajeIntegracion;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Implementación del contrato API de integración hospitalaria (CU-20).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se aplican las
 * validaciones del contrato, se trabaja sobre datos de demostración y se generan
 * errores coherentes ({@code 400}, {@code 401}, {@code 403} o {@code 404}). La
 * integración real con SSO, HCE, Admisión y RIS/PACS se cableará cuando existan
 * los extremos y credenciales corporativas, que no forman parte del repositorio.
 * </p>
 */
public class IntegracionHospitalariaApiClientRest implements IntegracionHospitalariaApiClient {

    private static final int MAX_INTENTOS = 3;
    private static final String ESTUDIO_DEMO = "1.2.840.113619.2.55.3.604688.1";
    private static final String USUARIO_DEMO = "medico.demo";

    private final String baseUrl;
    private final List<FalloIntegracionDTO> fallos = new ArrayList<>();

    /**
     * Crea el cliente con la URL base de la API y sus fallos de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public IntegracionHospitalariaApiClientRest(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        fallos.add(new FalloIntegracionDTO(1L, SistemaHospitalario.HCE, "enviarSolicitud",
                TipoMensajeIntegracion.HL7, "La HCE no respondió tras la política de reintentos",
                Instant.now(), USUARIO_DEMO, 1, EstadoIntegracion.PENDIENTE));
        fallos.add(new FalloIntegracionDTO(2L, SistemaHospitalario.RIS_PACS, "listarImagenes",
                TipoMensajeIntegracion.DICOM, "El RIS/PACS no respondió",
                Instant.now(), USUARIO_DEMO, MAX_INTENTOS, EstadoIntegracion.FALLIDA));
        fallos.add(new FalloIntegracionDTO(3L, SistemaHospitalario.ADMISION, "sincronizarPaciente",
                TipoMensajeIntegracion.FHIR, "Admisión rechazó la petición",
                Instant.now(), "admision.demo", 1, EstadoIntegracion.PENDIENTE));
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<AntecedenteClinicoDTO> obtenerAntecedentes(Solicitante solicitante,
                                                           Long pacienteId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo médicos o administradores pueden consultar antecedentes",
                RolSolicitante.DOCTOR, RolSolicitante.ADMINISTRADOR);
        exigirIdentificador(pacienteId, "El identificador del paciente es obligatorio");
        List<AntecedenteClinicoDTO> antecedentes = new ArrayList<>();
        antecedentes.add(new AntecedenteClinicoDTO(1L, pacienteId,
                "Alergia ficticia a la penicilina", Instant.parse("2024-03-12T09:30:00Z")));
        antecedentes.add(new AntecedenteClinicoDTO(2L, pacienteId,
                "Intervención ficticia de rodilla derecha", Instant.parse("2023-07-04T16:00:00Z")));
        return antecedentes;
    }

    @Override
    public List<ImagenMedicaDTO> listarImagenes(Solicitante solicitante,
                                                MensajeIntegracionDTO mensajeDicom) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo médicos o administradores pueden consultar imágenes",
                RolSolicitante.DOCTOR, RolSolicitante.ADMINISTRADOR);
        if (mensajeDicom == null || mensajeDicom.getTipo() != TipoMensajeIntegracion.DICOM) {
            throw peticionInvalida("Se requiere un mensaje DICOM para localizar el estudio");
        }
        String estudio = mensajeDicom.getContenido();
        if (estudio == null || estudio.isBlank()) {
            estudio = ESTUDIO_DEMO;
        }
        List<ImagenMedicaDTO> imagenes = new ArrayList<>();
        imagenes.add(new ImagenMedicaDTO(1L, estudio, "1", "DICOM",
                "pacs://" + estudio + "/1", "Proyección ficticia anteroposterior",
                Instant.parse("2026-11-30T10:15:00Z")));
        imagenes.add(new ImagenMedicaDTO(2L, estudio, "1", "DICOM",
                "pacs://" + estudio + "/2", "Proyección ficticia lateral",
                Instant.parse("2026-11-30T10:17:00Z")));
        return imagenes;
    }

    @Override
    public void enviarSolicitud(Solicitante solicitante, SolicitudPruebaDTO solicitud) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los médicos pueden enviar solicitudes a la HCE",
                RolSolicitante.DOCTOR);
        if (solicitud == null || solicitud.getPacienteId() == null) {
            throw peticionInvalida("La solicitud y su paciente son obligatorios");
        }
    }

    @Override
    public void enviarInforme(Solicitante solicitante, InformeClinicoDTO informe) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los médicos pueden enviar informes a la HCE",
                RolSolicitante.DOCTOR);
        if (informe == null || informe.getSolicitudId() == null) {
            throw peticionInvalida("El informe y su solicitud son obligatorios");
        }
    }

    @Override
    public void sincronizarPaciente(Solicitante solicitante, PacienteDTO paciente,
                                    OperacionAdmision operacion) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede sincronizar con Admisión",
                RolSolicitante.ADMINISTRADOR);
        if (paciente == null || paciente.getId() == null) {
            throw peticionInvalida("El paciente es obligatorio");
        }
        if (operacion == null) {
            throw peticionInvalida("La operación de admisión es obligatoria");
        }
    }

    @Override
    public List<FalloIntegracionDTO> consultarFallos(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede consultar fallos",
                RolSolicitante.ADMINISTRADOR);
        return new ArrayList<>(fallos);
    }

    @Override
    public FalloIntegracionDTO reintentar(Solicitante solicitante, Long falloId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede reintentar fallos",
                RolSolicitante.ADMINISTRADOR);
        exigirIdentificador(falloId, "El identificador del fallo es obligatorio");
        FalloIntegracionDTO fallo = buscarFallo(falloId);
        if (fallo.getEstado() == EstadoIntegracion.RESUELTA) {
            throw peticionInvalida("El fallo ya está resuelto");
        }
        if (fallo.getIntentos() >= MAX_INTENTOS) {
            fallo.setEstado(EstadoIntegracion.FALLIDA);
            throw peticionInvalida("El fallo ha agotado los intentos de reintento");
        }
        fallo.incrementarIntento();
        fallo.setEstado(EstadoIntegracion.RESUELTA);
        return fallo;
    }

    @Override
    public int reintentarPendientes(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede reintentar fallos",
                RolSolicitante.ADMINISTRADOR);
        int resueltos = 0;
        for (FalloIntegracionDTO fallo : fallos) {
            if (fallo.getEstado() == EstadoIntegracion.PENDIENTE
                    && fallo.getIntentos() < MAX_INTENTOS) {
                fallo.incrementarIntento();
                fallo.setEstado(EstadoIntegracion.RESUELTA);
                resueltos++;
            }
        }
        return resueltos;
    }

    private FalloIntegracionDTO buscarFallo(Long falloId) {
        for (FalloIntegracionDTO fallo : fallos) {
            if (falloId.equals(fallo.getId())) {
                return fallo;
            }
        }
        throw new ApiException(new ApiError("INTEGRACION_NO_ENCONTRADA",
                "No se ha encontrado el fallo indicado", 404));
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private void exigirRol(Solicitante solicitante, String mensaje, RolSolicitante... roles) {
        for (RolSolicitante rol : roles) {
            if (solicitante.getRol() == rol) {
                return;
            }
        }
        throw new ApiException(new ApiError("FORBIDDEN", mensaje, 403));
    }

    private void exigirIdentificador(Long id, String mensaje) {
        if (id == null) {
            throw peticionInvalida(mensaje);
        }
    }

    private ApiException peticionInvalida(String mensaje) {
        return new ApiException(new ApiError("INTEGRACION_INVALID_REQUEST", mensaje, 400));
    }
}
