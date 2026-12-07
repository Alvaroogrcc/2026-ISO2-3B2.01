package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.RegistroRealizacionController;
import es.sescam.cliente.controller.RegistroRealizacionControllerImpl;
import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;
import es.sescam.cliente.service.api.RegistroRealizacionApiClient;
import es.sescam.cliente.soporte.RegistroRealizacionApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.RegistroRealizacionView;

/**
 * Pruebas del CU-10 en la capa cliente, usando dobles de la API y de la vista.
 */
class RegistroRealizacionClienteTest {

    private final Solicitante medico = new Solicitante("12345678B", RolSolicitante.DOCTOR);
    private final Solicitante administrativo =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void registrarPideAlApiYMuestraRegistroYConfirmacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        RegistroRealizacionController controller =
                new RegistroRealizacionControllerImpl(api, vista);
        RegistroRealizacionDTO datos = datos(1L, 2L, "Incidencia");

        controller.registrar(medico, datos);

        assertSame(datos, api.ultimaRealizacion);
        assertSame(api.ultimoRegistro, vista.ultimoRegistro);
        assertEquals("Realización registrada", vista.ultimoMensaje);
    }

    @Test
    void consultasDeleganEnElApiYMuestranLosResultados() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        RegistroRealizacionController controller =
                new RegistroRealizacionControllerImpl(api, vista);

        controller.consultarPorCita(medico, 5L);
        controller.consultarIncidenciasPorSolicitud(medico, 6L);
        controller.consultarIncidenciasPorPaciente(medico, 7L);

        assertEquals(5L, api.ultimoCitaId);
        assertEquals(6L, api.ultimoSolicitudId);
        assertEquals(7L, api.ultimoPacienteId);
        assertSame(api.ultimoRegistro, vista.ultimoRegistro);
        assertSame(api.ultimasIncidencias, vista.ultimasIncidencias);
        assertNull(vista.ultimoMensaje);
    }

    @Test
    void errorDelApiSeMuestraComoMensajeSinMostrarRegistro() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiError("FORBIDDEN", "Solo los médicos pueden registrar la realización", 403);
        VistaEspia vista = new VistaEspia();
        RegistroRealizacionController controller =
                new RegistroRealizacionControllerImpl(api, vista);

        controller.registrar(administrativo, datos(1L, 2L, "Incidencia"));

        assertEquals("Solo los médicos pueden registrar la realización", vista.ultimoMensaje);
        assertNull(vista.ultimoRegistro);
    }

    @Test
    void apiRestValidaIdentidadRolYDatos() {
        RegistroRealizacionApiClient api = new RegistroRealizacionApiClientDemo("http://localhost");

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.registrar(null, datos(1L, 2L, "Incidencia"))).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.registrar(administrativo, datos(1L, 2L, "Incidencia"))).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.registrar(medico, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.registrar(medico, datos(null, 2L, "Incidencia"))).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.registrar(medico, datos(1L, null, "Incidencia"))).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.registrar(medico, datos(1L, 2L, "   "))).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.obtenerPorCita(medico, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarIncidenciasPorSolicitud(medico, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarIncidenciasPorPaciente(medico, null)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.obtenerPorCita(administrativo, 1L)).getError().getStatus());
    }

    @Test
    void apiRestDevuelveDatosDeDemostracionParaElMedico() {
        RegistroRealizacionApiClient api = new RegistroRealizacionApiClientDemo("http://localhost");

        RegistroRealizacionDTO guardado = api.registrar(medico, datos(1L, 2L, "  Incidencia  "));

        assertEquals("REALIZADA", guardado.getEstadoCita());
        assertNotNull(guardado.getFechaHoraRealizacion());
        assertEquals(1, guardado.getIncidencias().size());
        assertEquals("Incidencia", guardado.getIncidencias().get(0).getDescripcion());
        assertEquals(2L, guardado.getIncidencias().get(0).getSolicitudId());
        assertEquals("http://localhost", api.getBaseUrl());
        assertTrue(api.obtenerPorCita(medico, 1L).getIncidencias().size() > 0);
        assertTrue(api.listarIncidenciasPorSolicitud(medico, 2L).size() > 0);
        assertTrue(api.listarIncidenciasPorPaciente(medico, 3L).size() > 0);
    }

    private RegistroRealizacionDTO datos(Long citaId, Long solicitudId, String... descripciones) {
        RegistroRealizacionDTO datos = new RegistroRealizacionDTO();
        datos.setCitaId(citaId);
        datos.setSolicitudId(solicitudId);
        for (String descripcion : descripciones) {
            IncidenciaDTO incidencia = new IncidenciaDTO();
            incidencia.setDescripcion(descripcion);
            datos.getIncidencias().add(incidencia);
        }
        return datos;
    }

    static class ApiEspia implements RegistroRealizacionApiClient {

        ApiError error;
        RegistroRealizacionDTO ultimaRealizacion;
        RegistroRealizacionDTO ultimoRegistro;
        List<IncidenciaDTO> ultimasIncidencias;
        Long ultimoCitaId;
        Long ultimoSolicitudId;
        Long ultimoPacienteId;

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public RegistroRealizacionDTO registrar(Solicitante solicitante,
                                                RegistroRealizacionDTO realizacion) {
            comprobar();
            ultimaRealizacion = realizacion;
            ultimoRegistro = new RegistroRealizacionDTO(1L, realizacion.getCitaId(),
                    realizacion.getSolicitudId(), null, "REALIZADA", null, List.of());
            return ultimoRegistro;
        }

        @Override
        public RegistroRealizacionDTO obtenerPorCita(Solicitante solicitante, Long citaId) {
            comprobar();
            ultimoCitaId = citaId;
            ultimoRegistro = new RegistroRealizacionDTO(1L, citaId, null, null,
                    "REALIZADA", null, List.of());
            return ultimoRegistro;
        }

        @Override
        public List<IncidenciaDTO> listarIncidenciasPorSolicitud(Solicitante solicitante,
                                                                 Long solicitudId) {
            comprobar();
            ultimoSolicitudId = solicitudId;
            ultimasIncidencias = new ArrayList<>();
            return ultimasIncidencias;
        }

        @Override
        public List<IncidenciaDTO> listarIncidenciasPorPaciente(Solicitante solicitante,
                                                                Long pacienteId) {
            comprobar();
            ultimoPacienteId = pacienteId;
            ultimasIncidencias = new ArrayList<>();
            return ultimasIncidencias;
        }

        private void comprobar() {
            if (error != null) {
                throw new ApiException(error);
            }
        }
    }

    static class VistaEspia implements RegistroRealizacionView {

        RegistroRealizacionDTO ultimoRegistro;
        List<IncidenciaDTO> ultimasIncidencias;
        String ultimoMensaje;

        @Override
        public void mostrarRegistro(RegistroRealizacionDTO registro) {
            ultimoRegistro = registro;
        }

        @Override
        public void mostrarIncidencias(List<IncidenciaDTO> incidencias) {
            ultimasIncidencias = incidencias;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            ultimoMensaje = mensaje;
        }
    }
}
