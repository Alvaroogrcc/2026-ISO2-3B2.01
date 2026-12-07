package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import es.sescam.cliente.service.api.CitaApiClient;
import es.sescam.cliente.service.api.ListaEsperaApiClient;
import es.sescam.cliente.service.api.PacienteApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.http.ApiClienteProxy;

class ApiClienteProxyTest {

    private static HttpServer servidor;
    private static ApiClienteProxy factoria;
    private static final AtomicReference<String> ULTIMO_TOKEN = new AtomicReference<>();
    private static final AtomicReference<String> ULTIMA_RUTA = new AtomicReference<>();

    @BeforeAll
    static void arrancar() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress(0), 0);
        servidor.createContext("/api/v1/", ApiClienteProxyTest::atender);
        servidor.start();
        factoria = new ApiClienteProxy("http://localhost:" + servidor.getAddress().getPort());
    }

    @AfterAll
    static void parar() {
        servidor.stop(0);
    }

    private static void atender(HttpExchange intercambio) throws IOException {
        ULTIMA_RUTA.set(intercambio.getRequestURI().getPath());
        ULTIMO_TOKEN.set(intercambio.getRequestHeaders().getFirst("Authorization"));
        String ruta = intercambio.getRequestURI().getPath();
        int estado = 200;
        String cuerpo = "[]";
        if (ruta.endsWith("/listarPacientes")) {
            cuerpo = "[{\"id\":1,\"nombre\":\"Ana\",\"apellidos\":\"Demo\","
                    + "\"dni\":\"00000001A\"}]";
        } else if (ruta.endsWith("/obtenerPaciente")) {
            estado = 403;
            cuerpo = "{\"codigo\":\"FORBIDDEN\",\"mensaje\":\"Sin permiso\",\"estado\":403}";
        } else if (ruta.endsWith("/buscarHueco")) {
            cuerpo = "\"09:00:00\"";
        } else if (ruta.endsWith("/listarCitasPorPaciente")) {
            cuerpo = "[]";
        }
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json");
        intercambio.sendResponseHeaders(estado, bytes.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(bytes);
        }
    }

    private static Solicitante admin() {
        return new Solicitante("00000001A", RolSolicitante.ADMINISTRADOR, "token-prueba");
    }

    @Test
    void enviaElTokenYDeserializaUnaLista() {
        PacienteApiClient api = factoria.crear(PacienteApiClient.class, "pacientes");
        var pacientes = api.listarPacientes(admin());

        assertEquals(1, pacientes.size());
        assertEquals("Ana", pacientes.get(0).getNombre());
        assertEquals("Bearer token-prueba", ULTIMO_TOKEN.get());
        assertTrue(ULTIMA_RUTA.get().endsWith("/pacientes/listarPacientes"));
    }

    @Test
    void traduceLosErroresHttpAApiException() {
        PacienteApiClient api = factoria.crear(PacienteApiClient.class, "pacientes");
        ApiException excepcion = assertThrows(ApiException.class,
                () -> api.obtenerPaciente(admin(), 1L));

        assertEquals(403, excepcion.getError().getStatus());
        assertEquals("FORBIDDEN", excepcion.getError().getCode());
    }

    @Test
    void deserializaOptionalYRespetaLosAlias() {
        ListaEsperaApiClient espera = factoria.crear(ListaEsperaApiClient.class, "listas-espera");
        Optional<LocalTime> hueco = espera.buscarHueco(admin(), 1L, java.time.LocalDate.now());

        assertEquals(Optional.of(LocalTime.of(9, 0)), hueco);

        CitaApiClient citas = factoria.crear(CitaApiClient.class, "citas");
        citas.obtenerCitasPaciente(admin(), 1L);
        assertTrue(ULTIMA_RUTA.get().endsWith("/citas/listarCitasPorPaciente"));
    }
}
