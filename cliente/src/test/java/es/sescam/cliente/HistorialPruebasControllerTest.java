package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.HistorialPruebasController;
import es.sescam.cliente.controller.HistorialPruebasControllerImpl;
import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.service.api.HistorialPruebasApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.HistorialPruebasView;

class HistorialPruebasControllerTest {

    private final Solicitante paciente =
            new Solicitante("12345678Z", RolSolicitante.PACIENTE);
    private final EntradaHistorialPruebaDTO entrada = new EntradaHistorialPruebaDTO();

    @Test
    void consultaElHistorialYLoMuestraEnLaVista() {
        VistaEspia vista = new VistaEspia();
        HistorialPruebasController controlador =
                new HistorialPruebasControllerImpl(new ApiEspia(false, false), vista);

        controlador.consultarMisPruebas(paciente);
        controlador.consultarDetalle(paciente, 1L);

        assertEquals(1, vista.historial.size());
        assertSame(entrada, vista.detalle);
        assertTrue(vista.mensajes.isEmpty());
    }

    @Test
    void muestraErrorSiLaApiFalla() {
        VistaEspia vista = new VistaEspia();
        HistorialPruebasController controlador =
                new HistorialPruebasControllerImpl(new ApiEspia(true, false), vista);

        controlador.consultarMisPruebas(paciente);
        controlador.consultarDetalle(paciente, 1L);

        assertEquals(2, vista.errores.size());
    }

    @Test
    void muestraErrorSiElDetalleEsNulo() {
        VistaEspia vista = new VistaEspia();
        HistorialPruebasController controlador =
                new HistorialPruebasControllerImpl(new ApiEspia(false, true), vista);

        controlador.consultarDetalle(paciente, 1L);

        assertEquals(1, vista.errores.size());
    }

    @Test
    void delegaLasOperacionesDePresentacion() {
        VistaEspia vista = new VistaEspia();
        HistorialPruebasController controlador =
                new HistorialPruebasControllerImpl(new ApiEspia(false, false), vista);

        controlador.mostrarHistorial(List.of(entrada));
        controlador.mostrarDetalle(entrada);
        controlador.mostrarMensaje("mensaje");
        controlador.mostrarConfirmacion("confirmacion");
        controlador.mostrarError("error");

        assertEquals(1, vista.historial.size());
        assertSame(entrada, vista.detalle);
        assertEquals("mensaje", vista.mensajes.get(0));
        assertEquals("confirmacion", vista.confirmaciones.get(0));
        assertEquals("error", vista.errores.get(0));
    }

    @Test
    void exigeApiYVistaNoNulas() {
        assertThrows(NullPointerException.class,
                () -> new HistorialPruebasControllerImpl(null, new VistaEspia()));
        assertThrows(NullPointerException.class,
                () -> new HistorialPruebasControllerImpl(new ApiEspia(false, false), null));
    }

    private final class ApiEspia implements HistorialPruebasApiClient {

        private final boolean fallar;
        private final boolean detalleNulo;

        private ApiEspia(boolean fallar, boolean detalleNulo) {
            this.fallar = fallar;
            this.detalleNulo = detalleNulo;
        }

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public List<EntradaHistorialPruebaDTO> listarMisPruebas(Solicitante solicitante) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return List.of(entrada);
        }

        @Override
        public EntradaHistorialPruebaDTO obtenerDetalle(Solicitante solicitante, Long solicitudId) {
            if (fallar) {
                throw new ApiException(new ApiError("NOT_FOUND", "No existe", 404));
            }
            return detalleNulo ? null : entrada;
        }
    }

    private static final class VistaEspia implements HistorialPruebasView {

        private List<EntradaHistorialPruebaDTO> historial = new ArrayList<>();
        private EntradaHistorialPruebaDTO detalle;
        private final List<String> mensajes = new ArrayList<>();
        private final List<String> confirmaciones = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();

        @Override
        public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
            this.historial = new ArrayList<>(historial);
        }

        @Override
        public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
            this.detalle = entrada;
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
