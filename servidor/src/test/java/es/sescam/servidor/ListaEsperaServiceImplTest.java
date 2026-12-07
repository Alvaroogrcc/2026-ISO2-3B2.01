package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepository;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaService;
import es.sescam.servidor.service.ListaEsperaServiceImpl;

/**
 * Pruebas unitarias de las reglas de negocio de las listas de espera (CU-15).
 */
class ListaEsperaServiceImplTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);
    private static final Instant BASE = Instant.parse("2026-11-20T00:00:00Z");

    private ListaEsperaRepositoryMemoria listaEsperaRepository;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private CitaRepositoryMemoria citaRepository;
    private ParametrosMaestrosRepositoryMemoria parametrosRepository;
    private AuditoriaStub auditoria;
    private CitaServiceEspia citaService;
    private ListaEsperaServiceImpl servicio;

    private Paciente paciente;
    private Paciente otroPaciente;
    private Doctor doctor;
    private TipoPrueba tipoPrueba;
    private SolicitudPrueba solicitud;
    private Cita citaPendiente;
    private Usuario administrativo;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        listaEsperaRepository = new ListaEsperaRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        citaRepository = new CitaRepositoryMemoria();
        parametrosRepository = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        citaService = new CitaServiceEspia();

        paciente = new Paciente(1L, "Ana", "Lopez", "123", null, "600", "a@b", "dir", "HC1");
        otroPaciente = new Paciente(2L, "Luis", "Gomez", "456", null, "601", "l@b", "dir", "HC2");
        doctor = new Doctor(2L, "Marta", "Ruiz", "789", "C1", "Radio", "700", "m@b");
        tipoPrueba = new TipoPrueba(10L, "Radiografía", null, "Sala", 15, null, false, false,
                null, Prioridad.ORDINARIA, false);
        solicitud = solicitudRepository.save(nuevaSolicitud(paciente, Prioridad.ORDINARIA,
                tipoPrueba, 100L));
        citaPendiente = citaRepository.save(nuevaCita("PENDIENTE", paciente));

        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        servicio = new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                citaRepository, citaService, parametrosRepository, auditoria);
    }

    @Test
    void soloElRolAdministrativoPuedeGestionarLaLista() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPendientes(medico, null));
        assertThrows(AccesoDenegado.class,
                () -> servicio.agregar(null, solicitud.getId(), citaPendiente.getId(), null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void agregarRegistraUnaEntradaEnEsperaYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);

        assertNotNull(entrada.getId());
        assertEquals(EstadoListaEspera.EN_ESPERA, entrada.getEstado());
        assertEquals(Prioridad.URGENTE, entrada.getPrioridad());
        assertEquals(paciente, entrada.getPaciente());
        assertEquals(solicitud, entrada.getSolicitud());
        assertEquals(tipoPrueba, entrada.getTipoPrueba());
        assertEquals(citaPendiente.getId(), entrada.getCitaId());
        assertNotNull(entrada.getFechaEntrada());
        assertNull(entrada.getFechaAsignacion());
        assertEquals(1, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("adm-1"));
        assertTrue(auditoria.getEventos().get(0).contains("ALTA_LISTA_ESPERA"));
    }

    @Test
    void agregarSinPrioridadUsaLaDeLaSolicitud() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), null);

        assertEquals(Prioridad.ORDINARIA, entrada.getPrioridad());
    }

    @Test
    void agregarRechazaPrioridadesNoAdmitidas() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), citaPendiente.getId(),
                        Prioridad.BAJA));

        assertTrue(listaEsperaRepository.findAll().isEmpty());
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void agregarEvitaDuplicadosActivosPorSolicitud() {
        servicio.agregar(administrativo, solicitud.getId(), citaPendiente.getId(),
                Prioridad.URGENTE);
        Cita otraCita = citaRepository.save(nuevaCita("PENDIENTE", paciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), otraCita.getId(),
                        Prioridad.URGENTE));
        assertEquals(1, listaEsperaRepository.findAll().size());
    }

    @Test
    void agregarRechazaCitaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), 999L, null));
    }

    @Test
    void agregarRechazaCitaNoPendiente() {
        Cita confirmada = citaRepository.save(nuevaCita("CONFIRMADA", paciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), confirmada.getId(), null));
    }

    @Test
    void agregarRechazaCitaDeOtroPaciente() {
        Cita ajena = citaRepository.save(nuevaCita("PENDIENTE", otroPaciente));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), ajena.getId(), null));
    }

    @Test
    void listarPendientesOrdenaPorPrioridadYAntiguedad() {
        ListaEspera ordinaria = guardarEntrada(Prioridad.ORDINARIA, BASE.plusSeconds(4), 10L);
        ListaEspera urgenteNueva = guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(2), 10L);
        ListaEspera preferente = guardarEntrada(Prioridad.PREFERENTE, BASE.plusSeconds(3), 10L);
        ListaEspera urgenteAntigua = guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(1), 10L);
        ListaEspera asignada = guardarEntrada(Prioridad.URGENTE, BASE, 10L);
        asignada.setEstado(EstadoListaEspera.ASIGNADA);
        listaEsperaRepository.save(asignada);
        ListaEspera otroTipo = guardarEntrada(Prioridad.URGENTE, BASE.plusMillis(500), 20L);

        List<ListaEspera> resultado = servicio.listarPendientes(administrativo, null);

        assertEquals(List.of(otroTipo.getId(), urgenteAntigua.getId(), urgenteNueva.getId(),
                preferente.getId(), ordinaria.getId()),
                resultado.stream().map(ListaEspera::getId).toList());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("LECTURA_LISTA_ESPERA")));
    }

    @Test
    void listarPendientesFiltraPorTipoDePrueba() {
        ListaEspera delTipo = guardarEntrada(Prioridad.ORDINARIA, BASE, 10L);
        guardarEntrada(Prioridad.URGENTE, BASE.plusSeconds(1), 20L);

        List<ListaEspera> resultado = servicio.listarPendientes(administrativo, 10L);

        assertEquals(List.of(delTipo.getId()), resultado.stream().map(ListaEspera::getId).toList());
    }

    @Test
    void reordenarCambiaLaPrioridadYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        ListaEspera reordenada = servicio.reordenar(administrativo, entrada.getId(),
                Prioridad.PREFERENTE);

        assertEquals(Prioridad.PREFERENTE, reordenada.getPrioridad());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("REORDENACION")));
    }

    @Test
    void reordenarRechazaPrioridadInvalidaEntradaInexistenteYNoEnEspera() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.BAJA));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reordenar(administrativo, 999L, Prioridad.URGENTE));

        entrada.setEstado(EstadoListaEspera.RETIRADA);
        listaEsperaRepository.save(entrada);
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.URGENTE));
    }

    @Test
    void retirarMarcaLaEntradaYAudita() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.ORDINARIA);

        servicio.retirar(administrativo, entrada.getId());

        assertEquals(EstadoListaEspera.RETIRADA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
        assertTrue(auditoria.getEventos().stream().anyMatch(evento -> evento.contains("RETIRADA")));
    }

    @Test
    void retirarRechazaEntradaInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.retirar(administrativo, 999L));
    }

    @Test
    void buscarHuecoSinHorarioActivoLanzaEntidadNoEncontrada() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoDevuelveElPrimerSlotLibreYAudita() {
        guardarHorario();

        Optional<LocalTime> hueco = servicio.buscarHueco(administrativo, doctor.getId(), LUNES);

        assertEquals(Optional.of(LocalTime.of(9, 0)), hueco);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("CONSULTA_HUECO")));
    }

    @Test
    void buscarHuecoIgnoraLasCitasCanceladas() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CANCELADA", paciente,
                doctor));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoSaltaLosSlotsOcupados() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CONFIRMADA", paciente,
                doctor));

        assertEquals(Optional.of(LocalTime.of(9, 30)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoDevuelveVacioCuandoNoQuedanSlots() {
        guardarHorario();
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(9, 30),
                LocalTime.of(10, 0), LocalTime.of(10, 30))) {
            citaRepository.save(new Cita(null, LUNES, hora, "PENDIENTE", paciente, doctor));
        }

        assertTrue(servicio.buscarHueco(administrativo, doctor.getId(), LUNES).isEmpty());
    }

    @Test
    void asignarSiguienteSinEntradasLanzaEntidadNoEncontrada() {
        guardarHorario();

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.asignarSiguiente(administrativo, tipoPrueba.getId(), doctor.getId(),
                        LUNES));
    }

    @Test
    void asignarSiguienteSinHuecoLanzaValidacionYNoConfirmaLaCita() {
        guardarHorario();
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);
        for (LocalTime hora : List.of(LocalTime.of(9, 0), LocalTime.of(9, 30),
                LocalTime.of(10, 0), LocalTime.of(10, 30))) {
            citaRepository.save(new Cita(null, LUNES, hora, "PENDIENTE", paciente, doctor));
        }

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarSiguiente(administrativo, tipoPrueba.getId(), doctor.getId(),
                        LUNES));
        assertEquals(0, citaService.llamadas);
        assertEquals(EstadoListaEspera.EN_ESPERA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
    }

    @Test
    void asignarSiguienteMarcaAsignadaConfirmaLaCitaYAudita() {
        guardarHorario();
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.URGENTE);

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertNotNull(asignada.getFechaAsignacion());
        assertEquals(1, citaService.llamadas);
        assertEquals(citaPendiente.getId(), citaService.ultimoCitaId);
        assertEquals(LUNES, citaService.ultimaFecha);
        assertEquals(LocalTime.of(9, 0), citaService.ultimaHora);
        assertEquals(administrativo, citaService.ultimoUsuario);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("ASIGNACION")));
        assertTrue(servicio.listarPendientes(administrativo, null).stream()
                .noneMatch(pendiente -> pendiente.getId().equals(entrada.getId())));
    }

    @Test
    void agregarRechazaSolicitudYCitaNulas() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, null, citaPendiente.getId(), null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), null, null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }

    @Test
    void agregarRechazaSolicitudInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, 999L, citaPendiente.getId(), null));
    }

    @Test
    void agregarRechazaSolicitudesSinTipoDePrueba() {
        SolicitudPrueba sinTipo = solicitudRepository.save(nuevaSolicitud(paciente,
                Prioridad.ORDINARIA, null, 210L));
        TipoPrueba tipoSinId = new TipoPrueba(null, "Sin id", null, "Sala", 15, null, false,
                false, null, Prioridad.ORDINARIA, false);
        SolicitudPrueba conTipoSinId = solicitudRepository.save(nuevaSolicitud(paciente,
                Prioridad.ORDINARIA, tipoSinId, 211L));

        assertThrows(EntidadNoEncontrada.class, () -> servicio.agregar(administrativo,
                sinTipo.getId(), citaPendiente.getId(), null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.agregar(administrativo,
                conTipoSinId.getId(), citaPendiente.getId(), null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }

    @Test
    void agregarIgnoraEntradasActivasSinSolicitudODeOtraSolicitud() {
        listaEsperaRepository.save(new ListaEspera(null, paciente, null, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, 1L));
        SolicitudPrueba otraSolicitud = nuevaSolicitud(paciente, Prioridad.ORDINARIA,
                tipoPrueba, 300L);
        listaEsperaRepository.save(new ListaEspera(null, paciente, otraSolicitud, tipoPrueba,
                Prioridad.ORDINARIA, BASE, EstadoListaEspera.EN_ESPERA, null, 1L));

        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(),
                citaPendiente.getId(), Prioridad.PREFERENTE);

        assertEquals(solicitud.getId(), entrada.getSolicitud().getId());
        assertEquals(3, listaEsperaRepository.findAll().size());
    }

    @Test
    void agregarValidaElPacienteDeLaCitaYDeLaSolicitud() {
        Cita citaSinPaciente = citaRepository.save(new Cita(null, null, null, "PENDIENTE",
                null, doctor));
        Paciente pacienteSinId = new Paciente(null, "Sin", "Id", "000", null, "1", "x@y", "d",
                "HCX");
        Cita citaConPacienteSinId = citaRepository.save(new Cita(null, null, null, "PENDIENTE",
                pacienteSinId, doctor));
        SolicitudPrueba solicitudSinPaciente = solicitudRepository.save(nuevaSolicitud(null,
                Prioridad.ORDINARIA, tipoPrueba, 220L));
        SolicitudPrueba solicitudConPacienteSinId = solicitudRepository.save(nuevaSolicitud(
                pacienteSinId, Prioridad.ORDINARIA, tipoPrueba, 221L));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitud.getId(), citaSinPaciente.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitud.getId(), citaConPacienteSinId.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitudSinPaciente.getId(), citaPendiente.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                solicitudConPacienteSinId.getId(), citaPendiente.getId(), null));
        assertTrue(listaEsperaRepository.findAll().isEmpty());
    }

    @Test
    void reordenarYRetirarRechazanIdentificadoresNulos() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, null, Prioridad.URGENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.retirar(administrativo, null));
    }

    @Test
    void reordenarYRetirarRechazanEntradasAsignadas() {
        ListaEspera entrada = listaEsperaRepository.save(new ListaEspera(null, paciente,
                solicitud, tipoPrueba, Prioridad.URGENTE, BASE, EstadoListaEspera.ASIGNADA,
                BASE, 1L));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.PREFERENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.retirar(administrativo, entrada.getId()));
        assertEquals(EstadoListaEspera.ASIGNADA,
                listaEsperaRepository.findById(entrada.getId()).orElseThrow().getEstado());
    }

    @Test
    void asignarSiguienteRechazaTipoDePruebaAgendaYEntradaSinCita() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                null, doctor.getId(), LUNES));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), null, LUNES));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), null));

        guardarHorario();
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), LUNES));
        assertEquals(0, citaService.llamadas);
    }

    @Test
    void asignarSiguienteOrdenaAlFinalLasPrioridadesDesconocidas() {
        guardarHorario();
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.BAJA, BASE, EstadoListaEspera.EN_ESPERA, null, 50L));
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.ORDINARIA, BASE.plusSeconds(5), EstadoListaEspera.EN_ESPERA, null, 60L));

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertEquals(60L, asignada.getCitaId());
        assertEquals(60L, citaService.ultimoCitaId);
    }

    @Test
    void buscarHuecoRechazaHorariosMalConfigurados() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, null,
                LocalTime.of(11, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), null, 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), null, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.THURSDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 0, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), -5, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.SATURDAY,
                LocalTime.of(11, 0), LocalTime.of(9, 0), 30, true));

        for (int dia = 0; dia < 6; dia++) {
            LocalDate fecha = LUNES.plusDays(dia);
            assertThrows(ValidacionIncorrecta.class,
                    () -> servicio.buscarHueco(administrativo, doctor.getId(), fecha),
                    "El horario del día " + fecha + " debería rechazarse");
        }
    }

    @Test
    void buscarHuecoEligeElHorarioQueEmpiezaAntes() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 30, true));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void buscarHuecoIgnoraLasCitasSinHora() {
        guardarHorario();
        citaRepository.save(new Cita(null, LUNES, null, "PENDIENTE", paciente, doctor));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    void listarPendientesDescartaCandidatasNulasYNoEnEspera() {
        ListaEspera sinFecha = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, null, EstadoListaEspera.EN_ESPERA, null, 1L);
        ListaEspera conFecha = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.EN_ESPERA, null, 1L);
        ListaEspera asignada = new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, BASE, EstadoListaEspera.ASIGNADA, null, 1L);
        List<ListaEspera> candidatas = new ArrayList<>();
        candidatas.add(null);
        candidatas.add(asignada);
        candidatas.add(sinFecha);
        candidatas.add(conFecha);
        ListaEsperaServiceImpl servicioConCandidatas = new ListaEsperaServiceImpl(
                new ListaEsperaRepositoryFalso(candidatas), solicitudRepository, citaRepository,
                citaService, parametrosRepository, auditoria);

        List<ListaEspera> resultado = servicioConCandidatas.listarPendientes(administrativo,
                null);

        assertEquals(List.of(conFecha, sinFecha), resultado);
    }

    private void guardarHorario() {
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, true));
    }

    /**
     * Doble del repositorio que devuelve exactamente las candidatas indicadas.
     */
    private static final class ListaEsperaRepositoryFalso implements ListaEsperaRepository {

        private final List<ListaEspera> candidatas;

        private ListaEsperaRepositoryFalso(List<ListaEspera> candidatas) {
            this.candidatas = new ArrayList<>(candidatas);
        }

        @Override
        public List<ListaEspera> findAll() {
            return new ArrayList<>(candidatas);
        }

        @Override
        public Optional<ListaEspera> findById(Long id) {
            return Optional.empty();
        }

        @Override
        public ListaEspera save(ListaEspera entrada) {
            return entrada;
        }

        @Override
        public List<ListaEspera> findByEstado(EstadoListaEspera estado) {
            return new ArrayList<>(candidatas);
        }

        @Override
        public List<ListaEspera> findByTipoPruebaId(Long tipoPruebaId) {
            return new ArrayList<>(candidatas);
        }

        @Override
        public List<ListaEspera> findByPacienteId(Long pacienteId) {
            return new ArrayList<>(candidatas);
        }
    }

    private ListaEspera guardarEntrada(Prioridad prioridad, Instant fechaEntrada,
                                       Long tipoPruebaId) {
        TipoPrueba tipo = new TipoPrueba(tipoPruebaId, "Prueba " + tipoPruebaId, null, "Sala",
                15, null, false, false, null, prioridad, false);
        SolicitudPrueba solicitudEntrada = nuevaSolicitud(paciente, prioridad, tipo,
                100L + listaEsperaRepository.findAll().size());
        return listaEsperaRepository.save(new ListaEspera(null, paciente, solicitudEntrada, tipo,
                prioridad, fechaEntrada, EstadoListaEspera.EN_ESPERA, null, 1L));
    }

    private SolicitudPrueba nuevaSolicitud(Paciente pacienteSolicitud, Prioridad prioridad,
                                           TipoPrueba tipo, Long id) {
        return new SolicitudPrueba(id, BASE, prioridad, "Indicación", "Justificación", null,
                pacienteSolicitud, doctor, tipo, false, null, false, false, "v1", "medico");
    }

    private Cita nuevaCita(String estado, Paciente pacienteCita) {
        return new Cita(null, null, null, estado, pacienteCita, doctor);
    }

    /**
     * Doble de {@link CitaService} que registra la confirmación de la cita.
     */
    private static final class CitaServiceEspia implements CitaService {

        private int llamadas;
        private Long ultimoCitaId;
        private LocalDate ultimaFecha;
        private LocalTime ultimaHora;
        private Usuario ultimoUsuario;

        @Override
        public Cita crear(Cita cita) {
            return cita;
        }

        @Override
        public Optional<Cita> obtenerPorId(Long id) {
            return Optional.empty();
        }

        @Override
        public List<Cita> listar() {
            return List.of();
        }

        @Override
        public List<Cita> listarPorPaciente(Long pacienteId) {
            return List.of();
        }

        @Override
        public Cita asignarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario) {
            llamadas++;
            ultimoCitaId = citaId;
            ultimaFecha = fecha;
            ultimaHora = hora;
            ultimoUsuario = usuario;
            return new Cita(citaId, fecha, hora, "CONFIRMADA", null, null);
        }

        @Override
        public Cita reprogramarCita(Long citaId, LocalDate fecha, LocalTime hora, Usuario usuario) {
            return null;
        }

        @Override
        public Cita cancelarCita(Long citaId, Usuario usuario) {
            return null;
        }

        @Override
        public Cita confirmarCita(Long citaId, Usuario usuario) {
            return null;
        }

        @Override
        public Cita solicitarCambioCita(Long citaId, LocalDate fecha, LocalTime hora, String motivo,
                                        Usuario usuario) {
            return null;
        }

        @Override
        public Cita aceptarCambioCita(Long citaId, Usuario usuario) {
            return null;
        }

        @Override
        public Cita rechazarCambioCita(Long citaId, Usuario usuario) {
            return null;
        }
    }
}
