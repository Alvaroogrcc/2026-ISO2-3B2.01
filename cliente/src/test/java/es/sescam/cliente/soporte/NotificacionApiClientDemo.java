package es.sescam.cliente.soporte;


import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.CanalNotificacion;
import es.sescam.cliente.model.EstadoNotificacion;
import es.sescam.cliente.model.NotificacionDTO;
import es.sescam.cliente.model.TipoNotificacion;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.NotificacionApiClient;

/**
 * Implementación del contrato API de notificaciones (CU-02).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se aplican las
 * validaciones del contrato, se trabaja sobre un histórico de demostración de
 * tres notificaciones (una de ellas fallida) y se generan errores coherentes
 * ({@code 400}, {@code 401}, {@code 403} o {@code 404}). La sustitución por un
 * cliente HTTP real se hará cuando exista el borde REST del servidor.
 * </p>
 */
public class NotificacionApiClientDemo implements NotificacionApiClient {

    private static final long PACIENTE_DEMO = 101L;
    private static final int MAX_INTENTOS = 3;
    private static final String ERROR_ENTREGA = "No se pudo entregar la notificación";
    private static final String DESTINATARIO_DEMO = "paciente.demo@example.invalid";

    private final String baseUrl;
    private final List<NotificacionDTO> notificaciones = new ArrayList<>();
    private long secuencia = 0;

