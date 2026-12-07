package es.sescam.servidor.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.PoliticaNotificacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.integracion.stubs.notificaciones.PlantillasNotificacion;
import es.sescam.servidor.integracion.stubs.notificaciones.ProveedorNotificaciones;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.InformeClinicoRepository;
import es.sescam.servidor.repository.NotificacionRepository;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.PoliticaNotificacionRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de notificaciones y recordatorios
 * (CU-02).
 * <p>
 * Aplica el control de acceso por rol, resuelve los datos necesarios desde los
 * repositorios, entrega las notificaciones mediante el proveedor configurado,
 * registra los fallos para su reintento y audita cada operación.
 * </p>
 */
public class NotificacionServiceImpl implements NotificacionService {

    private static final String ESTADO_CANCELADA = "CANCELADA";
    private static final String ERROR_ENTREGA = "No se pudo entregar la notificación";

    private final NotificacionRepository notificacionRepository;
    private final PoliticaNotificacionRepository politicaNotificacionRepository;
    private final CitaRepository citaRepository;
    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final InformeClinicoRepository informeClinicoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProveedorNotificaciones proveedorNotificaciones;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de notificaciones con sus dependencias.
     *
     * @param notificacionRepository repositorio de notificaciones
     * @param politicaNotificacionRepository repositorio de políticas de notificación
     * @param citaRepository repositorio de citas
     * @param solicitudPruebaRepository repositorio de solicitudes de prueba
     * @param informeClinicoRepository repositorio de informes clínicos
     * @param pacienteRepository repositorio de pacientes
     * @param proveedorNotificaciones proveedor de entrega de notificaciones
     * @param auditoria servicio de auditoría
     */
    public NotificacionServiceImpl(NotificacionRepository notificacionRepository,
                                   PoliticaNotificacionRepository politicaNotificacionRepository,
                                   CitaRepository citaRepository,
                                   SolicitudPruebaRepository solicitudPruebaRepository,
                                   InformeClinicoRepository informeClinicoRepository,
                                   PacienteRepository pacienteRepository,
                                   ProveedorNotificaciones proveedorNotificaciones,
                                   Auditoria auditoria) {
        this.notificacionRepository = Objects.requireNonNull(notificacionRepository,
                "notificacionRepository");
        this.politicaNotificacionRepository = Objects.requireNonNull(
                politicaNotificacionRepository, "politicaNotificacionRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.informeClinicoRepository = Objects.requireNonNull(informeClinicoRepository,
                "informeClinicoRepository");
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository, "pacienteRepository");
        this.proveedorNotificaciones = Objects.requireNonNull(proveedorNotificaciones,
                "proveedorNotificaciones");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public List<Notificacion> procesarRecordatorios(Usuario usuario, LocalDate hoy) {
        exigirAlgunRol(usuario, "Solo el personal administrativo puede procesar recordatorios",
                Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        if (hoy == null) {
            throw new ValidacionIncorrecta("La fecha de referencia es obligatoria");
        }
        PoliticaNotificacion politica = obtenerPoliticaActiva();
        LocalDate fechaObjetivo = hoy.plusDays(diasAntelacion(politica));
        CanalNotificacion canal = canal(politica);

        List<Notificacion> procesadas = new ArrayList<>();
        for (Cita cita : citaRepository.findAll()) {
            if (!esCitaRecordable(cita, fechaObjetivo)) {
                continue;
            }
            Paciente paciente = cita.getPaciente();
            if (existeNotificacion(paciente.getId(), TipoNotificacion.RECORDATORIO_CITA,
                    cita.getId())) {
                continue;
            }
            Notificacion notificacion = nuevaNotificacion(paciente,
                    TipoNotificacion.RECORDATORIO_CITA, canal,
                    PlantillasNotificacion.asuntoRecordatorioCita(),
                    PlantillasNotificacion.cuerpoRecordatorioCita(cita), cita.getId());
            notificacionRepository.save(notificacion);
            entregar(notificacion);
            procesadas.add(notificacion);
        }
        auditar(usuario, "notificaciones/recordatorios", "RECORDATORIOS");
        return procesadas;
    }

    @Override
    public Notificacion enviarPreparacion(Usuario usuario, Long solicitudId) {
        exigirAlgunRol(usuario,
                "Solo médicos o personal administrativo pueden enviar preparaciones",
                Rol.MEDICO, Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        if (solicitudId == null) {
            throw new ValidacionIncorrecta("El identificador de la solicitud es obligatorio");
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la solicitud de prueba indicada"));
        if (solicitud.getPreparacionPrevia() == null
                || solicitud.getPreparacionPrevia().isBlank()) {
            throw new ValidacionIncorrecta("La prueba no tiene preparación previa");
        }
        Paciente paciente = pacienteDeSolicitud(solicitud);
        Notificacion notificacion = nuevaNotificacion(paciente,
                TipoNotificacion.PREPARACION_PRUEBA, CanalNotificacion.EMAIL,
                PlantillasNotificacion.asuntoPreparacionPrueba(),
                PlantillasNotificacion.cuerpoPreparacionPrueba(solicitud), solicitud.getId());
        notificacionRepository.save(notificacion);
        entregar(notificacion);
        auditar(usuario, "notificacion/preparacion/" + solicitudId, "PREPARACION");
        return notificacion;
    }

    @Override
    public Notificacion notificarInformeDisponible(Usuario usuario, Long informeId) {
        exigirAlgunRol(usuario,
                "Solo médicos o personal administrativo pueden notificar informes",
                Rol.MEDICO, Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        if (informeId == null) {
            throw new ValidacionIncorrecta("El identificador del informe es obligatorio");
        }
        InformeClinico informe = informeClinicoRepository.findById(informeId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado el informe clínico indicado"));
        Paciente paciente = informe.getPaciente();
        if (paciente == null || paciente.getId() == null) {
            throw new EntidadNoEncontrada("No se ha encontrado el paciente del informe");
        }
        Notificacion notificacion = nuevaNotificacion(paciente,
                TipoNotificacion.INFORME_DISPONIBLE, CanalNotificacion.EMAIL,
                PlantillasNotificacion.asuntoInformeDisponible(),
                PlantillasNotificacion.cuerpoInformeDisponible(informe), informe.getId());
        notificacionRepository.save(notificacion);
        entregar(notificacion);
        auditar(usuario, "notificacion/informe/" + informeId, "INFORME_DISPONIBLE");
        return notificacion;
    }

    @Override
    public List<Notificacion> listarPorPaciente(Usuario usuario, Long pacienteId) {
        if (pacienteId == null) {
            throw new ValidacionIncorrecta("El identificador del paciente es obligatorio");
        }
        if (usuario == null) {
            throw new AccesoDenegado("No tiene permisos para consultar notificaciones");
        }
        if (usuario.tieneRol(Rol.PACIENTE)) {
            Paciente propio = pacienteRepository.findByDni(usuario.getDni())
                    .orElseThrow(() -> new AccesoDenegado(
                            "No se ha podido identificar al paciente de la sesión"));
            if (!pacienteId.equals(propio.getId())) {
                throw new AccesoDenegado(
                        "No puede consultar las notificaciones de otro paciente");
            }
        } else if (!usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA)) {
            throw new AccesoDenegado("No tiene permisos para consultar notificaciones");
        }
        auditar(usuario, "notificaciones/paciente/" + pacienteId, "LECTURA");
        return notificacionRepository.findByPacienteId(pacienteId);
    }

    @Override
    public Notificacion reintentar(Usuario usuario, Long id) {
        exigirAlgunRol(usuario, "Solo el personal administrativo puede reintentar envíos",
                Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la notificación es obligatorio");
        }
        Notificacion notificacion = notificacionRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la notificación indicada"));
        if (notificacion.getEstado() != EstadoNotificacion.FALLIDA) {
            throw new ValidacionIncorrecta("Solo se pueden reintentar notificaciones fallidas");
        }
        PoliticaNotificacion politica = obtenerPoliticaActiva();
        if (notificacion.getIntentos() >= maxIntentos(politica)) {
            throw new ValidacionIncorrecta("La notificación ha agotado los intentos de envío");
        }
        entregar(notificacion);
        auditar(usuario, "notificacion/" + id, "REINTENTO");
        return notificacion;
    }

    @Override
    public int reintentarPendientes(Usuario usuario) {
        exigirAlgunRol(usuario, "Solo el personal administrativo puede reintentar envíos",
                Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        int maximo = maxIntentos(obtenerPoliticaActiva());
        int reenviadas = 0;
        for (Notificacion notificacion : notificacionRepository.findByEstado(
                EstadoNotificacion.FALLIDA)) {
            if (notificacion.getIntentos() < maximo) {
                entregar(notificacion);
                if (notificacion.getEstado() == EstadoNotificacion.ENVIADA) {
                    reenviadas++;
                }
            }
        }
        auditar(usuario, "notificaciones/pendientes", "REINTENTOS_PENDIENTES");
        return reenviadas;
    }

    private Notificacion nuevaNotificacion(Paciente paciente, TipoNotificacion tipo,
                                           CanalNotificacion canal, String asunto,
                                           String mensaje, Long referenciaId) {
        Notificacion notificacion = new Notificacion();
        notificacion.setPaciente(paciente);
        notificacion.setTipo(tipo);
        notificacion.setCanal(canal);
        notificacion.setDestinatario(destinatario(paciente, canal));
        notificacion.setAsunto(asunto);
        notificacion.setMensaje(mensaje);
        notificacion.setFechaCreacion(Instant.now());
        notificacion.setEstado(EstadoNotificacion.PENDIENTE);
        notificacion.setIntentos(0);
        notificacion.setReferenciaId(referenciaId);
        return notificacion;
    }

    private void entregar(Notificacion notificacion) {
        notificacion.setIntentos(notificacion.getIntentos() + 1);
        boolean entregada = proveedorNotificaciones.enviar(notificacion);
        if (entregada) {
            notificacion.setEstado(EstadoNotificacion.ENVIADA);
            notificacion.setFechaEnvio(Instant.now());
            notificacion.setError(null);
        } else {
            notificacion.setEstado(EstadoNotificacion.FALLIDA);
            notificacion.setError(ERROR_ENTREGA);
        }
        notificacionRepository.save(notificacion);
    }

    private boolean esCitaRecordable(Cita cita, LocalDate fechaObjetivo) {
        return cita != null
                && fechaObjetivo.equals(cita.getFecha())
                && !ESTADO_CANCELADA.equals(cita.getEstado())
                && cita.getPaciente() != null
                && cita.getPaciente().getId() != null;
    }

    private boolean existeNotificacion(Long pacienteId, TipoNotificacion tipo, Long referenciaId) {
        for (Notificacion notificacion : notificacionRepository.findAll()) {
            if (notificacion.getPaciente() != null
                    && pacienteId.equals(notificacion.getPaciente().getId())
                    && notificacion.getTipo() == tipo
                    && Objects.equals(notificacion.getReferenciaId(), referenciaId)) {
                return true;
            }
        }
        return false;
    }

    private Paciente pacienteDeSolicitud(SolicitudPrueba solicitud) {
        Paciente paciente = solicitud.getPaciente();
        if (paciente == null || paciente.getId() == null) {
            throw new EntidadNoEncontrada("No se ha encontrado el paciente de la solicitud");
        }
        return paciente;
    }

    private String destinatario(Paciente paciente, CanalNotificacion canal) {
        if (canal == CanalNotificacion.SMS) {
            return paciente.getTelefono();
        }
        if (canal == CanalNotificacion.PUSH) {
            return "paciente-" + paciente.getId();
        }
        return paciente.getEmail();
    }

    private CanalNotificacion canal(PoliticaNotificacion politica) {
        return politica.getCanal() == null ? CanalNotificacion.EMAIL : politica.getCanal();
    }

    private int diasAntelacion(PoliticaNotificacion politica) {
        Integer dias = politica.getDiasAntelacion();
        return dias == null ? 0 : dias;
    }

    private int maxIntentos(PoliticaNotificacion politica) {
        Integer maximo = politica.getMaxIntentos();
        return maximo == null ? 1 : maximo;
    }

    private PoliticaNotificacion obtenerPoliticaActiva() {
        return politicaNotificacionRepository.findActiva()
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No hay ninguna política de notificación activa"));
    }

    private void exigirAlgunRol(Usuario usuario, String mensaje, Rol... roles) {
        if (usuario == null) {
            throw new AccesoDenegado(mensaje);
        }
        for (Rol rol : roles) {
            if (usuario.tieneRol(rol)) {
                return;
            }
        }
        throw new AccesoDenegado(mensaje);
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }
}
