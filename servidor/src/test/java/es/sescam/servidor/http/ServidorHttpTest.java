package es.sescam.servidor.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.config.ConfiguracionServidor;

class ServidorHttpTest {

    private static final HttpClient CLIENTE = HttpClient.newHttpClient();

    private static ServidorHttp servidor;

    @BeforeAll
    static void arrancar() throws Exception {
        servidor = new ServidorHttp(new ConfiguracionServidor(), 0);
        servidor.start();
    }

    @AfterAll
    static void parar() {
        servidor.close();
    }

    @Test
    void respondeAlEndpointDeSalud() throws Exception {
        HttpResponse<String> respuesta = get("/health", null);
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("OK"));
    }

    @Test
    void iniciaSesionConCredencialesValidas() throws Exception {
        HttpResponse<String> respuesta = post("sesiones", null,
                "{\"usuario\":\"admin\",\"password\":\"admin\"}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("token-u-admin"));
        assertTrue(respuesta.body().contains("ADMINISTRADOR_SISTEMA"));
    }

    @Test
    void rechazaCredencialesInvalidas() throws Exception {
        HttpResponse<String> respuesta = post("sesiones", null,
                "{\"usuario\":\"admin\",\"password\":\"incorrecta\"}");
        assertEquals(401, respuesta.statusCode());
        assertTrue(respuesta.body().contains("UNAUTHORIZED"));
    }

    @Test
    void rechazaPeticionesSinToken() throws Exception {
        HttpResponse<String> respuesta = post("pacientes/listarPacientes", null, "{\"args\":[]}");
        assertEquals(401, respuesta.statusCode());
    }

    @Test
    void listaPacientesConTokenAdministrador() throws Exception {
        HttpResponse<String> respuesta = post("pacientes/listarPacientes",
                ConfiguracionServidor.TOKEN_ADMIN, "{\"args\":[]}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Ana"));
        assertTrue(respuesta.body().contains("00000001A"));
    }

    @Test
    void aplicaElControlDeAccesoDelDominio() throws Exception {
        HttpResponse<String> respuesta = post("pacientes/listarPacientes",
                ConfiguracionServidor.TOKEN_PACIENTE, "{\"args\":[]}");
        assertEquals(403, respuesta.statusCode());
        assertTrue(respuesta.body().contains("FORBIDDEN"));
    }

    @Test
    void consultaLasCitasDeUnPaciente() throws Exception {
        HttpResponse<String> respuesta = post("citas/listarCitasPorPaciente",
                ConfiguracionServidor.TOKEN_ADMIN, "{\"args\":[1]}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("CONFIRMADA"));
    }

    @Test
    void devuelveLasSolicitudesPendientesDelMedico() throws Exception {
        HttpResponse<String> respuesta = post("solicitudes/listarPendientes",
                ConfiguracionServidor.TOKEN_MEDICO, "{\"args\":[]}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("PENDIENTE"));
    }

    @Test
    void traduceUnaEntidadInexistenteA404() throws Exception {
        HttpResponse<String> respuesta = post("pacientes/obtenerPaciente",
                ConfiguracionServidor.TOKEN_ADMIN, "{\"args\":[9999]}");
        assertEquals(404, respuesta.statusCode());
        assertTrue(respuesta.body().contains("NOT_FOUND"));
    }

    @Test
    void unPacienteSoloPuedeConsultarSusPropiasCitas() throws Exception {
        HttpResponse<String> respuesta = post("citas/listarCitasPorPaciente",
                ConfiguracionServidor.TOKEN_PACIENTE, "{\"args\":[999]}");
        assertEquals(403, respuesta.statusCode());
        assertTrue(respuesta.body().contains("FORBIDDEN"));
    }

    @Test
    void elAdministradorPuedeListarUsuarios() throws Exception {
        HttpResponse<String> respuesta = post("usuarios/listarUsuarios",
                ConfiguracionServidor.TOKEN_ADMIN, "{\"args\":[]}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("admin.demo"));
        assertTrue(respuesta.body().contains("ADMINISTRADOR_SISTEMA"));
    }

    @Test
    void elAdministradorPuedeAceptarUnCambioDeCita() throws Exception {
        HttpResponse<String> peticion = post("citas/solicitarCambioCita",
                ConfiguracionServidor.TOKEN_PACIENTE,
                "{\"args\":[1,\"2026-12-12\",\"12:00\",\"Cambio de prueba\"]}");
        assertEquals(200, peticion.statusCode());
        assertTrue(peticion.body().contains("CAMBIO_SOLICITADO"));

        HttpResponse<String> respuesta = post("citas/aceptarCambioCita",
                ConfiguracionServidor.TOKEN_ADMIN, "{\"args\":[1]}");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("2026-12-12"));
        assertTrue(respuesta.body().contains("CONFIRMADA"));
    }

    private static HttpResponse<String> get(String ruta, String token) throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder()
                .uri(URI.create(servidor.getUrlBase() + ruta))
                .GET();
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return CLIENTE.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> post(String ruta, String token, String cuerpo)
            throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder()
                .uri(URI.create(servidor.getUrlBase() + "/api/v1/" + ruta))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo));
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return CLIENTE.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }
}
