package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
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
import es.sescam.servidor.service.CitaServiceImpl;
import es.sescam.servidor.service.ListaEsperaService;
import es.sescam.servidor.service.ListaEsperaServiceImpl;

/**
 * Prueba de aceptación del CU-15 con repositorios reales en memoria, el servicio
 * de citas real y la auditoría stub.
 */
class ListaEsperaAceptacionTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private ListaEsperaRepositoryMemoria listaEsperaRepository;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private CitaRepositoryMemoria citaRepository;
    private ParametrosMaestrosRepositoryMemoria parametrosRepository;
    private AuditoriaStub auditoria;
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

        paciente = new Paciente(1L, "Ana", "Lopez", "123", null, "600", "a@b", "dir", "HC1");
        doctor = new Doctor(2L, "Marta", "Ruiz", "789", "C1", "Radio", "700", "m@b");
        tipoPrueba = new TipoPrueba(10L, "Radiografía", null, "Sala", 15, null, false, false,
                null, Prioridad.ORDINARIA, false);
        solicitud = solicitudRepository.save(new SolicitudPrueba(null, Instant.now(),
                Prioridad.ORDINARIA, "Indicación", "Justificación", EstadoSolicitud.PENDIENTE,
                paciente, doctor, tipoPrueba, false, null, false, false, "v1", "medico"));
        cita = citaRepository.save(new Cita(null, null, null, "PENDIENTE", paciente, doctor));
        parametrosRepository.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(9, 0), LocalTime.of(12, 0), 30, true));

        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        servicio = new ListaEsperaServiceImpl(listaEsperaRepository, solicitudRepository,
                citaRepository, new CitaServiceImpl(citaRepository, auditoria),
                parametrosRepository, auditoria);
    }

    @Test
    void flujoCompletoAnadirListarBuscarHuecoYAsignar() {
        ListaEspera entrada = servicio.agregar(administrativo, solicitud.getId(), cita.getId(),
                Prioridad.URGENTE);
        assertEquals(EstadoListaEspera.EN_ESPERA, entrada.getEstado());

        List<ListaEspera> pendientes = servicio.listarPendientes(administrativo, tipoPrueba.getId());
        assertEquals(1, pendientes.size());
        assertEquals(entrada.getId(), pendientes.get(0).getId());

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                servicio.buscarHueco(administrativo, doctor.getId(), LUNES));

        ListaEspera asignada = servicio.asignarSiguiente(administrativo, tipoPrueba.getId(),
                doctor.getId(), LUNES);

        assertEquals(EstadoListaEspera.ASIGNADA, asignada.getEstado());
        assertTrue(servicio.listarPendientes(administrativo, tipoPrueba.getId()).isEmpty());
        Cita confirmada = citaRepository.findById(cita.getId()).orElseThrow();
        assertEquals("CONFIRMADA", confirmada.getEstado());
        assertEquals(LUNES, confirmada.getFecha());
        assertEquals(LocalTime.of(9, 0), confirmada.getHora());

        List<String> eventos = auditoria.getEventos();
        assertTrue(eventos.stream().anyMatch(evento -> evento.contains("ALTA_LISTA_ESPERA")));
        assertTrue(eventos.stream().anyMatch(evento -> evento.contains("CONSULTA_HUECO")));
        assertTrue(eventos.stream().anyMatch(evento -> evento.contains("ASIGNACION")));
    }
}
