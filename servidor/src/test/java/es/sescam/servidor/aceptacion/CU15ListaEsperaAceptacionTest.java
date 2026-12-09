package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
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
        solicitud = solicitudRepository.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación", "Justificación", EstadoSolicitud.PENDIENTE,
                paciente, doctor, tipoPrueba, false, null, false, false, "v1", "medico-demo"));
        cita = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true));

        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        servicio = new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                citaRepository, citaService, parametrosRepository, auditoria);
    }

    @Test
    void anadeListaPorPrioridadBuscaHuecoYAsignaLaSiguiente() {
        ListaEspera urgente = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);
        assertEquals(EstadoListaEspera.EN_ESPERA, urgente.getEstado());

        List<ListaEspera> pendientes = servicio.listarPendientes(administrativo,
                tipoPrueba.getId());
        assertEquals(1, pendientes.size());
        assertEquals(urgente.getId(), pendientes.get(0).getId());

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertEquals(1, citaService.llamadas);
        assertEquals(cita.getId(), citaService.ultimaCitaId);
        assertEquals(LUNES, citaService.ultimaFecha);
        assertEquals(LocalTime.of(9, 0), citaService.ultimaHora);
        assertTrue(servicio.listarPendientes(administrativo, tipoPrueba.getId()).isEmpty());

        List<String> eventos = auditoria.getEventos();
        assertTrue(eventos.stream().anyMatch(e -> e.contains("ALTA_LISTA_ESPERA")));
        assertTrue(eventos.stream().anyMatch(e -> e.contains("CONSULTA_HUECO")));
        assertTrue(eventos.stream().anyMatch(e -> e.contains("ASIGNACION")));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidacionesDeLista() {
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.agregar(medico, solicitud.getId(), cita.getId(),
                        Prioridad.URGENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, null, cita.getId(), Prioridad.URGENTE));

        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                        Prioridad.URGENTE));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reordenar(administrativo, entrada.getId(), null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reordenar(administrativo, 999L, Prioridad.URGENTE));
        assertThrows(AccesoDenegado.class,
                () -> servicio.buscarHueco(medico, doctor.getId(), LUNES));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.buscarHueco(administrativo, null, LUNES));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.buscarHueco(administrativo, doctor.getId(), LUNES.plusDays(1)));

        servicio.retirar(administrativo, entrada.getId());
        assertTrue(servicio.listarPendientes(administrativo, tipoPrueba.getId()).isEmpty());
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.retirar(administrativo, entrada.getId()));
    }
}
