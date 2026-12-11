package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.IncidenciaRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.RegistroRealizacionServiceImpl;

/**
 * Aceptación CU-10: registro de la realización efectiva de una prueba.
 */
class CU10RegistroRealizacionAceptacionTest {

    private CitaRepositoryMemoria citas;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private RegistroRealizacionRepositoryMemoria registros;
    private IncidenciaRepositoryMemoria incidencias;
    private AuditoriaStub auditoria;
    private RegistroRealizacionServiceImpl servicio;
    private Paciente paciente;
    private Doctor doctor;
    private Usuario medico;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        citas = new CitaRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        registros = new RegistroRealizacionRepositoryMemoria();
        incidencias = new IncidenciaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new RegistroRealizacionServiceImpl(registros, incidencias, citas, solicitudes,
                auditoria);
        paciente = SoporteAceptacion.paciente(10L, "00000001A");
        doctor = SoporteAceptacion.doctor(20L, "12345678Z");
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-10-01 - Registrar la realización actualiza la cita y vincula incidencias")
    void registrarRealizacion() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "Incidencia de demostración"));

        assertNotNull(guardado.getId());
        assertEquals(EstadoCita.REALIZADA.name(), guardado.getEstadoCita());
        assertEquals(paciente.getId(), guardado.getPacienteId());
        assertEquals(EstadoCita.REALIZADA.name(),
                citas.findById(cita.getId()).orElseThrow().getEstado());
        assertEquals(1, guardado.getIncidencias().size());
        assertEquals(1, incidencias.findBySolicitudId(solicitud.getId()).size());
        assertEquals(1, registros.findAll().size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|REALIZACION")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ALTA")));
    }

    @Test
    @DisplayName("TC-CU-10-02 - Registrar sin incidencias es válido")
    void registrarSinIncidencias() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId()));

        assertNotNull(guardado.getId());
        assertTrue(guardado.getIncidencias().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-10-03 - El administrativo no registra realizaciones")
    void administrativoNoRegistra() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(AccesoDenegado.class, () -> servicio.registrar(administrativo,
                datos(cita.getId(), solicitud.getId(), "Incidencia")));
        assertTrue(registros.findAll().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-10-04 - Un usuario nulo no registra realizaciones")
    void usuarioNuloNoRegistra() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(AccesoDenegado.class, () -> servicio.registrar(null,
                datos(cita.getId(), solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-05 - Datos de realización nulos")
    void realizacionNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico, null));
    }

    @Test
    @DisplayName("TC-CU-10-06 - Identificador de cita nulo")
    void citaIdNulo() {
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.registrar(medico, datos(null, solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-07 - Identificador de solicitud nulo")
    void solicitudIdNulo() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.registrar(medico, datos(cita.getId(), null)));
    }

    @Test
    @DisplayName("TC-CU-10-08 - Cita inexistente")
    void citaInexistente() {
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.registrar(medico, datos(999L, solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-09 - Solicitud inexistente")
    void solicitudInexistente() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.registrar(medico, datos(cita.getId(), 999L)));
    }

    @Test
    @DisplayName("TC-CU-10-10 - Una cita pendiente no se registra")
    void citaPendienteNoSeRegistra() {
        Cita pendiente = guardarCita(EstadoCita.PENDIENTE, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.registrar(medico, datos(pendiente.getId(), solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-11 - Una cita cancelada no se registra")
    void citaCanceladaNoSeRegistra() {
        Cita cancelada = guardarCita(EstadoCita.CANCELADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.registrar(medico, datos(cancelada.getId(), solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-12 - La solicitud debe corresponder al paciente de la cita")
    void solicitudDeOtroPaciente() {
        Paciente otro = SoporteAceptacion.paciente(11L, "00000009Z");
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, otro);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.registrar(medico, datos(cita.getId(), solicitud.getId())));
    }

    @Test
    @DisplayName("TC-CU-10-13 - Incidencia con descripción en blanco")
    void incidenciaBlanca() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "   ")));
    }

    @Test
    @DisplayName("TC-CU-10-14 - La descripción de la incidencia se normaliza")
    void incidenciaNormalizada() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "  Incidencia  "));

        assertEquals("Incidencia", guardado.getIncidencias().get(0).getDescripcion());
    }

    @Test
    @DisplayName("TC-CU-10-15 - Consultar el registro de una cita realizada")
    void obtenerPorCita() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId()));

        RegistroRealizacion encontrado = servicio.obtenerPorCita(medico, cita.getId())
                .orElseThrow();

        assertEquals(guardado.getId(), encontrado.getId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-10-16 - Una cita no registrada devuelve vacío")
    void obtenerPorCitaSinRegistro() {
        assertTrue(servicio.obtenerPorCita(medico, 999L).isEmpty());
    }

    @Test
    @DisplayName("TC-CU-10-17 - Identificador de cita nulo en la consulta")
    void obtenerPorCitaIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorCita(medico, null));
    }

    @Test
    @DisplayName("TC-CU-10-18 - Listar incidencias de una solicitud")
    void listarIncidenciasPorSolicitud() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        servicio.registrar(medico, datos(cita.getId(), solicitud.getId(), "Incidencia"));

        assertEquals(1,
                servicio.listarIncidenciasPorSolicitud(medico, solicitud.getId()).size());
    }

    @Test
    @DisplayName("TC-CU-10-19 - Listar incidencias de un paciente")
    void listarIncidenciasPorPaciente() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA, paciente);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        servicio.registrar(medico, datos(cita.getId(), solicitud.getId(), "Incidencia"));

        assertEquals(1,
                servicio.listarIncidenciasPorPaciente(medico, paciente.getId()).size());
    }

    @Test
    @DisplayName("TC-CU-10-20 - Identificador nulo al listar incidencias")
    void listarIncidenciasIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarIncidenciasPorSolicitud(medico, null));
    }

    @Test
    @DisplayName("TC-CU-10-21 - El administrativo no consulta incidencias")
    void administrativoNoConsultaIncidencias() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarIncidenciasPorSolicitud(administrativo, 1L));
    }

    private Cita guardarCita(EstadoCita estado, Paciente pacienteCita) {
        return citas.save(new Cita(null, LocalDate.of(2026, 11, 30), LocalTime.of(10, 0),
                estado.name(), pacienteCita, doctor));
    }

    private SolicitudPrueba guardarSolicitud(Paciente pacienteSolicitud) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteSolicitud);
        solicitud.setDoctor(doctor);
        return solicitudes.save(solicitud);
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
}
