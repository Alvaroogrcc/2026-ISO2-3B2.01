package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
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
    private PacienteRepositoryMemoria pacientes;
    private IncidenciaEncuestaServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Paciente paciente;
    private Usuario pacienteSesion;
    private Usuario administracion;

    @BeforeEach
    void setUp() {
        incidencias = new IncidenciaPacienteRepositoryMemoria();
        encuestas = new EncuestaSatisfaccionRepositoryMemoria();
        pacientes = new PacienteRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new IncidenciaEncuestaServiceImpl(incidencias, encuestas, pacientes, solicitudes,
                auditoria);

        paciente = pacientes.save(SoporteAceptacion.paciente(1L, "00000001A"));
        pacienteSesion = SoporteAceptacion.usuarioConDni("u-pac-1", "00000001A", Rol.PACIENTE);
        administracion = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-04-01 - El paciente registra una incidencia normalizada")
    void registraIncidenciaNormalizada() {
        IncidenciaPaciente guardada = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("  Trato recibido  ", "  La cita se retrasó  "));

        assertNotNull(guardada.getId());
        assertEquals(paciente.getId(), guardada.getPacienteId());
        assertEquals(EstadoIncidencia.ABIERTA, guardada.getEstado());
        assertEquals("Trato recibido", guardada.getCategoria());
        assertEquals("La cita se retrasó", guardada.getDescripcion());
        assertNotNull(guardada.getFechaRegistro());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ALTA")));
    }

    @Test
    @DisplayName("TC-CU-04-02 - El paciente consulta su incidencia")
    void consultaIncidenciaPropia() {
        IncidenciaPaciente guardada = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", "Descripción"));

        assertEquals(guardada.getId(),
                servicio.obtenerIncidencia(pacienteSesion, guardada.getId()).getId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-04-03 - La administración lista las incidencias")
    void administracionListaIncidencias() {
        servicio.registrarIncidencia(pacienteSesion, nuevaIncidencia("Uno", "Primera"));
        servicio.registrarIncidencia(pacienteSesion, nuevaIncidencia("Dos", "Segunda"));

        List<IncidenciaPaciente> listado = servicio.listarIncidencias(administracion);

        assertEquals(2, listado.size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("incidenciaPaciente|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-04-04 - La administración cambia el estado de la incidencia")
    void administracionCambiaEstado() {
        IncidenciaPaciente guardada = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", "Descripción"));

        IncidenciaPaciente resuelta = servicio.cambiarEstadoIncidencia(administracion,
                guardada.getId(), EstadoIncidencia.RESUELTA);

        assertEquals(EstadoIncidencia.RESUELTA, resuelta.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("MODIFICACION")));
    }

    @Test
    @DisplayName("TC-CU-04-05 - Solo el paciente registra incidencias")
    void soloPacienteRegistra() {
        assertThrows(AccesoDenegado.class, () -> servicio.registrarIncidencia(administracion,
                nuevaIncidencia("Categoría", "Descripción")));
    }

    @Test
    @DisplayName("TC-CU-04-06 - Categoría en blanco rechazada")
    void categoriaBlancaRechazada() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia(" ", "Descripción")));
    }

    @Test
    @DisplayName("TC-CU-04-07 - Descripción nula rechazada")
    void descripcionNulaRechazada() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", null)));
    }

    @Test
    @DisplayName("TC-CU-04-08 - No se registra una incidencia sobre una prueba ajena")
    void incidenciaSobrePruebaAjena() {
        Paciente otro = pacientes.save(SoporteAceptacion.paciente(2L, "00000009Z"));
        SolicitudPrueba ajena = solicitudes.save(nuevaSolicitud(otro, EstadoSolicitud.REALIZADA));
        IncidenciaPaciente incidencia = nuevaIncidencia("Categoría", "Descripción");
        incidencia.setSolicitudId(ajena.getId());

        assertThrows(AccesoDenegado.class,
                () -> servicio.registrarIncidencia(pacienteSesion, incidencia));
    }

    @Test
    @DisplayName("TC-CU-04-09 - No se registra una incidencia sobre una prueba inexistente")
    void incidenciaSobrePruebaInexistente() {
        IncidenciaPaciente incidencia = nuevaIncidencia("Categoría", "Descripción");
        incidencia.setSolicitudId(999L);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.registrarIncidencia(pacienteSesion, incidencia));
    }

    @Test
    @DisplayName("TC-CU-04-10 - Un paciente no consulta la incidencia de otro")
    void pacienteNoConsultaIncidenciaAjena() {
        IncidenciaPaciente ajena = servicio.registrarIncidencia(pacienteSesion,
                nuevaIncidencia("Categoría", "Descripción"));
        Paciente otro = pacientes.save(SoporteAceptacion.paciente(2L, "00000009Z"));
        Usuario otroPaciente = SoporteAceptacion.usuarioConDni("u-pac-2", otro.getDni(),
                Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerIncidencia(otroPaciente, ajena.getId()));
    }

    @Test
    @DisplayName("TC-CU-04-11 - Identificador de incidencia nulo")
    void incidenciaIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerIncidencia(pacienteSesion, null));
    }

    @Test
    @DisplayName("TC-CU-04-12 - Incidencia inexistente")
    void incidenciaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerIncidencia(pacienteSesion, 999L));
    }

    @Test
    @DisplayName("TC-CU-04-13 - El paciente no lista incidencias")
    void pacienteNoListaIncidencias() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarIncidencias(pacienteSesion));
    }

    @Test
    @DisplayName("TC-CU-04-14 - El paciente valora una prueba realizada")
    void respondeEncuestaValida() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);

        EncuestaSatisfaccion guardada = servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 5, "  Muy buena atención  "));

        assertNotNull(guardada.getId());
        assertEquals(paciente.getId(), guardada.getPacienteId());
        assertEquals(5, guardada.getPuntuacion());
        assertEquals("Muy buena atención", guardada.getComentario());
        assertNotNull(guardada.getFechaRespuesta());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("encuestaSatisfaccion")));
    }

    @Test
    @DisplayName("TC-CU-04-15 - Una prueba solo se valora una vez")
    void encuestaDuplicadaRechazada() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);
        servicio.responderEncuesta(pacienteSesion, nuevaEncuesta(solicitud.getId(), 5, null));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 4, null)));
        assertEquals(1, encuestas.findAll().size());
    }

    @Test
    @DisplayName("TC-CU-04-16 - Puntuación 0 rechazada")
    void puntuacionCeroRechazada() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 0, null)));
    }

    @Test
    @DisplayName("TC-CU-04-17 - Puntuación 6 rechazada")
    void puntuacionSeisRechazada() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(solicitud.getId(), 6, null)));
    }

    @Test
    @DisplayName("TC-CU-04-18 - No se valora una prueba no realizada")
    void pruebaPendienteNoSeValora() {
        SolicitudPrueba pendiente = solicitudes.save(nuevaSolicitud(paciente,
                EstadoSolicitud.PENDIENTE));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(pendiente.getId(), 4, null)));
    }

    @Test
    @DisplayName("TC-CU-04-19 - No se valora una prueba de otro paciente")
    void pruebaAjenaNoSeValora() {
        Paciente otro = pacientes.save(SoporteAceptacion.paciente(2L, "00000009Z"));
        SolicitudPrueba ajena = solicitudes.save(nuevaSolicitud(otro, EstadoSolicitud.REALIZADA));

        assertThrows(AccesoDenegado.class, () -> servicio.responderEncuesta(pacienteSesion,
                nuevaEncuesta(ajena.getId(), 4, null)));
    }

    @Test
    @DisplayName("TC-CU-04-20 - La administración no responde encuestas")
    void administracionNoRespondeEncuestas() {
        SolicitudPrueba solicitud = solicitudRealizada(paciente);

        assertThrows(AccesoDenegado.class, () -> servicio.responderEncuesta(administracion,
                nuevaEncuesta(solicitud.getId(), 4, null)));
        assertTrue(encuestas.findAll().isEmpty());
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
