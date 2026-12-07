package es.sescam.servidor.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.repository.AgendaMedicaRepository;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.DoctorRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de la configuración de agendas
 * médicas (CU-14).
 * <p>
 * Aplica el control de acceso por rol, valida las franjas y capacidades, impide
 * agendas solapadas para el mismo médico, bloquea días por excepciones y calcula
 * la disponibilidad para citación a partir de las agendas activas y las citas no
 * canceladas. Cada operación se audita sin incluir datos clínicos.
 * </p>
 */
public class AgendaMedicaServiceImpl implements AgendaMedicaService {

    private static final String RECURSO = "agenda-medica";
    private static final String CANCELADA = "CANCELADA";

    private final AgendaMedicaRepository agendaMedicaRepository;
    private final DoctorRepository doctorRepository;
    private final CitaRepository citaRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de agendas médicas con sus dependencias.
     *
     * @param agendaMedicaRepository repositorio de agendas y excepciones
     * @param doctorRepository repositorio de médicos
     * @param citaRepository repositorio de citas
     * @param auditoria servicio de auditoría
     */
    public AgendaMedicaServiceImpl(AgendaMedicaRepository agendaMedicaRepository,
                                   DoctorRepository doctorRepository,
                                   CitaRepository citaRepository,
                                   Auditoria auditoria) {
        this.agendaMedicaRepository = Objects.requireNonNull(agendaMedicaRepository,
                "agendaMedicaRepository");
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "doctorRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public AgendaMedica crearAgenda(Usuario solicitante, AgendaMedica agenda) {
        exigirAdministrativo(solicitante);
        validarAgenda(agenda);
        comprobarDoctor(agenda.getDoctorId());
        comprobarSolape(agenda);
        agenda.setId(null);
        AgendaMedica guardada = agendaMedicaRepository.saveAgenda(agenda);
        auditarEscritura(solicitante, guardada.getId(), "CREACION_AGENDA");
        return guardada;
    }

