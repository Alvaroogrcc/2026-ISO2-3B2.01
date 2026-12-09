package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EstadoIncidencia;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.EncuestaSatisfaccionRepositoryMemoria;
import es.sescam.servidor.repository.IncidenciaPacienteRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.IncidenciaEncuestaServiceImpl;

/**
 * Aceptación CU-04: incidencias y encuestas de satisfacción de los pacientes.
 */
class CU04IncidenciaEncuestaAceptacionTest {

    private IncidenciaPacienteRepositoryMemoria incidencias;
    private EncuestaSatisfaccionRepositoryMemoria encuestas;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private IncidenciaEncuestaServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Paciente paciente;
    private Usuario pacienteSesion;
    private Usuario administracion;

    @BeforeEach
    void setUp() {
        incidencias = new IncidenciaPacienteRepositoryMemoria();
        encuestas = new EncuestaSatisfaccionRepositoryMemoria();
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new IncidenciaEncuestaServiceImpl(incidencias, encuestas, pacientes, solicitudes,
                auditoria);

        paciente = pacientes.save(SoporteAceptacion.paciente(1L, "00000001A"));
        pacienteSesion = SoporteAceptacion.usuarioConDni("u-pac-1", "00000001A", Rol.PACIENTE);
        administracion = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    void elPacienteRegistraUnaIncidenciaYAdmisionLaGestiona() {
        IncidenciaPaciente guardada = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("  Trato recibido  ", "  La cita se retrasó  "));

        assertNotNull(guardada.getId());
        assertEquals(paciente.getId(), guardada.getPacienteId());
        assertEquals(EstadoIncidencia.ABIERTA, guardada.getEstado());
        assertEquals("Trato recibido", guardada.getCategoria());
        assertEquals("La cita se retrasó", guardada.getDescripcion());
        assertNotNull(guardada.getFechaRegistro());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ALTA")));

        assertEquals(guardada.getId(),
                servicio.obtenerIncidencia(pacienteSesion, guardada.getId()).getId());

        List<IncidenciaPaciente> listado = servicio.listarIncidencias(administracion);
        assertEquals(1, listado.size());

        IncidenciaPaciente resuelta = servicio.cambiarEstadoIncidencia(administracion,
                guardada.getId(), EstadoIncidencia.RESUELTA);
        assertEquals(EstadoIncidencia.RESUELTA, resuelta.getEstado());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("MODIFICACION")));
    }

    @Test
    void soloElPacienteRegistraYNoAccedeAIncidenciasAjenas() {
        IncidenciaPaciente ajena = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", "Descripción"));

        assertThrows(AccesoDenegado.class, () -> servicio.registrarIncidencia(administracion,
                nuevaIncidencia("Categoría", "Descripción")));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia(" ", "Descripción")));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", null)));

        Usuario otroPaciente = SoporteAceptacion.usuarioConDni("u-pac-2", "00000009Z", Rol.PACIENTE);
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerIncidencia(otroPaciente, ajena.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.listarIncidencias(pacienteSesion));
    }

    @Test
    void elPacienteValoraUnaPruebaRealizadaUnaSolaVez() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);

        EncuestaSatisfaccion guardada = servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 5, "  Muy buena atención  "));

        assertNotNull(guardada.getId());
        assertEquals(paciente.getId(), guardada.getPacienteId());
        assertEquals(5, guardada.getPuntuacion());
        assertEquals("Muy buena atención", guardada.getComentario());
        assertNotNull(guardada.getFechaRespuesta());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("encuestaSatisfaccion")));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 4, null)));
    }

    @Test
    void laEncuestaExigePruebaDelPacienteYaRealizadaYPuntuacionValida() {
        SolicitudPrueba pendiente = solicitudes.save(nuevaSolicitud(paciente,
                EstadoSolicitud.PENDIENTE));
        SolicitudPrueba realizada = solicitudRealizada(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(realizada.getId(), 0, null)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(realizada.getId(), 6, null)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(pendiente.getId(), 4, null)));
        assertThrows(AccesoDenegado.class, () -> servicio.responderEncuesta(administracion,
                nuevaEncuesta(realizada.getId(), 4, null)));

        assertEquals(0, encuestas.findAll().size());
    }

    private IncidenciaPaciente nuevaIncidencia(String categoria, String descripcion) {
        IncidenciaPaciente incidencia = new IncidenciaPaciente();
        incidencia.setCategoria(categoria);
        incidencia.setDescripcion(descripcion);
        return incidencia;
    }

    private EncuestaSatisfaccion nuevaEncuesta(Long solicitudId, int puntuacion, String comentario) {
        EncuestaSatisfaccion encuesta = new EncuestaSatisfaccion();
        encuesta.setSolicitudId(solicitudId);
        encuesta.setPuntuacion(puntuacion);
        encuesta.setComentario(comentario);
        return encuesta;
    }

    private SolicitudPrueba solicitudRealizada(Paciente pacienteSolicitud) {
        return solicitudes.save(nuevaSolicitud(pacienteSolicitud, EstadoSolicitud.REALIZADA));
    }

    private SolicitudPrueba nuevaSolicitud(Paciente pacienteSolicitud, EstadoSolicitud estado) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(pacienteSolicitud);
        solicitud.setDoctor(SoporteAceptacion.doctor(2L, "00000002B"));
        solicitud.setFechaSolicitud(Instant.now());
        solicitud.setEstado(estado);
        return solicitud;
    }
}
