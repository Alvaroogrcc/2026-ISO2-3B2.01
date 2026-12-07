package es.sescam.servidor.service;

import java.time.DayOfWeek;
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
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.ListaEsperaRepository;
import es.sescam.servidor.repository.ParametrosMaestrosRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de las listas de espera (CU-15).
 * <p>
 * Aplica el control de acceso por rol, resuelve las solicitudes y citas
 * implicadas, valida las prioridades clínicas, evita duplicados activos, calcula
 * huecos de agenda y audita cada acceso. Los mensajes de error no incluyen datos
 * clínicos.
 * </p>
 */
public class ListaEsperaServiceImpl implements ListaEsperaService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String CANCELADA = "CANCELADA";

    private final ListaEsperaRepository listaEsperaRepository;
    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final CitaRepository citaRepository;
    private final CitaService citaService;
    private final ParametrosMaestrosRepository parametrosMaestrosRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de listas de espera con sus dependencias.
     *
     * @param listaEsperaRepository repositorio de entradas de lista de espera
     * @param solicitudPruebaRepository repositorio de solicitudes de prueba
     * @param citaRepository repositorio de citas
     * @param citaService servicio de citas que confirma la cita asignada
     * @param parametrosMaestrosRepository repositorio de horarios de atención
     * @param auditoria servicio de auditoría
     */
    public ListaEsperaServiceImpl(ListaEsperaRepository listaEsperaRepository,
                                  SolicitudPruebaRepository solicitudPruebaRepository,
                                  CitaRepository citaRepository,
                                  CitaService citaService,
                                  ParametrosMaestrosRepository parametrosMaestrosRepository,
                                  Auditoria auditoria) {
        this.listaEsperaRepository = Objects.requireNonNull(listaEsperaRepository,
                "listaEsperaRepository");
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.citaService = Objects.requireNonNull(citaService, "citaService");
        this.parametrosMaestrosRepository = Objects.requireNonNull(parametrosMaestrosRepository,
                "parametrosMaestrosRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public ListaEspera agregar(Usuario usuario, Long solicitudId, Long citaId, Prioridad prioridad) {
        exigirRolAdministrativo(usuario);
        if (solicitudId == null || citaId == null) {
            throw new ValidacionIncorrecta("La solicitud y la cita son obligatorias");
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la solicitud de prueba indicada"));
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la cita indicada"));
        validarCitaPendienteDelPaciente(cita, solicitud);
        Prioridad prioridadFinal = prioridad == null ? solicitud.getPrioridad() : prioridad;
        validarPrioridad(prioridadFinal);
        TipoPrueba tipoPrueba = solicitud.getTipoPrueba();
        if (tipoPrueba == null || tipoPrueba.getId() == null) {
            throw new EntidadNoEncontrada("No se ha encontrado el tipo de prueba indicado");
        }
        comprobarDuplicadoActivo(solicitudId);
        ListaEspera entrada = new ListaEspera(null, solicitud.getPaciente(), solicitud, tipoPrueba,
                prioridadFinal, Instant.now(), EstadoListaEspera.EN_ESPERA, null, cita.getId());
        ListaEspera guardada = listaEsperaRepository.save(entrada);
        auditar(usuario, "listaEspera/" + guardada.getId(), "ALTA_LISTA_ESPERA");
        return guardada;
    }

    @Override
    public List<ListaEspera> listarPendientes(Usuario usuario, Long tipoPruebaId) {
        exigirRolAdministrativo(usuario);
        auditar(usuario, "listaEspera", "LECTURA_LISTA_ESPERA");
        return ordenarPendientes(candidatasPendientes(tipoPruebaId));
    }

    @Override
    public ListaEspera reordenar(Usuario usuario, Long id, Prioridad nuevaPrioridad) {
        exigirRolAdministrativo(usuario);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la entrada es obligatorio");
        }
        validarPrioridad(nuevaPrioridad);
        ListaEspera entrada = obtenerEntradaExistente(id);
        exigirEstadoEnEspera(entrada);
        entrada.setPrioridad(nuevaPrioridad);
        ListaEspera guardada = listaEsperaRepository.save(entrada);
        auditar(usuario, "listaEspera/" + guardada.getId(), "REORDENACION");
        return guardada;
    }

    @Override
    public void retirar(Usuario usuario, Long id) {
        exigirRolAdministrativo(usuario);
        if (id == null) {
            throw new ValidacionIncorrecta("El identificador de la entrada es obligatorio");
        }
        ListaEspera entrada = obtenerEntradaExistente(id);
        exigirEstadoEnEspera(entrada);
        entrada.setEstado(EstadoListaEspera.RETIRADA);
        ListaEspera guardada = listaEsperaRepository.save(entrada);
        auditar(usuario, "listaEspera/" + guardada.getId(), "RETIRADA");
    }

    @Override
    public Optional<LocalTime> buscarHueco(Usuario usuario, Long doctorId, LocalDate fecha) {
        exigirRolAdministrativo(usuario);
        validarAgenda(doctorId, fecha);
        Optional<LocalTime> hueco = localizarHueco(doctorId, fecha);
        auditar(usuario, "agenda/" + doctorId + "/" + fecha, "CONSULTA_HUECO");
        return hueco;
    }

    @Override
    public ListaEspera asignarSiguiente(Usuario usuario, Long tipoPruebaId, Long doctorId,
                                        LocalDate fecha) {
        exigirRolAdministrativo(usuario);
        if (tipoPruebaId == null) {
            throw new ValidacionIncorrecta("El tipo de prueba es obligatorio");
        }
        validarAgenda(doctorId, fecha);
        List<ListaEspera> pendientes = ordenarPendientes(candidatasPendientes(tipoPruebaId));
        if (pendientes.isEmpty()) {
            throw new EntidadNoEncontrada(
                    "No hay entradas en espera para el tipo de prueba indicado");
        }
        LocalTime hora = localizarHueco(doctorId, fecha)
                .orElseThrow(() -> new ValidacionIncorrecta(
                        "No hay hueco disponible en la agenda del doctor para la fecha indicada"));
        ListaEspera entrada = pendientes.get(0);
        if (entrada.getCitaId() == null) {
            throw new ValidacionIncorrecta("La entrada no tiene una cita pendiente que confirmar");
        }
        citaService.asignarCita(entrada.getCitaId(), fecha, hora, usuario);
        entrada.setEstado(EstadoListaEspera.ASIGNADA);
        entrada.setFechaAsignacion(Instant.now());
        ListaEspera guardada = listaEsperaRepository.save(entrada);
        auditar(usuario, "listaEspera/" + guardada.getId(), "ASIGNACION");
        return guardada;
    }

    private void validarCitaPendienteDelPaciente(Cita cita, SolicitudPrueba solicitud) {
        if (!PENDIENTE.equals(cita.getEstado())) {
            throw new ValidacionIncorrecta("La cita debe estar pendiente para entrar en la lista");
        }
        if (cita.getPaciente() == null || cita.getPaciente().getId() == null
                || solicitud.getPaciente() == null || solicitud.getPaciente().getId() == null
                || !cita.getPaciente().getId().equals(solicitud.getPaciente().getId())) {
            throw new ValidacionIncorrecta("La cita debe pertenecer al paciente de la solicitud");
        }
    }

    private void validarPrioridad(Prioridad prioridad) {
        if (prioridad != Prioridad.URGENTE
                && prioridad != Prioridad.PREFERENTE
                && prioridad != Prioridad.ORDINARIA) {
            throw new ValidacionIncorrecta(
                    "La prioridad debe ser URGENTE, PREFERENTE u ORDINARIA");
        }
    }

    private void comprobarDuplicadoActivo(Long solicitudId) {
        for (ListaEspera entrada : listaEsperaRepository.findByEstado(EstadoListaEspera.EN_ESPERA)) {
            if (entrada.getSolicitud() != null
                    && solicitudId.equals(entrada.getSolicitud().getId())) {
                throw new ValidacionIncorrecta(
                        "La solicitud ya tiene una entrada activa en la lista de espera");
            }
        }
    }

    private ListaEspera obtenerEntradaExistente(Long id) {
        return listaEsperaRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la entrada de lista de espera indicada"));
    }

    private void exigirEstadoEnEspera(ListaEspera entrada) {
        if (entrada.getEstado() != EstadoListaEspera.EN_ESPERA) {
            throw new ValidacionIncorrecta("La entrada no está en espera");
        }
    }

    private List<ListaEspera> candidatasPendientes(Long tipoPruebaId) {
        List<ListaEspera> candidatas = tipoPruebaId == null
                ? listaEsperaRepository.findByEstado(EstadoListaEspera.EN_ESPERA)
                : listaEsperaRepository.findByTipoPruebaId(tipoPruebaId);
        List<ListaEspera> pendientes = new ArrayList<>();
        for (ListaEspera entrada : candidatas) {
            if (entrada != null && entrada.getEstado() == EstadoListaEspera.EN_ESPERA) {
                pendientes.add(entrada);
            }
        }
        return pendientes;
    }

    private List<ListaEspera> ordenarPendientes(List<ListaEspera> pendientes) {
        List<ListaEspera> ordenadas = new ArrayList<>(pendientes);
        ordenadas.sort(Comparator
                .comparingInt((ListaEspera entrada) -> rangoPrioridad(entrada.getPrioridad()))
                .thenComparing(ListaEspera::getFechaEntrada,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return ordenadas;
    }

    private int rangoPrioridad(Prioridad prioridad) {
        if (prioridad == Prioridad.URGENTE) {
            return 0;
        }
        if (prioridad == Prioridad.PREFERENTE) {
            return 1;
        }
        if (prioridad == Prioridad.ORDINARIA) {
            return 2;
        }
        return Integer.MAX_VALUE;
    }

    private void validarAgenda(Long doctorId, LocalDate fecha) {
        if (doctorId == null || fecha == null) {
            throw new ValidacionIncorrecta("El doctor y la fecha son obligatorios");
        }
    }

    private Optional<LocalTime> localizarHueco(Long doctorId, LocalDate fecha) {
        HorarioAtencion horario = horarioActivo(fecha.getDayOfWeek());
        validarHorario(horario);
        int duracion = horario.getDuracionSlotMinutos();
        Set<LocalTime> ocupadas = horasOcupadas(doctorId, fecha);
        LocalTime slot = horario.getHoraInicio();
        while (!slot.plusMinutes(duracion).isAfter(horario.getHoraFin())) {
            if (!ocupadas.contains(slot)) {
                return Optional.of(slot);
            }
            slot = slot.plusMinutes(duracion);
        }
        return Optional.empty();
    }

    private HorarioAtencion horarioActivo(DayOfWeek diaSemana) {
        return parametrosMaestrosRepository.findAllHorarios().stream()
                .filter(Objects::nonNull)
                .filter(horario -> Boolean.TRUE.equals(horario.getActivo()))
                .filter(horario -> diaSemana == horario.getDiaSemana())
                .min(Comparator.comparing(HorarioAtencion::getHoraInicio,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No hay horario de atención activo para el día indicado"));
    }

    private void validarHorario(HorarioAtencion horario) {
        if (horario.getHoraInicio() == null || horario.getHoraFin() == null
                || horario.getDuracionSlotMinutos() == null
                || horario.getDuracionSlotMinutos() <= 0
                || !horario.getHoraInicio().isBefore(horario.getHoraFin())) {
            throw new ValidacionIncorrecta("El horario de atención no tiene una configuración válida");
        }
    }

    private Set<LocalTime> horasOcupadas(Long doctorId, LocalDate fecha) {
        Set<LocalTime> ocupadas = new HashSet<>();
        for (Cita cita : citaRepository.findByDoctorIdAndFecha(doctorId, fecha)) {
            if (cita.getHora() != null && !CANCELADA.equals(cita.getEstado())) {
                ocupadas.add(cita.getHora());
            }
        }
        return ocupadas;
    }

    private void exigirRolAdministrativo(Usuario usuario) {
        if (usuario == null || (!usuario.tieneRol(Rol.ADMINISTRATIVO)
                && !usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA))) {
            throw new AccesoDenegado("Solo el personal administrativo puede gestionar listas de espera");
        }
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }
}
