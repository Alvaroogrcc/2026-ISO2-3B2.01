package es.sescam.cliente.service.http;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;

import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;

/**
 * Factoría de clientes API reales sobre HTTP/JSON.
 * <p>
 * Cada interfaz {@code *ApiClient} se implementa con un proxy dinámico. El
 * recurso se indica al crear el cliente y el nombre del método se usa como
 * operación remota. El token del {@link Solicitante} viaja en la cabecera
 * {@code Authorization}.
 * </p>
 */
public final class ApiClienteProxy {

    private static final Map<String, String> ALIAS = Map.of(
            "obtenerCitasPaciente", "listarCitasPorPaciente",
            "notificarInforme", "notificarInformeDisponible");

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .registerModule(new Jdk8Module())
            .registerModule(new ParameterNamesModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private final String baseUrl;

    /**
     * Crea la factoría.
     *
     * @param baseUrl URL base del servidor, por ejemplo {@code http://localhost:8080}
     */
    public ApiClienteProxy(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /**
     * Crea una implementación HTTP de la interfaz indicada.
     *
     * @param api interfaz {@code *ApiClient}
     * @param recurso recurso remoto, por ejemplo {@code pacientes}
     * @param <T> tipo de la interfaz
     * @return cliente listo para usar
     */
    @SuppressWarnings("unchecked")
    public <T> T crear(Class<T> api, String recurso) {
        return (T) Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[] {api},
                (proxy, metodo, argumentos) -> {
                    if (metodo.getDeclaringClass() == Object.class) {
                        return switch (metodo.getName()) {
                            case "toString" -> "ApiClienteProxy[" + recurso + "]";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == argumentos[0];
                            default -> null;
                        };
                    }
                    if ("getBaseUrl".equals(metodo.getName())) {
                        return baseUrl;
                    }
                    Solicitante solicitante = argumentos == null || argumentos.length == 0
                            ? null : (Solicitante) argumentos[0];
                    List<Object> parametros = new ArrayList<>();
                    if (argumentos != null) {
                        for (int i = 1; i < argumentos.length; i++) {
                            parametros.add(argumentos[i]);
                        }
                    }
                    String operacion = ALIAS.getOrDefault(metodo.getName(), metodo.getName());
                    try {
                        return invocar(recurso, operacion, solicitante, parametros,
                                metodo.getGenericReturnType(), metodo.getReturnType());
                    } catch (java.io.IOException excepcion) {
                        throw new ApiException(new ApiError("IO_ERROR",
                                "Error al procesar la respuesta del servidor", 502), excepcion);
                    } catch (InterruptedException excepcion) {
                        Thread.currentThread().interrupt();
                        throw new ApiException(new ApiError("INTERRUPTED",
                                "La petición al servidor fue interrumpida", 503), excepcion);
                    }
                });
    }

    private Object invocar(String recurso, String operacion, Solicitante solicitante,
                           List<Object> parametros, java.lang.reflect.Type tipoRetorno,
                           Class<?> claseRetorno) throws IOException, InterruptedException {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("args", parametros);
        HttpRequest.Builder peticion = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/v1/" + recurso + "/" + operacion))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(cuerpo)));
        if (solicitante != null && solicitante.getToken() != null
                && !solicitante.getToken().isBlank()) {
            peticion.header("Authorization", "Bearer " + solicitante.getToken());
        }

        HttpResponse<String> respuesta;
        try {
            respuesta = HTTP.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException excepcion) {
            throw new ApiException(new ApiError("CONNECTION_ERROR",
                    "No se puede conectar con el servidor en " + baseUrl, 503), excepcion);
        }

        if (respuesta.statusCode() >= 400) {
            throw error(respuesta);
        }
        if (claseRetorno == void.class || respuesta.statusCode() == 204
                || respuesta.body() == null || respuesta.body().isBlank()) {
            return valorPorDefecto(claseRetorno);
        }
        JavaType tipo = MAPPER.getTypeFactory().constructType(tipoRetorno);
        return MAPPER.readValue(respuesta.body(), tipo);
    }

    private ApiException error(HttpResponse<String> respuesta) {
        try {
            Map<String, Object> datos = MAPPER.readValue(respuesta.body(),
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
                    });
            String codigo = String.valueOf(datos.getOrDefault("codigo", "ERROR"));
            String mensaje = String.valueOf(datos.getOrDefault("mensaje",
                    "Error HTTP " + respuesta.statusCode()));
            return new ApiException(new ApiError(codigo, mensaje, respuesta.statusCode()));
        } catch (IOException excepcion) {
            return new ApiException(new ApiError("HTTP_" + respuesta.statusCode(),
                    respuesta.body() == null || respuesta.body().isBlank()
                            ? "Error HTTP " + respuesta.statusCode() : respuesta.body(),
                    respuesta.statusCode()));
        }
    }

    private static Object valorPorDefecto(Class<?> tipo) {
        if (tipo == boolean.class) {
            return false;
        }
        if (tipo == int.class) {
            return 0;
        }
        if (tipo == long.class) {
            return 0L;
        }
        if (tipo == double.class) {
            return 0.0d;
        }
        return null;
    }
}
