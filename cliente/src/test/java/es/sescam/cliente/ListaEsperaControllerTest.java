package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.ListaEsperaController;
import es.sescam.cliente.controller.ListaEsperaControllerImpl;
import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.api.ListaEsperaApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.ListaEsperaView;

/**
 * Pruebas del controlador de presentación de listas de espera (CU-15).
 */
class ListaEsperaControllerTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 30);

    private final Solicitante administrativo =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void agregarDelegaEnLaApiYMuestraLaConfirmacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.agregar(administrativo, 1L, 2L, PrioridadSolicitud.URGENTE);

        assertEquals(1L, api.ultimaSolicitudId);
        assertEquals(2L, api.ultimaCitaId);
        assertEquals(PrioridadSolicitud.URGENTE, api.ultimaPrioridad);
        assertSame(api.entrada, vista.ultimaEntrada);
        assertEquals("Entrada añadida a la lista de espera", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void listarPendientesDelegaYEntregaLaListaALaVista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.listarPendientes(administrativo, 10L);

        assertEquals(10L, api.ultimoTipoPruebaId);
        assertEquals(1, vista.ultimaLista.size());
        assertSame(api.entrada, vista.ultimaLista.get(0));
    }

    @Test
    void reordenarYRetirarDeleganEnLaApi() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.reordenar(administrativo, 1L, PrioridadSolicitud.PREFERENTE);
        assertEquals(1L, api.ultimoId);
        assertEquals(PrioridadSolicitud.PREFERENTE, api.ultimaPrioridad);
        assertEquals("Entrada reordenada correctamente", vista.ultimaConfirmacion);

        controlador.retirar(administrativo, 2L);
        assertEquals(2L, api.ultimoId);
        assertEquals("Entrada retirada de la lista de espera", vista.ultimaConfirmacion);
    }

    @Test
    void buscarHuecoMuestraElHuecoYLaConfirmacion() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.buscarHueco(administrativo, 2L, FECHA);

        assertEquals(2L, api.ultimoDoctorId);
        assertEquals(FECHA, api.ultimaFecha);
        assertEquals(Optional.of(LocalTime.of(9, 0)), vista.ultimoHueco);
        assertEquals("Hueco disponible a las 09:00", vista.ultimaConfirmacion);
    }

    @Test
    void buscarHuecoSinDisponibilidadMuestraUnMensaje() {
        ApiEspia api = new ApiEspia();
        api.hueco = Optional.empty();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.buscarHueco(administrativo, 2L, FECHA);

        assertEquals(Optional.empty(), vista.ultimoHueco);
        assertEquals("No hay hueco disponible en la agenda", vista.ultimoMensaje);
    }

    @Test
    void asignarSiguienteDelegaYConfirma() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.asignarSiguiente(administrativo, 10L, 2L, FECHA);

        assertEquals(10L, api.ultimoTipoPruebaId);
        assertEquals(2L, api.ultimoDoctorId);
        assertEquals(FECHA, api.ultimaFecha);
        assertSame(api.entrada, vista.ultimaEntrada);
        assertEquals("Cita asignada desde la lista de espera", vista.ultimaConfirmacion);
    }

    @Test
    void capturaLosErroresDeLaApiYLosMuestraEnLaVista() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN",
                "Solo el personal administrativo puede gestionar listas de espera", 403));
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.agregar(administrativo, 1L, 2L, PrioridadSolicitud.URGENTE);
        assertEquals("Solo el personal administrativo puede gestionar listas de espera",
                vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);
        assertNull(vista.ultimaEntrada);

        controlador.listarPendientes(administrativo, null);
        assertEquals("Solo el personal administrativo puede gestionar listas de espera",
                vista.ultimoError);
        assertTrue(vista.ultimaLista.isEmpty());
    }

    @Test
    void capturaLosErroresDeReordenarRetirarBuscarHuecoYAsignarSiguiente() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("LISTA_ESPERA_NOT_FOUND",
                "No se ha encontrado la entrada", 404));
        VistaEspia vista = new VistaEspia();
        ListaEsperaController controlador = new ListaEsperaControllerImpl(api, vista);

        controlador.reordenar(administrativo, 1L, PrioridadSolicitud.URGENTE);
        assertEquals("No se ha encontrado la entrada", vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);
        assertNull(vista.ultimaEntrada);

        controlador.retirar(administrativo, 2L);
        assertEquals("No se ha encontrado la entrada", vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);

        controlador.buscarHueco(administrativo, 2L, FECHA);
        assertEquals("No se ha encontrado la entrada", vista.ultimoError);
        assertEquals(Optional.empty(), vista.ultimoHueco);

        controlador.asignarSiguiente(administrativo, 10L, 2L, FECHA);
        assertEquals("No se ha encontrado la entrada", vista.ultimoError);
        assertNull(vista.ultimaConfirmacion);
        assertNull(vista.ultimaEntrada);
    }

    /**
     * Doble de la API que registra las llamadas y permite inyectar un error.
     */
    private static final class ApiEspia implements ListaEsperaApiClient {

        private final ListaEsperaDTO entrada = new ListaEsperaDTO(1L, 10L, 20L, 30L, 40L,
                "Prueba", PrioridadSolicitud.URGENTE, null, "EN_ESPERA", null);
        private Long ultimaSolicitudId;
        private Long ultimaCitaId;
        private Long ultimoId;
        private Long ultimoTipoPruebaId;
        private Long ultimoDoctorId;
        private LocalDate ultimaFecha;
        private PrioridadSolicitud ultimaPrioridad;
        private Optional<LocalTime> hueco = Optional.of(LocalTime.of(9, 0));
        private ApiException error;

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public ListaEsperaDTO agregar(Solicitante solicitante, Long solicitudId, Long citaId,
                                      PrioridadSolicitud prioridad) {
            comprobarError();
            ultimaSolicitudId = solicitudId;
            ultimaCitaId = citaId;
            ultimaPrioridad = prioridad;
            return entrada;
        }

        @Override
        public List<ListaEsperaDTO> listarPendientes(Solicitante solicitante, Long tipoPruebaId) {
            comprobarError();
            ultimoTipoPruebaId = tipoPruebaId;
            return new ArrayList<>(List.of(entrada));
        }

        @Override
        public ListaEsperaDTO reordenar(Solicitante solicitante, Long id,
                                        PrioridadSolicitud nuevaPrioridad) {
            comprobarError();
            ultimoId = id;
            ultimaPrioridad = nuevaPrioridad;
            return entrada;
        }

        @Override
        public void retirar(Solicitante solicitante, Long id) {
            comprobarError();
            ultimoId = id;
        }

        @Override
        public Optional<LocalTime> buscarHueco(Solicitante solicitante, Long doctorId,
                                               LocalDate fecha) {
            comprobarError();
            ultimoDoctorId = doctorId;
            ultimaFecha = fecha;
            return hueco;
        }

        @Override
        public ListaEsperaDTO asignarSiguiente(Solicitante solicitante, Long tipoPruebaId,
                                               Long doctorId, LocalDate fecha) {
            comprobarError();
            ultimoTipoPruebaId = tipoPruebaId;
            ultimoDoctorId = doctorId;
            ultimaFecha = fecha;
            return entrada;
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
    private static final class VistaEspia implements ListaEsperaView {

        private List<ListaEsperaDTO> ultimaLista = new ArrayList<>();
        private ListaEsperaDTO ultimaEntrada;
        private Optional<LocalTime> ultimoHueco = Optional.empty();
        private String ultimoMensaje;
        private String ultimaConfirmacion;
        private String ultimoError;

        @Override
        public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
            ultimaLista = new ArrayList<>(entradas);
        }

        @Override
        public void mostrarEntrada(ListaEsperaDTO entrada) {
            ultimaEntrada = entrada;
        }

        @Override
        public void mostrarHueco(Optional<LocalTime> hueco) {
            ultimoHueco = hueco;
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            ultimoMensaje = mensaje;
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
