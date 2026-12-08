package es.sescam.cliente.service.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Sesion;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Cliente del endpoint de inicio de sesión.
 */
public final class SesionCliente {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String baseUrl;

    /**
     * Crea el cliente de sesiones.
     *
     * @param baseUrl URL base del servidor
     */
    public SesionCliente(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /**
     * Inicia sesión con usuario y contraseña.
     *
     * @param usuario alias de acceso
     * @param password contraseña
     * @return sesión, o vacío si las credenciales no son válidas
     */
    public Optional<Sesion> iniciarSesion(String usuario, String password) {
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("usuario", usuario);
        cuerpo.put("password", password);
        HttpRequest peticion;
        try {
            peticion = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/v1/sesiones"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(cuerpo)))
                    .build();
        } catch (IOException excepcion) {
            throw new ApiException(new ApiError("IO_ERROR",
                    "No se pudo preparar la petición de login", 500), excepcion);
        }

        HttpResponse<String> respuesta;
        try {
            respuesta = HTTP.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (IOException excepcion) {
            throw new ApiException(new ApiError("CONNECTION_ERROR",
                    "No se puede conectar con el servidor en " + baseUrl, 503), excepcion);
        } catch (InterruptedException excepcion) {
            Thread.currentThread().interrupt();
            throw new ApiException(new ApiError("INTERRUPTED",
                    "El login fue interrumpido", 503), excepcion);
        }

        if (respuesta.statusCode() == 401) {
            return Optional.empty();
        }
        if (respuesta.statusCode() >= 400) {
            throw new ApiException(new ApiError("HTTP_" + respuesta.statusCode(),
                    "Error al iniciar sesión (" + respuesta.statusCode() + ")",
                    respuesta.statusCode()));
        }
        try {
            Map<String, Object> datos = MAPPER.readValue(respuesta.body(),
                    new TypeReference<Map<String, Object>>() {
                    });
            Object dni = datos.get("dni");
            Object pacienteId = datos.get("pacienteId");
            return Optional.of(new Sesion(
                    String.valueOf(datos.get("token")),
                    dni == null ? "00000000T" : String.valueOf(dni),
                    String.valueOf(datos.get("nombre")),
                    rol(String.valueOf(datos.get("rol"))),
                    pacienteId == null ? null : ((Number) pacienteId).longValue()));
        } catch (IOException excepcion) {
            throw new ApiException(new ApiError("IO_ERROR",
                    "Respuesta de login no válida", 502), excepcion);
        }
    }

    private static RolSolicitante rol(String valor) {
        return switch (valor) {
            case "MEDICO" -> RolSolicitante.DOCTOR;
            case "PACIENTE" -> RolSolicitante.PACIENTE;
            default -> RolSolicitante.ADMINISTRADOR;
        };
    }
}
