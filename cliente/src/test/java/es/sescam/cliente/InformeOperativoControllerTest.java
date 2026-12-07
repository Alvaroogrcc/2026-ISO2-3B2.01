package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.InformeOperativoController;
import es.sescam.cliente.controller.InformeOperativoControllerImpl;
import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.service.api.InformeOperativoApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.InformeOperativoView;

class InformeOperativoControllerTest {

    private final Solicitante administrador =
            new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR);
    private final InformeOperativoDTO informe = new InformeOperativoDTO();
    private final LocalDate lunes = LocalDate.of(2026, 11, 30);

    @Test
    void generaLosInformesYExporta() {
        VistaEspia vista = new VistaEspia();
        InformeOperativoController controlador =
                new InformeOperativoControllerImpl(new ApiEspia(false), vista);

        controlador.generarOcupacion(administrador, lunes, lunes);
        controlador.generarTiemposEspera(administrador, lunes, lunes);
        controlador.generarCancelaciones(administrador, lunes, lunes);
        controlador.exportar(administrador, informe);

        assertEquals(3, vista.informes.size());
        assertSame(informe, vista.ultimoInforme);
        assertEquals(1, vista.confirmaciones.size());
        assertEquals("csv", vista.csv);
    }

    @Test
    void muestraErroresDeLaApi() {
        VistaEspia vista = new VistaEspia();
        InformeOperativoController controlador =
                new InformeOperativoControllerImpl(new ApiEspia(true), vista);

        controlador.generarOcupacion(administrador, lunes, lunes);
        controlador.generarTiemposEspera(administrador, lunes, lunes);
        controlador.generarCancelaciones(administrador, lunes, lunes);
        controlador.exportar(administrador, informe);

        assertEquals(4, vista.errores.size());
    }

    @Test
    void delegaLasOperacionesDePresentacion() {
        VistaEspia vista = new VistaEspia();
        InformeOperativoController controlador =
                new InformeOperativoControllerImpl(new ApiEspia(false), vista);

        controlador.mostrarInforme(informe);
        controlador.mostrarCsv("csv");
        controlador.mostrarMensaje("mensaje");
        controlador.mostrarConfirmacion("confirmacion");
        controlador.mostrarError("error");

        assertSame(informe, vista.ultimoInforme);
        assertEquals("csv", vista.csv);
        assertEquals("mensaje", vista.mensajes.get(0));
        assertEquals("confirmacion", vista.confirmaciones.get(0));
        assertEquals("error", vista.errores.get(0));
    }

    @Test
    void exigeApiYVistaNoNulas() {
        assertThrows(NullPointerException.class,
                () -> new InformeOperativoControllerImpl(null, new VistaEspia()));
        assertThrows(NullPointerException.class,
                () -> new InformeOperativoControllerImpl(new ApiEspia(false), null));
    }

    private final class ApiEspia implements InformeOperativoApiClient {

        private final boolean fallar;

        private ApiEspia(boolean fallar) {
            this.fallar = fallar;
        }

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public InformeOperativoDTO generarOcupacion(Solicitante solicitante, LocalDate desde,
                                                    LocalDate hasta) {
            return generar();
        }

        @Override
        public InformeOperativoDTO generarTiemposEspera(Solicitante solicitante,
                                                         LocalDate desde, LocalDate hasta) {
            return generar();
        }

        @Override
        public InformeOperativoDTO generarCancelaciones(Solicitante solicitante,
                                                        LocalDate desde, LocalDate hasta) {
            return generar();
        }

        @Override
        public String exportar(Solicitante solicitante, InformeOperativoDTO informe) {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return "csv";
        }

        private InformeOperativoDTO generar() {
            if (fallar) {
                throw new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
            }
            return informe;
        }
    }

    private static final class VistaEspia implements InformeOperativoView {

        private final List<InformeOperativoDTO> informes = new ArrayList<>();
        private InformeOperativoDTO ultimoInforme;
        private String csv;
        private final List<String> mensajes = new ArrayList<>();
        private final List<String> confirmaciones = new ArrayList<>();
        private final List<String> errores = new ArrayList<>();

        @Override
        public void mostrarInforme(InformeOperativoDTO informe) {
            informes.add(informe);
            ultimoInforme = informe;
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
