package es.sescam.servidor.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.DoctorRepository;
import es.sescam.servidor.repository.ParametrosMaestrosRepository;
import es.sescam.servidor.repository.RegistroRealizacionRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de la consulta del estado de solicitudes y agendas (CU-08).
 * <p>
 * Resuelve el doctor de la sesión a partir de su DNI, filtra las solicitudes por
 * prescriptor, calcula la disponibilidad de la agenda con los horarios de
 * atención y las citas no canceladas, y permite a admisión actualizar el estado
 * de tramitación. Cada operación se audita.
 * </p>
 */
public class EstadoSolicitudesServiceImpl implements EstadoSolicitudesService {

    private static final String CANCELADA = "CANCELADA";

    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final DoctorRepository doctorRepository;
    private final CitaRepository citaRepository;
    private final RegistroRealizacionRepository registroRealizacionRepository;
    private final ParametrosMaestrosRepository parametrosMaestrosRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de estado de solicitudes con sus dependencias.
     *
     * @param solicitudPruebaRepository repositorio de solicitudes
     * @param doctorRepository repositorio de médicos
     * @param citaRepository repositorio de citas
     * @param registroRealizacionRepository repositorio de realizaciones
     * @param parametrosMaestrosRepository repositorio de horarios
     * @param auditoria servicio de auditoría
     */
    public EstadoSolicitudesServiceImpl(SolicitudPruebaRepository solicitudPruebaRepository,
                                        DoctorRepository doctorRepository,
                                        CitaRepository citaRepository,
                                        RegistroRealizacionRepository registroRealizacionRepository,
                                        ParametrosMaestrosRepository parametrosMaestrosRepository,
                                        Auditoria auditoria) {
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "doctorRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.registroRealizacionRepository = Objects.requireNonNull(
                registroRealizacionRepository, "registroRealizacionRepository");
        this.parametrosMaestrosRepository = Objects.requireNonNull(parametrosMaestrosRepository,
                "parametrosMaestrosRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public List<SolicitudEstado> listarMisSolicitudes(Usuario medico) {
        Doctor doctor = exigirDoctor(medico);
        List<SolicitudEstado> resultado = new ArrayList<>();
        for (SolicitudPrueba solicitud : solicitudPruebaRepository.findByDoctorId(doctor.getId())) {
            resultado.add(convertir(solicitud));
        }
        resultado.sort(Comparator.comparing(SolicitudEstado::getFechaSolicitud,
                Comparator.nullsLast(Comparator.reverseOrder())));
        auditar(medico, "solicitudes/doctor/" + doctor.getId(), "LECTURA");
        return resultado;
    }

    @Override
    public SolicitudEstado obtenerDetalle(Usuario medico, Long solicitudId) {
        Doctor doctor = exigirDoctor(medico);
        if (solicitudId == null) {
            throw new ValidacionIncorrecta("El identificador de la solicitud es obligatorio");
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la solicitud de prueba indicada"));
        if (solicitud.getDoctor() == null
                || !Objects.equals(solicitud.getDoctor().getId(), doctor.getId())) {
            throw new AccesoDenegado("No puede consultar solicitudes de otro médico");
        }
        auditar(medico, "solicitud/" + solicitudId, "LECTURA_DETALLE");
        return convertir(solicitud);
    }

    @Override
    public List<HuecoAgenda> listarDisponibilidadAgenda(Usuario medico, LocalDate desde,
                                                        LocalDate hasta) {
        Doctor doctor = exigirDoctor(medico);
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ValidacionIncorrecta("El periodo de la agenda no es válido");
        }
        List<HuecoAgenda> disponibilidad = new ArrayList<>();
        LocalDate fecha = desde;
        while (!fecha.isAfter(hasta)) {
            HorarioAtencion horario = horarioActivo(fecha);
            if (horario != null) {
                disponibilidad.add(calcularHueco(doctor, fecha, horario));
            }
            fecha = fecha.plusDays(1);
        }
        auditar(medico, "agenda/doctor/" + doctor.getId(), "LECTURA_AGENDA");
        return disponibilidad;
    }

