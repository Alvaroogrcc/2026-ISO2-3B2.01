package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoReglaSeguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.ReglaSeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.SeguimientoService;
import es.sescam.servidor.service.SeguimientoServiceImpl;

/**
 * Pruebas de aceptación del CU-07 (programar pruebas de seguimiento).
 */
class SeguimientoServiceTest {

    private AuditoriaStub auditoria;
    private CitaRepositoryMemoria citaRepository;
    private ReglaSeguimientoRepositoryMemoria reglaRepository;
    private SeguimientoRepositoryMemoria seguimientoRepository;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private SeguimientoService service;

    private Usuario medico;
    private Usuario paciente;
    private Usuario administrativo;
    private SolicitudPrueba solicitud;

    @BeforeEach
    void setUp() {
        auditoria = new AuditoriaStub();
        citaRepository = new CitaRepositoryMemoria();
        reglaRepository = new ReglaSeguimientoRepositoryMemoria();
        seguimientoRepository = new SeguimientoRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        service = new SeguimientoServiceImpl(reglaRepository, seguimientoRepository,
                solicitudRepository, citaRepository, auditoria);

        medico = new Usuario("u-medico", "medico.demo", "Médico Demo", EnumSet.of(Rol.MEDICO));
        paciente = new Usuario("u-paciente", "paciente.demo", "Paciente Demo", EnumSet.of(Rol.PACIENTE));
        administrativo = new Usuario("u-admision", "admision.demo", "Admisión Demo",
                EnumSet.of(Rol.ADMINISTRATIVO));

        Paciente pacienteModelo = new Paciente(1L, "Paciente", "Anonimo Demo", "00000001A",
                LocalDate.of(1980, 1, 15), "600000001", "paciente.demo@example.invalid",
                "Calle Ficticia, 1", "HC-DEMO-0001");
        Doctor doctor = new Doctor(1L, "Medico", "Demo", "00000002B", "COL-DEMO-001",
                "Radiología", "600000002", "medico.demo@example.invalid");
        TipoPrueba tipo = new TipoPrueba(1L, "Radiografía de tórax", Modalidad.RX, "Sala RX-1",
                10, "Sin preparación", false, false, "Sin requisitos", Prioridad.ORDINARIA, true);

        solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteModelo);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud = solicitudRepository.save(solicitud);
    }

    @Test
    void programarGeneraReglaCitasYPacientePuedeConsultarlos() {
        LocalDate inicio = LocalDate.now().plusDays(7);

        ReglaSeguimiento regla = service.programar(medico, solicitud.getId(),
                Periodicidad.SEMANAL, 3, inicio);

        assertNotNull(regla.getId());
        assertEquals(EstadoReglaSeguimiento.ACTIVA, regla.getEstado());
        assertEquals(3, regla.getNumeroSeguimientos());
        assertEquals(3, citaRepository.findAll().size());
        assertEquals(3, seguimientoRepository.findAll().size());

        List<Seguimiento> visibles = service.listarPorPaciente(paciente, 1L);
        assertEquals(3, visibles.size());
        assertEquals(inicio, visibles.get(0).getFechaPrevista());
        assertEquals(inicio.plusDays(7), visibles.get(1).getFechaPrevista());
        assertEquals(inicio.plusDays(14), visibles.get(2).getFechaPrevista());
        for (Seguimiento seguimiento : visibles) {
            assertEquals(EstadoSeguimiento.PENDIENTE, seguimiento.getEstado());
            assertNotNull(seguimiento.getCitaId());
            assertEquals("PENDIENTE", citaRepository.findById(seguimiento.getCitaId())
                    .orElseThrow().getEstado());
        }

        assertEquals(1, service.listarReglasPorPaciente(paciente, 1L).size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("REGLA_SEGUIMIENTO")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("CITAS_SEGUIMIENTO_GENERADAS")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ACCESO|")
                && e.contains("SEGUIMIENTO") && e.contains("programar")));
    }

    @Test
    void cancelarLiberaCitaYPermiteReprogramar() {
        service.programar(medico, solicitud.getId(), Periodicidad.MENSUAL, 2,
                LocalDate.now().plusDays(10));
        List<Seguimiento> seguimientos = service.listarPorPaciente(paciente, 1L);

        Seguimiento cancelado = service.cancelar(medico, seguimientos.get(0).getId());
        assertEquals(EstadoSeguimiento.CANCELADO, cancelado.getEstado());
        assertEquals("CANCELADA", citaRepository.findById(cancelado.getCitaId())
                .orElseThrow().getEstado());

        LocalDate nuevaFecha = LocalDate.now().plusDays(90);
        Seguimiento reprogramado = service.reprogramar(administrativo,
                cancelado.getId(), nuevaFecha);
        assertEquals(nuevaFecha, reprogramado.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, reprogramado.getEstado());
        assertEquals(EstadoSeguimiento.PENDIENTE,
                service.listarPorPaciente(paciente, 1L).get(1).getEstado());
    }

    @Test
    void programarRechazaAccesoYParametrosInvalidos() {
        Usuario sinRol = new Usuario("u-sin-rol", "sin.rol", "Sin Rol", Collections.emptySet());

        assertThrows(AccesoDenegado.class, () -> service.programar(paciente,
                solicitud.getId(), Periodicidad.SEMANAL, 1, LocalDate.now()));
        assertThrows(AccesoDenegado.class, () -> service.listarPorPaciente(sinRol, 1L));
        assertThrows(ValidacionIncorrecta.class, () -> service.programar(medico,
                solicitud.getId(), Periodicidad.SEMANAL, 0, LocalDate.now()));
        assertThrows(ValidacionIncorrecta.class, () -> service.programar(medico,
                solicitud.getId(), null, 1, LocalDate.now()));
        assertTrue(citaRepository.findAll().isEmpty());
        assertTrue(seguimientoRepository.findAll().isEmpty());
    }

    @Test
    void reprogramarRechazaFechaNulaYSeguimientoInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> service.reprogramar(medico, 999L, LocalDate.now()));

        service.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1, LocalDate.now());
        Seguimiento seguimiento = service.listarPorPaciente(paciente, 1L).get(0);

        assertThrows(ValidacionIncorrecta.class,
                () -> service.reprogramar(medico, seguimiento.getId(), null));
    }
}
