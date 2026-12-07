package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.EstadisticaGlobalController;
import es.sescam.cliente.controller.EstadisticaGlobalControllerImpl;
import es.sescam.cliente.model.EstadisticasGlobalesDTO;
import es.sescam.cliente.model.RolEstadistica;
import es.sescam.cliente.service.api.EstadisticaGlobalApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.EstadisticaGlobalView;

class EstadisticaGlobalControllerTest {

    private final Solicitante administrador =
            new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR);
    private final EstadisticasGlobalesDTO estadisticas = new EstadisticasGlobalesDTO();
    private final LocalDate desde = LocalDate.of(2026, 11, 1);
    private final LocalDate hasta = LocalDate.of(2026, 11, 30);

    @Test
    void consultaYExporta() {
        VistaEspia vista = new VistaEspia();
        EstadisticaGlobalController controlador =
                new EstadisticaGlobalControllerImpl(new ApiEspia(false), vista);

        controlador.consultarEstadisticas(administrador, desde, hasta, "CITAS",
                RolEstadistica.MEDICO, 2L);
        controlador.exportar(administrador, estadisticas);

        assertSame(estadisticas, vista.ultimasEstadisticas);
        assertEquals("csv", vista.csv);
        assertEquals(1, vista.confirmaciones.size());
    }

    @Test
    void muestraErroresDeLaApi() {
        VistaEspia vista = new VistaEspia();
        EstadisticaGlobalController controlador =
                new EstadisticaGlobalControllerImpl(new ApiEspia(true), vista);

        controlador.consultarEstadisticas(administrador, desde, hasta, null, null, null);
        controlador.exportar(administrador, estadisticas);

        assertEquals(2, vista.errores.size());
    }

    @Test
    void delegaLasOperacionesDePresentacion() {
        VistaEspia vista = new VistaEspia();
        EstadisticaGlobalController controlador =
                new EstadisticaGlobalControllerImpl(new ApiEspia(false), vista);

        controlador.mostrarEstadisticas(estadisticas);
        controlador.mostrarCsv("csv");
        controlador.mostrarMensaje("mensaje");
        controlador.mostrarConfirmacion("confirmacion");
        controlador.mostrarError("error");

        assertSame(estadisticas, vista.ultimasEstadisticas);
        assertEquals("csv", vista.csv);
        assertEquals("mensaje", vista.mensajes.get(0));
        assertEquals("confirmacion", vista.confirmaciones.get(0));
        assertEquals("error", vista.errores.get(0));
    }

    @Test
    void exigeApiYVistaNoNulas() {
        assertThrows(NullPointerException.class,
                () -> new EstadisticaGlobalControllerImpl(null, new VistaEspia()));
        assertThrows(NullPointerException.class,
                () -> new EstadisticaGlobalControllerImpl(new ApiEspia(false), null));
    }

    private final class ApiEspia implements EstadisticaGlobalApiClient {

        private final boolean fallar;

        private ApiEspia(boolean fallar) {
            this.fallar = fallar;
        }

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public EstadisticasGlobalesDTO obtenerEstadisticas(Solicitante solicitante,
                                                           LocalDate desde, LocalDate hasta,
                                                           String modulo, RolEstadistica rol,
                                                           Long tipoPruebaId) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return estadisticas;
        }

        @Override
        public String exportar(Solicitante solicitante, EstadisticasGlobalesDTO estadisticas) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return "csv";
        }
    }

    private static final class VistaEspia implements EstadisticaGlobalView {

        private EstadisticasGlobalesDTO ultimasEstadisticas;
        private String csv;
        private final List<String> mensajes = new ArrayList<>();
        private final List<String> confirmaciones = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();

        @Override
        public void mostrarEstadisticas(EstadisticasGlobalesDTO estadisticas) {
            ultimasEstadisticas = estadisticas;
        }

        @Override
        public void mostrarCsv(String csv) {
            this.csv = csv;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            mensajes.add(mensaje);
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            confirmaciones.add(mensaje);
        }

        @Override
        public void mostrarError(String mensaje) {
            errores.add(mensaje);
        }
    }
}