    /**
     * Crea el cliente con la URL base de la API y su histórico de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public NotificacionApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        notificaciones.add(crearDemo(TipoNotificacion.RECORDATORIO_CITA,
                EstadoNotificacion.ENVIADA, 1, 1L, null));
        notificaciones.add(crearDemo(TipoNotificacion.PREPARACION_PRUEBA,
                EstadoNotificacion.ENVIADA, 1, 2L, null));
        notificaciones.add(crearDemo(TipoNotificacion.INFORME_DISPONIBLE,
                EstadoNotificacion.FALLIDA, 1, 3L, ERROR_ENTREGA));
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<NotificacionDTO> procesarRecordatorios(Solicitante solicitante, LocalDate hoy) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede procesar recordatorios",
                RolSolicitante.ADMINISTRADOR);
        if (hoy == null) {
            throw peticionInvalida("La fecha de referencia es obligatoria");
        }
        NotificacionDTO notificacion = nuevaNotificacion(TipoNotificacion.RECORDATORIO_CITA,
                "Recordatorio de su cita",
                "Le recordamos que tiene una cita próxima. Acuda con su documentación.",
                1L, hoy.atStartOfDay().toInstant(ZoneOffset.UTC));
        notificaciones.add(notificacion);
        List<NotificacionDTO> procesadas = new ArrayList<>();
        procesadas.add(notificacion);
        return procesadas;
    }

    @Override
    public NotificacionDTO enviarPreparacion(Solicitante solicitante, Long solicitudId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los médicos pueden enviar preparaciones",
                RolSolicitante.DOCTOR);
        exigirIdentificador(solicitudId, "El identificador de la solicitud es obligatorio");
        NotificacionDTO notificacion = nuevaNotificacion(TipoNotificacion.PREPARACION_PRUEBA,
                "Preparación previa de su prueba",
                "Siga las instrucciones de preparación indicadas por el centro.", solicitudId,
                Instant.now());
        notificaciones.add(notificacion);
        return notificacion;
    }

    @Override
    public NotificacionDTO notificarInforme(Solicitante solicitante, Long informeId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los médicos pueden notificar informes",
                RolSolicitante.DOCTOR);
        exigirIdentificador(informeId, "El identificador del informe es obligatorio");
        NotificacionDTO notificacion = nuevaNotificacion(TipoNotificacion.INFORME_DISPONIBLE,
                "Nuevo informe disponible",
                "Ya está disponible un nuevo informe clínico en su historia.", informeId,
                Instant.now());
        notificaciones.add(notificacion);
        return notificacion;
    }

    @Override
    public List<NotificacionDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante,
                "Solo pacientes o administradores pueden consultar notificaciones",
                RolSolicitante.PACIENTE, RolSolicitante.ADMINISTRADOR);
        exigirIdentificador(pacienteId, "El identificador del paciente es obligatorio");
        List<NotificacionDTO> resultado = new ArrayList<>();
        for (NotificacionDTO notificacion : notificaciones) {
            if (pacienteId.equals(notificacion.getPacienteId())) {
                resultado.add(notificacion);
            }
        }
        return resultado;
    }

    @Override
    public NotificacionDTO reintentar(Solicitante solicitante, Long id) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede reintentar envíos",
                RolSolicitante.ADMINISTRADOR);
        exigirIdentificador(id, "El identificador de la notificación es obligatorio");
        NotificacionDTO notificacion = buscarNotificacion(id);
        if (notificacion.getEstado() != EstadoNotificacion.FALLIDA) {
            throw peticionInvalida("Solo se pueden reintentar notificaciones fallidas");
        }
        if (notificacion.getIntentos() >= MAX_INTENTOS) {
            throw peticionInvalida("La notificación ha agotado los intentos de envío");
        }
        entregar(notificacion);
        return notificacion;
    }

    @Override
    public int reintentarPendientes(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo el personal administrativo puede reintentar envíos",
                RolSolicitante.ADMINISTRADOR);
        int reenviadas = 0;
        for (NotificacionDTO notificacion : notificaciones) {
            if (notificacion.getEstado() == EstadoNotificacion.FALLIDA
                    && notificacion.getIntentos() < MAX_INTENTOS) {
                entregar(notificacion);
                reenviadas++;
            }
        }
        return reenviadas;
    }

    private NotificacionDTO crearDemo(TipoNotificacion tipo, EstadoNotificacion estado,
                                      int intentos, Long referenciaId, String error) {
        secuencia++;
        return new NotificacionDTO(secuencia, PACIENTE_DEMO, tipo, CanalNotificacion.EMAIL,
                DESTINATARIO_DEMO, asunto(tipo), mensaje(tipo), Instant.now(),
                estado == EstadoNotificacion.ENVIADA ? Instant.now() : null, estado, intentos,
                referenciaId, error);
    }

    private NotificacionDTO nuevaNotificacion(TipoNotificacion tipo, String asunto,
                                              String mensaje, Long referenciaId,
                                              Instant fechaEnvio) {
        secuencia++;
        return new NotificacionDTO(secuencia, PACIENTE_DEMO, tipo, CanalNotificacion.EMAIL,
                DESTINATARIO_DEMO, asunto, mensaje, Instant.now(), fechaEnvio,
                EstadoNotificacion.ENVIADA, 1, referenciaId, null);
    }

    private String asunto(TipoNotificacion tipo) {
        if (tipo == TipoNotificacion.RECORDATORIO_CITA) {
            return "Recordatorio de su cita";
        }
        if (tipo == TipoNotificacion.PREPARACION_PRUEBA) {
            return "Preparación previa de su prueba";
        }
        return "Nuevo informe disponible";
    }

    private String mensaje(TipoNotificacion tipo) {
        if (tipo == TipoNotificacion.RECORDATORIO_CITA) {
            return "Le recordamos que tiene una cita próxima.";
        }
        if (tipo == TipoNotificacion.PREPARACION_PRUEBA) {
            return "Siga las instrucciones de preparación indicadas por el centro.";
        }
        return "Ya está disponible un nuevo informe clínico en su historia.";
    }

    private NotificacionDTO buscarNotificacion(Long id) {
        for (NotificacionDTO notificacion : notificaciones) {
            if (id.equals(notificacion.getId())) {
                return notificacion;
            }
        }
        throw noEncontrada("No se ha encontrado la notificación indicada");
    }

    private void entregar(NotificacionDTO notificacion) {
        notificacion.setIntentos(notificacion.getIntentos() + 1);
        notificacion.setEstado(EstadoNotificacion.ENVIADA);
        notificacion.setFechaEnvio(Instant.now());
        notificacion.setError(null);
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
        return new ApiException(new ApiError("NOTIFICACION_INVALID_REQUEST", mensaje, 400));
    }

    private ApiException noEncontrada(String mensaje) {
        return new ApiException(new ApiError("NOTIFICACION_NO_ENCONTRADA", mensaje, 404));
    }
}
