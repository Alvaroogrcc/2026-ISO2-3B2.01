package es.sescam.servidor.http;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import es.sescam.servidor.http.router.Despachador;
import es.sescam.servidor.config.ConfiguracionServidor;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.IntegracionFallida;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Servidor HTTP/JSON del sistema de radiodiagnóstico.
 * <p>
 * Expone una API por recurso ({@code /api/v1/{recurso}/{operacion}}) sobre los
 * controladores de dominio. La autenticación se basa en el token SSO enviado en
 * la cabecera {@code Authorization: Bearer ...}.
 * </p>
 */
public final class ServidorHttp implements AutoCloseable {

    private static final int ERROR_INTERNO = 500;
    private static final int NO_AUTORIZADO = 401;
    private static final int NO_ENCONTRADO = 404;

    private final ConfiguracionServidor configuracion;
    private final Despachador despachador;
    private final HttpServer servidor;
    private final java.util.concurrent.ExecutorService ejecutor;

    /**
     * Crea el servidor en el puerto indicado.
     *
     * @param configuracion grafo de dependencias
     * @param puerto puerto TCP; {@code 0} selecciona uno libre
     * @throws IOException si no se puede abrir el puerto
     */
    public ServidorHttp(ConfiguracionServidor configuracion, int puerto) throws IOException {
        this.configuracion = configuracion;
        this.despachador = new Despachador(configuracion);
        this.servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        this.servidor.createContext("/health", this::salud);
        this.servidor.createContext("/version", this::version);
        this.servidor.createContext("/api/v1/sesiones", this::sesiones);
        this.servidor.createContext("/api/v1", this::api);
        this.ejecutor = Executors.newCachedThreadPool(tarea -> {
            Thread hilo = new Thread(tarea, "servidor-http");
            hilo.setDaemon(true);
            return hilo;
        });
        this.servidor.setExecutor(ejecutor);
    }

    /**
     * Arranca el servidor.
     */
    public void start() {
        servidor.start();
    }

    /**
     * Devuelve el puerto real en el que escucha.
     *
     * @return puerto TCP
     */
    public int getPuerto() {
        return servidor.getAddress().getPort();
    }

    /**
     * Devuelve la URL base local.
     *
     * @return URL base, por ejemplo {@code http://localhost:8080}
     */
    public String getUrlBase() {
        return "http://localhost:" + getPuerto();
    }

    @Override
    public void close() {
        servidor.stop(0);
        ejecutor.shutdownNow();
    }

    private void salud(HttpExchange intercambio) throws IOException {
        responder(intercambio, 200, "{\"estado\":\"OK\"}");
    }

    private void version(HttpExchange intercambio) throws IOException {
        responder(intercambio, 200, "{\"version\":\"0.3.1-SNAPSHOT\"}");
    }