    @Override
    public SolicitudEstado actualizarEstado(Usuario usuario, Long solicitudId,
                                            EstadoSolicitud nuevoEstado) {
        exigirAdministrativo(usuario);
        if (solicitudId == null || nuevoEstado == null) {
            throw new ValidacionIncorrecta("La solicitud y el nuevo estado son obligatorios");
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la solicitud de prueba indicada"));
        validarTransicion(solicitud.getEstado(), nuevoEstado);
        solicitud.setEstado(nuevoEstado);
        SolicitudPrueba guardada = solicitudPruebaRepository.save(solicitud);
        auditar(usuario, "solicitud/" + solicitudId, "CAMBIO_ESTADO");
        return convertir(guardada);
    }

    private Doctor exigirDoctor(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.MEDICO)) {
            throw new AccesoDenegado("Solo los médicos pueden consultar sus solicitudes y agendas");
        }
        return doctorRepository.findByDni(usuario.getDni())
                .orElseThrow(() -> new AccesoDenegado(
                        "No se ha podido identificar al médico de la sesión"));
    }

    private void exigirAdministrativo(Usuario usuario) {
        if (usuario == null
                || !(usuario.tieneRol(Rol.ADMINISTRATIVO)
                        || usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA))) {
            throw new AccesoDenegado(
                    "Solo admisión o el administrador pueden actualizar el estado de una solicitud");
        }
    }

    private void validarTransicion(EstadoSolicitud actual, EstadoSolicitud nuevo) {
        if (!transicionesPermitidas(actual).contains(nuevo)) {
            throw new ValidacionIncorrecta("La transición de estado no está permitida");
        }
    }

    private Set<EstadoSolicitud> transicionesPermitidas(EstadoSolicitud actual) {
        if (actual == EstadoSolicitud.PENDIENTE) {
            return Set.of(EstadoSolicitud.CITADA, EstadoSolicitud.CANCELADA);
        }
        if (actual == EstadoSolicitud.CITADA) {
            return Set.of(EstadoSolicitud.REALIZADA, EstadoSolicitud.CANCELADA);
        }
        if (actual == EstadoSolicitud.REALIZADA) {
            return Set.of(EstadoSolicitud.INFORMADA);
        }
        return Set.of();
    }

    private SolicitudEstado convertir(SolicitudPrueba solicitud) {
        Paciente paciente = solicitud.getPaciente();
        TipoPrueba tipoPrueba = solicitud.getTipoPrueba();
        Cita cita = citaDeSolicitud(solicitud.getId());
        return new SolicitudEstado(
                solicitud.getId(),
                paciente == null ? null : paciente.getId(),
                paciente == null ? null : nombrePaciente(paciente),
                tipoPrueba == null ? null : tipoPrueba.getId(),
                tipoPrueba == null ? null : tipoPrueba.getNombre(),
                solicitud.getPrioridad(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud(),
                cita == null ? null : cita.getId(),
                cita == null ? null : cita.getFecha(),
                cita == null ? null : cita.getHora(),
                cita == null ? null : cita.getEstado());
    }

    private Cita citaDeSolicitud(Long solicitudId) {
        Optional<RegistroRealizacion> registro =
                registroRealizacionRepository.findBySolicitudId(solicitudId);
        if (registro.isEmpty() || registro.get().getCitaId() == null) {
            return null;
        }
        return citaRepository.findById(registro.get().getCitaId()).orElse(null);
    }

    private String nombrePaciente(Paciente paciente) {
        String nombre = paciente.getNombre() == null ? "" : paciente.getNombre();
        String apellidos = paciente.getApellidos() == null ? "" : paciente.getApellidos();
        return (nombre + " " + apellidos).trim();
    }

    private HorarioAtencion horarioActivo(LocalDate fecha) {
        return parametrosMaestrosRepository.findAllHorarios().stream()
                .filter(Objects::nonNull)
                .filter(horario -> Boolean.TRUE.equals(horario.getActivo()))
                .filter(horario -> fecha.getDayOfWeek() == horario.getDiaSemana())
                .min(Comparator.comparing(HorarioAtencion::getHoraInicio,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private HuecoAgenda calcularHueco(Doctor doctor, LocalDate fecha, HorarioAtencion horario) {
        if (horario.getHoraInicio() == null || horario.getHoraFin() == null
                || horario.getDuracionSlotMinutos() == null
                || horario.getDuracionSlotMinutos() <= 0
                || !horario.getHoraInicio().isBefore(horario.getHoraFin())) {
            throw new ValidacionIncorrecta(
                    "El horario de atención no tiene una configuración válida");
        }
        Set<LocalTime> ocupadas = new HashSet<>();
        for (Cita cita : citaRepository.findByDoctorIdAndFecha(doctor.getId(), fecha)) {
            if (cita.getHora() != null && !CANCELADA.equals(cita.getEstado())) {
                ocupadas.add(cita.getHora());
            }
        }
        List<LocalTime> libres = new ArrayList<>();
        int total = 0;
        int duracion = horario.getDuracionSlotMinutos();
        LocalTime slot = horario.getHoraInicio();
        while (!slot.plusMinutes(duracion).isAfter(horario.getHoraFin())) {
            total++;
            if (!ocupadas.contains(slot)) {
                libres.add(slot);
            }
            slot = slot.plusMinutes(duracion);
        }
        return new HuecoAgenda(fecha, horario.getHoraInicio(), horario.getHoraFin(), total,
                total - libres.size(), libres.size(), libres);
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }
}
