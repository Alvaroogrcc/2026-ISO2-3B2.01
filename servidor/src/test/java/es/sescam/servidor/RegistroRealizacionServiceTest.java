package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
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
import es.sescam.servidor.model.EstadoCita;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.IncidenciaRepository;
import es.sescam.servidor.repository.IncidenciaRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepository;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.RegistroRealizacionService;
import es.sescam.servidor.service.RegistroRealizacionServiceImpl;

/**
 * Pruebas de aceptación del CU-10 sobre el servicio del servidor.
 * <p>
 * Cubren la realización efectiva, la cita en estado {@code REALIZADA}, la
 * vinculación de incidencias a prueba y paciente, la fecha y hora registradas,
 * el control de acceso por rol, las validaciones y la auditoría (RNF-SEG-02).
 * </p>
 */
class RegistroRealizacionServiceTest {

    private CitaRepository citaRepository;
    private SolicitudPruebaRepository solicitudRepository;
    private RegistroRealizacionRepository registroRepository;
    private IncidenciaRepository incidenciaRepository;
    private AuditoriaStub auditoria;
    private RegistroRealizacionService servicio;
    private Paciente paciente;
    private Doctor doctor;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        citaRepository = new CitaRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        registroRepository = new RegistroRealizacionRepositoryMemoria();
        incidenciaRepository = new IncidenciaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new RegistroRealizacionServiceImpl(registroRepository, incidenciaRepository,
                citaRepository, solicitudRepository, auditoria);
        paciente = new Paciente(10L, "Paciente", "Demo", "00000001A",
                LocalDate.of(1980, 1, 15), "600000001", "paciente.demo@example.invalid",
                "Calle Ficticia, 1", "HC-DEMO-0001");
        doctor = new Doctor(20L, "Medico", "Demo", "12345678Z", "C1", "Radiología",
                "700000001", "medico.demo@example.invalid");
        medico = new Usuario("med-1", "med", "Medico demo", EnumSet.of(Rol.MEDICO));
    }

    @Test
    void registrarRealizacionCumpleLosCriteriosDelCasoDeUso() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "  Incidencia de demostración  ", "Segunda incidencia"));

        assertNotNull(guardado.getId());
        assertEquals(EstadoCita.REALIZADA.name(), guardado.getEstadoCita());
        assertNotNull(guardado.getFechaHoraRealizacion());
        assertEquals(paciente.getId(), guardado.getPacienteId());
        assertEquals(EstadoCita.REALIZADA.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertEquals(2, guardado.getIncidencias().size());
        assertEquals("Incidencia de demostración", guardado.getIncidencias().get(0).getDescripcion());
        assertEquals(cita.getId(), guardado.getIncidencias().get(0).getCitaId());
        assertEquals(solicitud.getId(), guardado.getIncidencias().get(0).getSolicitudId());
        assertEquals(paciente.getId(), guardado.getIncidencias().get(0).getPacienteId());
        assertEquals(guardado.getFechaHoraRealizacion(),
                guardado.getIncidencias().get(0).getFechaHora());
        assertEquals(2, incidenciaRepository.findBySolicitudId(solicitud.getId()).size());
        assertEquals(2, incidenciaRepository.findByPacienteId(paciente.getId()).size());
        assertEquals(1, registroRepository.findAll().size());
        assertAuditoriaCompleta(cita.getId(), solicitud.getId(), 2);
    }

    @Test
    void registrarSinIncidenciasEsValido() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico, datos(cita.getId(), solicitud.getId()));

        assertTrue(guardado.getIncidencias().isEmpty());
        assertEquals(EstadoCita.REALIZADA.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertEquals(4, auditoria.getEventos().size());
    }

    @Test
    void registrarSinRolMedicoDeniegaYNoModificaLaCita() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        Usuario administrativo = new Usuario("admin-1", "adm", "Admin",
                EnumSet.of(Rol.ADMINISTRATIVO));

        assertThrows(AccesoDenegado.class, () -> servicio.registrar(administrativo,
                datos(cita.getId(), solicitud.getId(), "Incidencia")));
        assertThrows(AccesoDenegado.class, () -> servicio.registrar(null,
                datos(cita.getId(), solicitud.getId(), "Incidencia")));

        assertEquals(EstadoCita.CONFIRMADA.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertTrue(registroRepository.findAll().isEmpty());
        assertTrue(incidenciaRepository.findAll().isEmpty());
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void registrarCitaNoConfirmadaSeRechaza() {
        Cita cita = guardarCita(EstadoCita.PENDIENTE.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "Incidencia")));

        assertEquals(EstadoCita.PENDIENTE.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertTrue(registroRepository.findAll().isEmpty());
        assertTrue(incidenciaRepository.findAll().isEmpty());
        assertEquals(2, auditoria.getEventos().size());
    }

    @Test
    void registrarSolicitudDeOtroPacienteSeRechaza() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        Paciente otro = new Paciente(11L, "Otro", "Paciente", "00000002B",
                LocalDate.of(1990, 2, 20), "600000002", "otro.demo@example.invalid",
                "Calle Ficticia, 2", "HC-DEMO-0002");
        SolicitudPrueba solicitudAjena = guardarSolicitud(otro);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico,
                datos(cita.getId(), solicitudAjena.getId(), "Incidencia")));

        assertEquals(EstadoCita.CONFIRMADA.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertTrue(registroRepository.findAll().isEmpty());
    }

    @Test
    void registrarIncidenciaSinDescripcionSeRechazaSinEscrituraParcial() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "Incidencia válida", "   ")));

        assertEquals(EstadoCita.CONFIRMADA.name(),
                citaRepository.findById(cita.getId()).orElseThrow().getEstado());
        assertTrue(incidenciaRepository.findAll().isEmpty());
        assertTrue(registroRepository.findAll().isEmpty());
    }

    @Test
    void validaDatosObligatoriosAntesDeAccederAClinica() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico, datos(null, 1L)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico, datos(1L, null)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorCita(medico, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarIncidenciasPorSolicitud(medico, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarIncidenciasPorPaciente(medico, null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void citaOSolicitudInexistentesLanzanEntidadNoEncontrada() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());

        assertThrows(EntidadNoEncontrada.class, () -> servicio.registrar(medico, datos(999L, 1L)));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.registrar(medico, datos(cita.getId(), 999L)));
    }

    @Test
    void consultasExigenRolMedicoYAuditanTodosLosAccesos() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA.name());
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        servicio.registrar(medico, datos(cita.getId(), solicitud.getId(), "Incidencia"));
        int eventosTrasRegistro = auditoria.getEventos().size();

        assertTrue(servicio.obtenerPorCita(medico, cita.getId()).isPresent());
        assertEquals(1, servicio.listarIncidenciasPorSolicitud(medico, solicitud.getId()).size());
        assertEquals(1, servicio.listarIncidenciasPorPaciente(medico, paciente.getId()).size());

        List<String> eventos = auditoria.getEventos();
        assertEquals(eventosTrasRegistro + 3, eventos.size());
        assertTrue(eventos.subList(eventosTrasRegistro, eventos.size()).stream()
                .allMatch(evento -> evento.endsWith("|LECTURA")));

        Usuario administrativo = new Usuario("admin-1", "adm", "Admin",
                EnumSet.of(Rol.ADMINISTRATIVO));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorCita(administrativo, cita.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarIncidenciasPorSolicitud(administrativo, solicitud.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarIncidenciasPorPaciente(administrativo, paciente.getId()));
        assertEquals(eventosTrasRegistro + 3, auditoria.getEventos().size());
    }

    private Cita guardarCita(String estado) {
        return citaRepository.save(new Cita(null, LocalDate.of(2026, 11, 30),
                LocalTime.of(10, 0), estado, paciente, doctor));
    }

    private SolicitudPrueba guardarSolicitud(Paciente pacienteSolicitud) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteSolicitud);
        solicitud.setDoctor(doctor);
        return solicitudRepository.save(solicitud);
    }

    private RegistroRealizacion datos(Long citaId, Long solicitudId, String... descripciones) {
        RegistroRealizacion datos = new RegistroRealizacion();
        datos.setCitaId(citaId);
        datos.setSolicitudId(solicitudId);
        for (String descripcion : descripciones) {
            Incidencia incidencia = new Incidencia();
            incidencia.setDescripcion(descripcion);
            datos.getIncidencias().add(incidencia);
        }
        return datos;
    }

    private void assertAuditoriaCompleta(Long citaId, Long solicitudId, int numeroIncidencias) {
        List<String> eventos = auditoria.getEventos();
        assertEquals(4 + numeroIncidencias, eventos.size());
        assertTrue(eventos.stream().allMatch(evento -> evento.startsWith("ACCESO|")
                && evento.contains("|med-1|")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|cita/" + citaId + "|LECTURA")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|solicitudPrueba/" + solicitudId + "|LECTURA")));
        assertTrue(eventos.stream().anyMatch(evento -> evento.contains("|incidencia/1|ALTA")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|cita/" + citaId + "|REALIZACION")));
        assertTrue(eventos.stream().anyMatch(
                evento -> evento.contains("|registroRealizacion/1|ALTA")));
    }
}