    @Override
    public AgendaMedica actualizarAgenda(Usuario solicitante, Long id, AgendaMedica datos) {
        exigirAdministrativo(solicitante);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la agenda es obligatorio");
        }
        AgendaMedica anterior = agendaMedicaRepository.findAgendaById(id)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la agenda indicada"));
        validarAgenda(datos);
        comprobarDoctor(datos.getDoctorId());
        datos.setId(anterior.getId());
        comprobarSolape(datos);
        AgendaMedica guardada = agendaMedicaRepository.saveAgenda(datos);
        auditarEscritura(solicitante, guardada.getId(), "EDICION_AGENDA");
        return guardada;
    }

    @Override
    public Optional<AgendaMedica> obtenerAgenda(Usuario solicitante, Long id) {
        exigirAdministrativo(solicitante);
        auditarLectura(solicitante, id == null ? RECURSO : RECURSO + "/" + id);
        return agendaMedicaRepository.findAgendaById(id);
    }

    @Override
    public List<AgendaMedica> listarAgendas(Usuario solicitante, Long doctorId) {
        exigirAdministrativo(solicitante);
        List<AgendaMedica> agendas = doctorId == null
                ? agendaMedicaRepository.findAllAgendas()
                : agendaMedicaRepository.findAgendasByDoctorId(doctorId);
        agendas.sort(Comparator.comparing(AgendaMedica::getFecha)
                .thenComparing(AgendaMedica::getHoraInicio));
        auditarLectura(solicitante, doctorId == null ? RECURSO : RECURSO + "/doctor/" + doctorId);
        return agendas;
    }

    @Override
    public void eliminarAgenda(Usuario solicitante, Long id) {
        exigirAdministrativo(solicitante);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la agenda es obligatorio");
        }
        agendaMedicaRepository.findAgendaById(id)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la agenda indicada"));
        agendaMedicaRepository.deleteAgenda(id);
        auditarEscritura(solicitante, id, "ELIMINACION_AGENDA");
    }

    @Override
    public ExcepcionAgenda bloquearExcepcion(Usuario solicitante, ExcepcionAgenda excepcion) {
        exigirAdministrativo(solicitante);
        validarExcepcion(excepcion);
        comprobarDoctor(excepcion.getDoctorId());
        excepcion.setId(null);
        ExcepcionAgenda guardada = agendaMedicaRepository.saveExcepcion(excepcion);
        auditarEscritura(solicitante, guardada.getId(), "BLOQUEO_EXCEPCION");
        return guardada;
    }

    @Override
    public List<ExcepcionAgenda> listarExcepciones(Usuario solicitante, Long doctorId) {
        exigirAdministrativo(solicitante);
        auditarLectura(solicitante, doctorId == null
                ? RECURSO + "/excepciones"
                : RECURSO + "/doctor/" + doctorId + "/excepciones");
        return doctorId == null
                ? agendaMedicaRepository.findAllExcepciones()
                : agendaMedicaRepository.findExcepcionesByDoctorId(doctorId);
    }

    @Override
    public void eliminarExcepcion(Usuario solicitante, Long id) {
        exigirAdministrativo(solicitante);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la excepción es obligatorio");
        }
        agendaMedicaRepository.findExcepcionById(id)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la excepción de agenda indicada"));
        agendaMedicaRepository.deleteExcepcion(id);
        auditarEscritura(solicitante, id, "ELIMINACION_EXCEPCION");
    }

    @Override
    public List<HuecoAgenda> consultarDisponibilidad(Usuario solicitante, Long doctorId,
                                                     LocalDate desde, LocalDate hasta) {
        exigirAdministrativo(solicitante);
        if (doctorId == null) {
            throw new ValidacionIncorrecta("El médico es obligatorio para consultar la disponibilidad");
        }
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ValidacionIncorrecta("El periodo de la disponibilidad no es válido");
        }
        comprobarDoctor(doctorId);

        List<HuecoAgenda> disponibilidad = new ArrayList<>();
        LocalDate fecha = desde;
        while (!fecha.isAfter(hasta)) {
            if (!estaBloqueada(doctorId, fecha)) {
                List<Cita> citas = citasNoCanceladas(doctorId, fecha);
                for (AgendaMedica agenda : agendaMedicaRepository
                        .findAgendasByDoctorIdAndFecha(doctorId, fecha)) {
                    if (Boolean.TRUE.equals(agenda.getActiva())) {
                        disponibilidad.add(calcularHueco(agenda, citas));
                    }
                }
            }
            fecha = fecha.plusDays(1);
        }
        disponibilidad.sort(Comparator.comparing(HuecoAgenda::getFecha)
                .thenComparing(HuecoAgenda::getHoraInicio));
        auditarLectura(solicitante, RECURSO + "/doctor/" + doctorId + "/disponibilidad");
        return disponibilidad;
    }

    private void exigirAdministrativo(Usuario solicitante) {
        if (solicitante == null || (!solicitante.tieneRol(Rol.ADMINISTRATIVO)
                && !solicitante.tieneRol(Rol.ADMINISTRADOR_SISTEMA))) {
            throw new AccesoDenegado("Solo admisión puede configurar agendas médicas");
        }
    }

    private void validarAgenda(AgendaMedica agenda) {
        if (agenda == null) {
            throw new ValidacionIncorrecta("La agenda no puede ser nula");
        }
        if (agenda.getDoctorId() == null) {
            throw new ValidacionIncorrecta("El médico de la agenda es obligatorio");
        }
        if (agenda.getFecha() == null) {
            throw new ValidacionIncorrecta("La fecha de la agenda es obligatoria");
        }
        if (agenda.getHoraInicio() == null || agenda.getHoraFin() == null) {
            throw new ValidacionIncorrecta("La hora de inicio y de fin son obligatorias");
        }
        if (!agenda.getHoraInicio().isBefore(agenda.getHoraFin())) {
            throw new ValidacionIncorrecta("La hora de inicio debe ser anterior a la hora de fin");
        }
        if (agenda.getCapacidad() == null || agenda.getCapacidad() <= 0) {
            throw new ValidacionIncorrecta("La capacidad de la agenda debe ser mayor que cero");
        }
        if (agenda.getActiva() == null) {
            throw new ValidacionIncorrecta("Debe indicarse si la agenda está activa");
        }
    }

    private void validarExcepcion(ExcepcionAgenda excepcion) {
        if (excepcion == null) {
            throw new ValidacionIncorrecta("La excepción de agenda no puede ser nula");
        }
        if (excepcion.getDoctorId() == null) {
            throw new ValidacionIncorrecta("El médico de la excepción es obligatorio");
        }
        if (excepcion.getFechaInicio() == null || excepcion.getFechaFin() == null) {
            throw new ValidacionIncorrecta("El periodo de la excepción es obligatorio");
        }
        if (excepcion.getFechaInicio().isAfter(excepcion.getFechaFin())) {
            throw new ValidacionIncorrecta(
                    "La fecha de inicio no puede ser posterior a la fecha de fin");
        }
        if (excepcion.getMotivo() == null || excepcion.getMotivo().isBlank()) {
            throw new ValidacionIncorrecta("El motivo de la excepción es obligatorio");
        }
    }

    private void comprobarDoctor(Long doctorId) {
        if (doctorRepository.findById(doctorId).isEmpty()) {
            throw new EntidadNoEncontrada("No se ha encontrado el médico indicado");
        }
    }

    private void comprobarSolape(AgendaMedica agenda) {
        if (!Boolean.TRUE.equals(agenda.getActiva())) {
            return;
        }
        for (AgendaMedica otra : agendaMedicaRepository.findAgendasByDoctorIdAndFecha(
                agenda.getDoctorId(), agenda.getFecha())) {
            if (Boolean.TRUE.equals(otra.getActiva()) && !mismoId(agenda, otra)
                    && agenda.getHoraInicio().isBefore(otra.getHoraFin())
                    && otra.getHoraInicio().isBefore(agenda.getHoraFin())) {
                throw new ValidacionIncorrecta(
                        "La agenda se solapa con otra agenda activa del mismo médico y día");
            }
        }
    }

    private boolean mismoId(AgendaMedica una, AgendaMedica otra) {
        return una.getId() != null && una.getId().equals(otra.getId());
    }

    private boolean estaBloqueada(Long doctorId, LocalDate fecha) {
        for (ExcepcionAgenda excepcion
                : agendaMedicaRepository.findExcepcionesByDoctorId(doctorId)) {
            if (excepcion.getFechaInicio() != null && excepcion.getFechaFin() != null
                    && !fecha.isBefore(excepcion.getFechaInicio())
                    && !fecha.isAfter(excepcion.getFechaFin())) {
                return true;
            }
        }
        return false;
    }

    private List<Cita> citasNoCanceladas(Long doctorId, LocalDate fecha) {
        List<Cita> resultado = new ArrayList<>();
        for (Cita cita : citaRepository.findByDoctorIdAndFecha(doctorId, fecha)) {
            if (!CANCELADA.equals(cita.getEstado())) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    private HuecoAgenda calcularHueco(AgendaMedica agenda, List<Cita> citas) {
        int capacidad = agenda.getCapacidad();
        long minutos = Duration.between(agenda.getHoraInicio(), agenda.getHoraFin()).toMinutes();
        long duracionSlot = Math.max(1, minutos / capacidad);

        List<LocalTime> horasLibres = new ArrayList<>();
        int ocupados = 0;
        for (int indice = 0; indice < capacidad; indice++) {
            LocalTime inicioSlot = agenda.getHoraInicio().plusMinutes(duracionSlot * indice);
            if (!inicioSlot.isBefore(agenda.getHoraFin())) {
                break;
            }
            LocalTime finSlot = inicioSlot.plusMinutes(duracionSlot);
            if (hayCitaEnSlot(citas, inicioSlot, finSlot)) {
                ocupados++;
            } else {
                horasLibres.add(inicioSlot);
            }
        }
        int libres = capacidad - ocupados;
        return new HuecoAgenda(agenda.getFecha(), agenda.getHoraInicio(), agenda.getHoraFin(),
                capacidad, ocupados, libres, horasLibres);
    }

    private boolean hayCitaEnSlot(List<Cita> citas, LocalTime inicioSlot, LocalTime finSlot) {
        for (Cita cita : citas) {
            if (cita.getHora() != null && !cita.getHora().isBefore(inicioSlot)
                    && cita.getHora().isBefore(finSlot)) {
                return true;
            }
        }
        return false;
    }

    private void auditarLectura(Usuario solicitante, String recurso) {
        auditoria.registrarAcceso(solicitante.getId(), recurso, "LECTURA_AGENDA",
                Instant.now());
    }

    private void auditarEscritura(Usuario solicitante, Long id, String accion) {
        Instant ahora = Instant.now();
        auditoria.registrarAcceso(solicitante.getId(), RECURSO + "/" + id, accion, ahora);
        auditoria.registrarEvento("CU14_AGENDA_MEDICA",
                accion + " por " + solicitante.getNombreUsuario(), ahora);
    }
}
