package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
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
    private RegistroRealizacionServiceImpl servicio;
    private Paciente paciente;
    private Doctor doctor;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        citas = new CitaRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        registros = new RegistroRealizacionRepositoryMemoria();
        incidencias = new IncidenciaRepositoryMemoria();
        servicio = new RegistroRealizacionServiceImpl(registros, incidencias, citas, solicitudes,
                new AuditoriaStub());
        paciente = SoporteAceptacion.paciente(10L, "00000001A");
        doctor = SoporteAceptacion.doctor(20L, "12345678Z");
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
    }

    @Test
    void registrarRealizacionActualizaCitaYVinculaIncidencias() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);

        RegistroRealizacion guardado = servicio.registrar(medico,
                datos(cita.getId(), solicitud.getId(), "Incidencia de demostracion"));

        assertNotNull(guardado.getId());
        assertEquals(EstadoCita.REALIZADA.name(), guardado.getEstadoCita());
        assertEquals(paciente.getId(), guardado.getPacienteId());
        assertEquals(EstadoCita.REALIZADA.name(), citas.findById(cita.getId()).orElseThrow().getEstado());
        assertEquals(1, guardado.getIncidencias().size());
        assertEquals(1, incidencias.findBySolicitudId(solicitud.getId()).size());
        assertEquals(1, registros.findAll().size());
    }

    @Test
    void soloElMedicoRegistraYLaCitaDebeEstarConfirmada() {
        Cita cita = guardarCita(EstadoCita.CONFIRMADA);
        SolicitudPrueba solicitud = guardarSolicitud(paciente);
        Usuario administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);

        assertThrows(AccesoDenegado.class, () -> servicio.registrar(administrativo,
                datos(cita.getId(), solicitud.getId(), "Incidencia")));

        Cita pendiente = guardarCita(EstadoCita.PENDIENTE);
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrar(medico,
                datos(pendiente.getId(), solicitud.getId(), "Incidencia")));
        assertTrue(registros.findAll().isEmpty());
    }

    private Cita guardarCita(EstadoCita estado) {
        return citas.save(new Cita(null, LocalDate.of(2026, 11, 30), LocalTime.of(10, 0),
                estado.name(), paciente, doctor));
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
