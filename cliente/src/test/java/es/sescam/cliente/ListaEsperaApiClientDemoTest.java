package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.api.ListaEsperaApiClient;
import es.sescam.cliente.soporte.ListaEsperaApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Pruebas del contrato API de listas de espera (CU-15).
 */
class ListaEsperaApiClientDemoTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    private final Solicitante administrativo =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void exigeSolicitanteAutenticadoYAdministrativo() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");
        Solicitante medico = new Solicitante("12345678B", RolSolicitante.DOCTOR);
        Solicitante paciente = new Solicitante("12345678C", RolSolicitante.PACIENTE);

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPendientes(null, null)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarPendientes(medico, null)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarPendientes(paciente, null)).getError().getStatus());
    }

    @Test
    void exigeUnDniInformadoAunqueElSolicitanteLoOculte() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPendientes(new SolicitanteSinDni(null), null))
                .getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPendientes(new SolicitanteSinDni("   "), null))
                .getError().getStatus());
    }

    @Test
    void devuelveLaUrlBaseConLaQueSeConstruyo() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost:8080");

        assertEquals("http://localhost:8080", api.getBaseUrl());
    }

    @Test
    void reordenarRechazaEntradasQueYaNoEstanEnEspera() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");
        ListaEsperaDTO asignada = api.asignarSiguiente(administrativo, 1L, 2L, FECHA);

        assertEquals("ASIGNADA", asignada.getEstado());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reordenar(administrativo, asignada.getId(),
                        PrioridadSolicitud.URGENTE)).getError().getStatus());
    }

    @Test
    void validaLosParametrosObligatorios() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        assertEquals(400, assertThrows(ApiException.class,
                () -> api.agregar(administrativo, null, 2L, PrioridadSolicitud.URGENTE))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.agregar(administrativo, 1L, null, PrioridadSolicitud.URGENTE))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.agregar(administrativo, 1L, 2L, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reordenar(administrativo, null, PrioridadSolicitud.URGENTE))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reordenar(administrativo, 1L, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.retirar(administrativo, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.buscarHueco(administrativo, null, FECHA)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.buscarHueco(administrativo, 2L, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.asignarSiguiente(administrativo, null, 2L, FECHA))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.asignarSiguiente(administrativo, 1L, null, FECHA))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.asignarSiguiente(administrativo, 1L, 2L, null)).getError().getStatus());
    }

    @Test
    void listarPendientesDevuelveTresEntradasDeDemostracionOrdenadas() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        List<ListaEsperaDTO> pendientes = api.listarPendientes(administrativo, null);

        assertEquals(3, pendientes.size());
        assertEquals(List.of(PrioridadSolicitud.URGENTE, PrioridadSolicitud.PREFERENTE,
                PrioridadSolicitud.ORDINARIA),
                pendientes.stream().map(ListaEsperaDTO::getPrioridad).toList());
        assertTrue(pendientes.stream().allMatch(entrada -> "EN_ESPERA".equals(entrada.getEstado())));
    }

    @Test
    void listarPendientesFiltraPorTipoDePrueba() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        List<ListaEsperaDTO> pendientes = api.listarPendientes(administrativo, 2L);

        assertEquals(1, pendientes.size());
        assertEquals(2L, pendientes.get(0).getTipoPruebaId());
    }

    @Test
    void agregarRegistraLaEntradaYLaIncluyeEnElListado() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        ListaEsperaDTO entrada = api.agregar(administrativo, 500L, 600L,
                PrioridadSolicitud.PREFERENTE);

        assertEquals(500L, entrada.getSolicitudId());
        assertEquals(600L, entrada.getCitaId());
        assertEquals("EN_ESPERA", entrada.getEstado());
        assertEquals(4, api.listarPendientes(administrativo, null).size());
    }

    @Test
    void reordenarYRetirarModificanLaEntradaExistente() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        ListaEsperaDTO reordenada = api.reordenar(administrativo, 3L,
                PrioridadSolicitud.URGENTE);
        assertEquals(PrioridadSolicitud.URGENTE, reordenada.getPrioridad());

        api.retirar(administrativo, 1L);
        assertEquals(2, api.listarPendientes(administrativo, null).size());
    }

    @Test
    void reordenarRetirarYAsignarDevuelvenNotFoundSiLaEntradaNoExiste() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        assertEquals(404, assertThrows(ApiException.class,
                () -> api.reordenar(administrativo, 999L, PrioridadSolicitud.URGENTE))
                .getError().getStatus());
        assertEquals(404, assertThrows(ApiException.class,
                () -> api.retirar(administrativo, 999L)).getError().getStatus());
        assertEquals(404, assertThrows(ApiException.class,
                () -> api.asignarSiguiente(administrativo, 999L, 2L, FECHA))
                .getError().getStatus());
    }

    @Test
    void buscarHuecoDevuelveLasNueve() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        assertEquals(Optional.of(LocalTime.of(9, 0)),
                api.buscarHueco(administrativo, 2L, FECHA));
    }

    @Test
    void asignarSiguienteMarcaLaEntradaComoAsignada() {
        ListaEsperaApiClient api = new ListaEsperaApiClientDemo("http://localhost");

        ListaEsperaDTO asignada = api.asignarSiguiente(administrativo, 1L, 2L, FECHA);

        assertEquals("ASIGNADA", asignada.getEstado());
        assertEquals(2, api.listarPendientes(administrativo, null).size());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.retirar(administrativo, asignada.getId())).getError().getStatus());
    }

    /**
     * Doble de {@link Solicitante} que permite simular un DNI nulo o en blanco.
     */
    private static final class SolicitanteSinDni extends Solicitante {

        private final String dni;

        private SolicitanteSinDni(String dni) {
            super("00000000T", RolSolicitante.ADMINISTRADOR);
            this.dni = dni;
        }

        @Override
        public String getDni() {
            return dni;
        }
    }
}