    private void sesiones(HttpExchange intercambio) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(intercambio.getRequestMethod())) {
            responder(intercambio, 204, "");
            return;
        }
        if (!"POST".equalsIgnoreCase(intercambio.getRequestMethod())) {
            responderError(intercambio, new ErrorApi("METHOD_NOT_ALLOWED",
                    "Use POST para iniciar sesión", 405));
            return;
        }
        JsonNode cuerpo = leerCuerpo(intercambio);
        String usuario = cuerpo == null ? null : cuerpo.path("usuario").asText(null);
        String password = cuerpo == null ? null : cuerpo.path("password").asText(null);
        Optional<es.sescam.servidor.seguridad.ServicioSesiones.Sesion> sesion =
                configuracion.servicioSesiones.iniciarSesion(usuario, password);
        if (sesion.isEmpty()) {
            responderError(intercambio, new ErrorApi("UNAUTHORIZED",
                    "Credenciales incorrectas", NO_AUTORIZADO));
            return;
        }
        var datos = sesion.get();
        var autenticado = datos.usuario();
        java.util.Map<String, Object> respuesta = new java.util.LinkedHashMap<>();
        respuesta.put("token", datos.token());
        respuesta.put("usuario", autenticado.getNombreUsuario());
        respuesta.put("nombre", autenticado.getNombreCompleto());
        respuesta.put("dni", autenticado.getDni());
        respuesta.put("rol", autenticado.getRoles().iterator().next().name());
        Long pacienteId = null;
        if (autenticado.getRoles().contains(es.sescam.servidor.seguridad.Rol.PACIENTE)) {
            pacienteId = configuracion.pacienteRepository.findByDni(autenticado.getDni())
                    .map(paciente -> paciente.getId()).orElse(null);
        }
        respuesta.put("pacienteId", pacienteId);
        responder(intercambio, 200, Json.MAPPER.writeValueAsString(respuesta));
    }

    private void api(HttpExchange intercambio) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(intercambio.getRequestMethod())) {
            responder(intercambio, 204, "");
            return;
        }
        String token = extraerToken(intercambio);
        Optional<Usuario> usuario = configuracion.sso.autenticar(token);
        if (usuario.isEmpty()) {
            responderError(intercambio, new ErrorApi("UNAUTHORIZED",
                    "Debe identificarse con un token SSO válido", NO_AUTORIZADO));
            return;
        }

        List<String> segmentos = segmentos(intercambio.getRequestURI().getPath());
        if (segmentos.size() < 4) {
            responderError(intercambio, new ErrorApi("NOT_FOUND",
                    "Ruta no encontrada", NO_ENCONTRADO));
            return;
        }
        String recurso = segmentos.get(2);
        String operacion = segmentos.get(3);

        try {
            JsonNode cuerpo = leerCuerpo(intercambio);
            JsonNode argumentos = cuerpo == null ? null : cuerpo.get("args");
            Object resultado = despachador.invocar(recurso, operacion, usuario.get(), token,
                    argumentos);
            if (resultado == null) {
                responder(intercambio, 204, "");
            } else {
                responder(intercambio, 200, Json.MAPPER.writeValueAsString(resultado));
            }
        } catch (EntidadNoEncontrada excepcion) {
            responderError(intercambio, new ErrorApi("NOT_FOUND", excepcion.getMessage(),
                    NO_ENCONTRADO));
        } catch (AccesoDenegado excepcion) {
            responderError(intercambio, new ErrorApi("FORBIDDEN", excepcion.getMessage(), 403));
        } catch (ValidacionIncorrecta | IllegalArgumentException excepcion) {
            responderError(intercambio, new ErrorApi("BAD_REQUEST", excepcion.getMessage(), 400));
        } catch (IntegracionFallida excepcion) {
            responderError(intercambio, new ErrorApi("INTEGRATION_ERROR", excepcion.getMessage(),
                    502));
        } catch (JsonProcessingException excepcion) {
            responderError(intercambio, new ErrorApi("BAD_REQUEST",
                    "El cuerpo de la petición no es JSON válido", 400));
        } catch (RuntimeException excepcion) {
            excepcion.printStackTrace(System.err);
            responderError(intercambio, new ErrorApi("INTERNAL_ERROR",
                    "Error interno del servidor", ERROR_INTERNO));
        }
    }

    private String extraerToken(HttpExchange intercambio) {
        String cabecera = intercambio.getRequestHeaders().getFirst("Authorization");
        if (cabecera != null && cabecera.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return cabecera.substring(7).trim();
        }
        String token = intercambio.getRequestHeaders().getFirst("X-Token");
        return token == null ? null : token.trim();
    }

    private JsonNode leerCuerpo(HttpExchange intercambio) throws IOException {
        try (InputStream entrada = intercambio.getRequestBody()) {
            byte[] bytes = entrada.readAllBytes();
            if (bytes.length == 0) {
                return null;
            }
            return Json.MAPPER.readTree(new String(bytes, StandardCharsets.UTF_8));
        }
    }

    private List<String> segmentos(String ruta) {
        return java.util.Arrays.stream(ruta.split("/"))
                .filter(segmento -> !segmento.isBlank())
                .map(String::trim)
                .toList();
    }

    private static void responderError(HttpExchange intercambio, ErrorApi error)
            throws IOException {
        String cuerpo = Json.MAPPER.writeValueAsString(error);
        responder(intercambio, error.estado(), cuerpo);
    }

    private static void responder(HttpExchange intercambio, int estado, String cuerpo)
            throws IOException {
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        intercambio.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        intercambio.getResponseHeaders().set("Access-Control-Allow-Headers",
                "Authorization, Content-Type, X-Token");
        intercambio.getResponseHeaders().set("Access-Control-Allow-Methods",
                "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        intercambio.sendResponseHeaders(estado, bytes.length == 0 ? -1 : bytes.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            if (bytes.length > 0) {
                salida.write(bytes);
            }
        }
    }
}
