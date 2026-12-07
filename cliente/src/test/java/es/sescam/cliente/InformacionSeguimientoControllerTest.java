package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.InformacionSeguimientoController;
import es.sescam.cliente.controller.InformacionSeguimientoControllerImpl;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.api.InformacionSeguimientoApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.InformacionSeguimientoView;

/**
 * Pruebas del controlador de presentación de información de seguimiento (CU-05).
 */
class InformacionSeguimientoControllerTest {

    private final Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);

    @Test
    void consultarMisSeguimientosDelegaYMuestraLaLista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(api, vista);

        controlador.consultarMisSeguimientos(paciente);

        assertSame(paciente, api.ultimoSolicitante);
        assertEquals(1, vista.ultimaLista.size());
        assertSame(api.seguimiento, vista.ultimaLista.get(0));
        assertEquals("Seguimientos consultados: 1", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void consultarRevisionesProgramadasDelegaYMuestraLaLista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(api, vista);

        controlador.consultarRevisionesProgramadas(paciente);

        assertSame(paciente, api.ultimoSolicitante);
        assertEquals(1, vista.ultimaLista.size());
        assertEquals("Revisiones programadas: 1", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void consultarDetalleDelegaYMuestraElSeguimiento() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(api, vista);

        controlador.consultarDetalle(paciente, 7L);

        assertEquals(7L, api.ultimoSeguimientoId);
        assertSame(api.seguimiento, vista.ultimoDetalle);
        assertEquals("Detalle del seguimiento consultado", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void consultarPorPacienteDelegaYMuestraLaLista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(api, vista);

        controlador.consultarPorPaciente(paciente, 101L);

        assertEquals(101L, api.ultimoPacienteId);
        assertEquals(1, vista.ultimaLista.size());
        assertEquals("Seguimientos del paciente consultados: 1", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void capturaLosErroresDeTodasLasOperaciones() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN",
                "No tiene permisos para consultar información de seguimiento", 403));
        VistaEspia vista = new VistaEspia();
        InformacionSeguimientoController controlador =
                new InformacionSeguimientoControllerImpl(api, vista);

        controlador.consultarMisSeguimientos(paciente);
        assertEquals("No tiene permisos para consultar información de seguimiento",
                vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);
        assertEquals(0, vista.ultimaLista.size());

        controlador.consultarRevisionesProgramadas(paciente);
        assertEquals("No tiene permisos para consultar información de seguimiento",
                vista.ultimoError);

        controlador.consultarDetalle(paciente, 1L);
        assertEquals("No tiene permisos para consultar información de seguimiento",
                vista.ultimoError);
        assertNull(vista.ultimoDetalle);

        controlador.consultarPorPaciente(paciente, 101L);
        assertEquals("No tiene permisos para consultar información de seguimiento",
                vista.ultimoError);
        assertEquals(0, vista.ultimaLista.size());
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        assertThrows(NullPointerException.class,
                () -> new InformacionSeguimientoControllerImpl(null, new VistaEspia()));
        assertThrows(NullPointerException.class,
                () -> new InformacionSeguimientoControllerImpl(new ApiEspia(), null));
    }

    /**
     * Doble de la API que registra las llamadas y permite inyectar un error.
     */
    private static final class ApiEspia implements InformacionSeguimientoApiClient {

        private final InformacionSeguimientoDTO seguimiento = new InformacionSeguimientoDTO();

        private Solicitante ultimoSolicitante;
        private Long ultimoSeguimientoId;
        private Long ultimoPacienteId;
        private ApiException error;

        private ApiEspia() {
            seguimiento.setSeguimientoId(1L);
            seguimiento.setTipoPruebaNombre("Radiografía de tórax");
            seguimiento.setFechaPrevista(LocalDate.of(2026, 12, 10));
        }

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public List<InformacionSeguimientoDTO> listarMisSeguimientos(Solicitante solicitante) {
            comprobarError();
            ultimoSolicitante = solicitante;
            return new ArrayList<>(List.of(seguimiento));
        }

        @Override
        public List<InformacionSeguimientoDTO> listarRevisionesProgramadas(
                Solicitante solicitante) {
            comprobarError();
            ultimoSolicitante = solicitante;
            return new ArrayList<>(List.of(seguimiento));
        }

        @Override
        public InformacionSeguimientoDTO obtenerDetalle(Solicitante solicitante,
                Long seguimientoId) {
            comprobarError();
            ultimoSolicitante = solicitante;
            ultimoSeguimientoId = seguimientoId;
            return seguimiento;
        }

        @Override
        public List<InformacionSeguimientoDTO> listarPorPaciente(Solicitante solicitante,
                Long pacienteId) {
            comprobarError();
            ultimoSolicitante = solicitante;
            ultimoPacienteId = pacienteId;
            return new ArrayList<>(List.of(seguimiento));
        }

        private void comprobarError() {
            if (error != null) {
                throw error;
            }
        }
    }

    /**
     * Doble de la vista que captura lo que el controlador le comunica.
     */
    private static final class VistaEspia implements InformacionSeguimientoView {

        private List<InformacionSeguimientoDTO> ultimaLista = new ArrayList<>();
        private InformacionSeguimientoDTO ultimoDetalle;
        private String ultimaConfirmacion;
        private String ultimoError;

        @Override
        public void mostrarInformacionSeguimientos(
                List<InformacionSeguimientoDTO> seguimientos) {
            ultimaLista = new ArrayList<>(seguimientos);
        }

        @Override
        public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
            ultimoDetalle = seguimiento;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            // No se usa en estas pruebas.
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            ultimaConfirmacion = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            ultimoError = mensaje;
        }
    }
}
