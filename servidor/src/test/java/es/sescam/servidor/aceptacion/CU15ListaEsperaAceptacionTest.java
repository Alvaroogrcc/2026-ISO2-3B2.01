package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.ListaEsperaService;
import es.sescam.servidor.service.ListaEsperaServiceImpl;

/**
 * Aceptación CU-15: listas de espera, prioridades y asignación de huecos.
 */
class CU15ListaEsperaAceptacionTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private ListaEsperaRepositoryMemoria listaEsperaRepository;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private CitaRepositoryMemoria citaRepository;
    private ParametrosMaestrosRepositoryMemoria parametrosRepository;
    private AuditoriaStub auditoria;
    private CitaServiceFalso citaService;
    private ListaEsperaService servicio;
    private Usuario administrativo;
    private Usuario medico;
    private Paciente paciente;
    private Doctor doctor;
    private TipoPrueba tipoPrueba;
    private SolicitudPrueba solicitud;
    private Cita cita;

    @BeforeEach
    void setUp() {
        listaEsperaRepository = new ListaEsperaRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        citaRepository = new CitaRepositoryMemoria();
        parametrosRepository = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        citaService = new CitaServiceFalso();

        paciente = SoporteAceptacion.paciente(1L, "00000001A");
        doctor = SoporteAceptacion.doctor(2L, "00000002B");
        tipoPrueba = new TipoPrueba(10L, "Radiografía de tórax", null, "Sala RX-1", 30, null,
                false, false, null, Prioridad.ORDINARIA, true);
        solicitud = guardarSolicitud(Prioridad.ORDINARIA, tipoPrueba);
        cita = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true));

        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
        servicio = new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                citaRepository, citaService, parametrosRepository, auditoria);
    }

    @Test
    @DisplayName("TC-CU-15-01 - Alta en lista con prioridad urgente")
    void altaListaUrgente() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);

        assertEquals(EstadoListaEspera.EN_ESPERA, entrada.getEstado());
        assertEquals(Prioridad.URGENTE, entrada.getPrioridad());
        assertEquals(cita.getId(), entrada.getCitaId());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("ALTA_LISTA_ESPERA")));
    }

    @Test
    @DisplayName("TC-CU-15-02 - Prioridad nula usa la de la solicitud")
    void prioridadNulaUsaLaSolicitud() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                null);

        assertEquals(Prioridad.ORDINARIA, entrada.getPrioridad());
    }

    @Test
    @DisplayName("TC-CU-15-03 - Prioridad indeterminada rechazada")
    void prioridadIndeterminada() {
        SolicitudPrueba sinPrioridad = guardarSolicitud(null, tipoPrueba);
        Cita citaNueva = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.agregar(administrativo,
                sinPrioridad.getId(), citaNueva.getId(), null));
    }

    @Test
    @DisplayName("TC-CU-15-04 - El listado se ordena por prioridad clínica")
    void listadoOrdenadoPorPrioridad() {
        SolicitudPrueba segunda = guardarSolicitud(Prioridad.ORDINARIA, tipoPrueba);
        Cita segundaCita = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));
        servicio.agregar(administrativo, solicitud.getId(), cita.getId(), Prioridad.ORDINARIA);
        servicio.agregar(administrativo, segunda.getId(), segundaCita.getId(), Prioridad.URGENTE);

        List<ListaEspera> pendientes = servicio.listarPendientes(administrativo, tipoPrueba.getId());

        assertEquals(2, pendientes.size());
        assertEquals(Prioridad.URGENTE, pendientes.get(0).getPrioridad());
    }

    @Test
    @DisplayName("TC-CU-15-05 - El listado filtra por tipo de prueba")
    void listadoFiltraPorTipo() {
        TipoPrueba otroTipo = new TipoPrueba(11L, "Resonancia", null, "Sala RM", 30, null,
                false, false, null, Prioridad.ORDINARIA, true);
        SolicitudPrueba otraSolicitud = guardarSolicitud(Prioridad.ORDINARIA, otroTipo);
        Cita otraCita = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));
        servicio.agregar(administrativo, solicitud.getId(), cita.getId(), Prioridad.ORDINARIA);
        servicio.agregar(administrativo, otraSolicitud.getId(), otraCita.getId(), Prioridad.ORDINARIA);

        assertEquals(1, servicio.listarPendientes(administrativo, tipoPrueba.getId()).size());
        assertEquals(2, servicio.listarPendientes(administrativo, null).size());
    }

    @Test
    @DisplayName("TC-CU-15-06 - Reordenación de prioridad")
    void reordenarPrioridad() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);

        ListaEspera reordenada = servicio.reordenar(administrativo, entrada.getId(),
                Prioridad.PREFERENTE);

        assertEquals(Prioridad.PREFERENTE, reordenada.getPrioridad());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("REORDENACION")));
    }

    @Test
    @DisplayName("TC-CU-15-07 - Reordenar con identificador nulo")
    void reordenarIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, null, Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-08 - Reordenar con prioridad nula")
    void reordenarPrioridadNula() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), null));
    }

    @Test
    @DisplayName("TC-CU-15-09 - Reordenar una entrada inexistente")
    void reordenarInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reordenar(administrativo, 999L, Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-10 - No se reordena una entrada retirada")
    void reordenarRetirada() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);
        servicio.retirar(administrativo, entrada.getId());

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), Prioridad.PREFERENTE));
    }

    @Test
    @DisplayName("TC-CU-15-11 - Retirar una entrada y auditarla")
    void retirarEntrada() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);

        servicio.retirar(administrativo, entrada.getId());

        assertTrue(servicio.listarPendientes(administrativo, tipoPrueba.getId()).isEmpty());
        assertEquals(EstadoListaEspera.RETIRADA, entrada.getEstado());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("RETIRADA")));
    }

    @Test
    @DisplayName("TC-CU-15-12 - Retirar con identificador nulo")
    void retirarIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.retirar(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-15-13 - No se retira dos veces la misma entrada")
    void retirarDosVeces() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);
        servicio.retirar(administrativo, entrada.getId());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.retirar(administrativo, entrada.getId()));
    }

    @Test
    @DisplayName("TC-CU-15-14 - Retirar una entrada inexistente")
    void retirarInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.retirar(administrativo, 999L));
    }

    @Test
    @DisplayName("TC-CU-15-15 - El primer hueco libre de la agenda")
    void primerHuecoLibre() {
        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("CONSULTA_HUECO")));
    }

    @Test
    @DisplayName("TC-CU-15-16 - Una cita no cancelada ocupa el hueco")
    void citaNoCanceladaOcupa() {
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctor));

        assertEquals(Optional.of(LocalTime.of(9, 30)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-17 - Una cita cancelada no ocupa el hueco")
    void citaCanceladaNoOcupa() {
        citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0), "CANCELADA", paciente, doctor));

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-18 - Un día sin horario no tiene huecos")
    void diaSinHorario() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.buscarHueco(administrativo, doctor.getId(), LUNES.plusDays(1)));
    }

    @Test
    @DisplayName("TC-CU-15-19 - Buscar hueco sin doctor")
    void huecoSinDoctor() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.buscarHueco(administrativo, null, LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-20 - Buscar hueco sin fecha")
    void huecoSinFecha() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.buscarHueco(administrativo, doctor.getId(), null));
    }

    @Test
    @DisplayName("TC-CU-15-21 - Asignar la siguiente entrada a un hueco")
    void asignarSiguiente() {
        servicio.agregar(administrativo, solicitud.getId(), cita.getId(), Prioridad.URGENTE);

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertEquals(1, citaService.llamadas);
        assertEquals(cita.getId(), citaService.ultimaCitaId);
        assertEquals(LUNES, citaService.ultimaFecha);
        assertEquals(LocalTime.of(9, 0), citaService.ultimaHora);
        assertTrue(servicio.listarPendientes(administrativo, tipoPrueba.getId()).isEmpty());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ASIGNACION")));
    }

    @Test
    @DisplayName("TC-CU-15-22 - Asignar sin tipo de prueba")
    void asignarSinTipo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                null, doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-23 - Asignar sin entradas en espera")
    void asignarSinEntradas() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.asignarSiguiente(administrativo,
                99L, doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-24 - Asignar sin hueco disponible")
    void asignarSinHueco() {
        servicio.agregar(administrativo, solicitud.getId(), cita.getId(), Prioridad.URGENTE);
        for (int mediaHora = 0; mediaHora < 6; mediaHora++) {
            citaRepository.save(new Cita(null, LUNES, LocalTime.of(9, 0).plusMinutes(30L * mediaHora),
                    "CONFIRMADA", paciente, doctor));
        }

        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-25 - Alta con solicitud inexistente")
    void altaSolicitudInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, 999L, cita.getId(), Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-26 - Alta con cita inexistente")
    void altaCitaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), 999L, Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-27 - Alta con cita no pendiente")
    void altaCitaNoPendiente() {
        Cita confirmada = citaRepository.save(new Cita(null, null, null, "CONFIRMADA", paciente, doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), confirmada.getId(),
                        Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-28 - Alta con cita de otro paciente")
    void altaCitaOtroPaciente() {
        Paciente otroPaciente = SoporteAceptacion.paciente(2L, "00000009Z");
        Cita citaAjena = citaRepository.save(new Cita(null, null, null, "PENDIENTE", otroPaciente, doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), citaAjena.getId(),
                        Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-29 - No se admite un duplicado activo")
    void altaDuplicada() {
        servicio.agregar(administrativo, solicitud.getId(), cita.getId(), Prioridad.URGENTE);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                        Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-30 - Una entrada sin cita no se asigna")
    void asignarEntradaSinCita() {
        listaEsperaRepository.save(new ListaEspera(null, paciente, solicitud, tipoPrueba,
                Prioridad.URGENTE, Instant.now(), EstadoListaEspera.EN_ESPERA, null, null));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarSiguiente(administrativo,
                tipoPrueba.getId(), doctor.getId(), LUNES));
    }

    @Test
    @DisplayName("TC-CU-15-31 - El médico no añade entradas a la lista")
    void medicoNoAgrega() {
        assertThrows(AccesoDenegado.class, () -> servicio.agregar(medico, solicitud.getId(),
                cita.getId(), Prioridad.URGENTE));
    }

    @Test
    @DisplayName("TC-CU-15-32 - El médico no consulta huecos de agenda")
    void medicoNoConsultaHuecos() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.buscarHueco(medico, doctor.getId(), LUNES));
    }

    private SolicitudPrueba guardarSolicitud(Prioridad prioridad, TipoPrueba tipo) {
        return solicitudRepository.save(new SolicitudPrueba(null, Instant.now(), prioridad,
                "Indicación", "Justificación", EstadoSolicitud.PENDIENTE, paciente, doctor, tipo,
                false, null, false, false, "v1", "medico-demo"));
    }
}
