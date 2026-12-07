package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.AuditoriaController;
import es.sescam.cliente.controller.AuditoriaControllerImpl;
import es.sescam.cliente.model.AuditoriaDTO;
import es.sescam.cliente.model.FiltroAuditoriaDTO;
import es.sescam.cliente.service.api.AuditoriaApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.AuditoriaView;

/**
 * Pruebas del controlador de presentación de auditoría (CU-19).
 */
class AuditoriaControllerTest {

    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void entregaPistasYConfirmacionALaVista() {
        List<AuditoriaDTO> pistas = List.of(new AuditoriaDTO(1L, "ACCESO", "u-medico",
                Instant.parse("2026-11-29T10:00:00Z"), "paciente/1", "CONSULTAR", null));
        AuditoriaApiClient api = new AuditoriaApiClient() {
            @Override
            public String getBaseUrl() {
                return "http://localhost:8080/api";
            }

            @Override
            public List<AuditoriaDTO> consultarPistas(Solicitante solicitante,
                                                      FiltroAuditoriaDTO filtro) {
                return pistas;
            }
        };
        VistaFalsa vista = new VistaFalsa();
        AuditoriaController controlador = new AuditoriaControllerImpl(api, vista);

        controlador.consultarPistas(administrador, FiltroAuditoriaDTO.todo());

        assertSame(pistas, vista.pistas);
        assertEquals("Pistas de auditoría consultadas", vista.mensaje);
    }

    @Test
    void comunicaErroresDeLaApiALaVista() {
        AuditoriaApiClient api = new AuditoriaApiClient() {
            @Override
            public String getBaseUrl() {
                return "http://localhost:8080/api";
            }

            @Override
            public List<AuditoriaDTO> consultarPistas(Solicitante solicitante,
                                                      FiltroAuditoriaDTO filtro) {
                throw new ApiException(new ApiError("FORBIDDEN", "Acceso denegado", 403));
            }
        };
        VistaFalsa vista = new VistaFalsa();
        AuditoriaController controlador = new AuditoriaControllerImpl(api, vista);

        controlador.consultarPistas(administrador, null);

        assertEquals("Acceso denegado", vista.error);
        assertTrue(vista.pistas.isEmpty());
    }

    private static final class VistaFalsa implements AuditoriaView {

        private List<AuditoriaDTO> pistas = new ArrayList<>();
        private String mensaje;
        private String error;

        @Override
        public void mostrarPistas(List<AuditoriaDTO> pistas) {
            this.pistas = pistas;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            this.mensaje = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            this.error = mensaje;
        }
    }
}
