package es.sescam.servidor.http.router;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;

import es.sescam.servidor.http.Json;
import es.sescam.servidor.config.ConfiguracionServidor;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Traduce una operación de la API a una llamada al controlador de dominio.
 * <p>
 * El recurso y la operación viajan en la URL; el cuerpo lleva un array
 * {@code args}. El usuario autenticado se inyecta en los métodos que lo
 * declaran, igual que el token SSO en el controlador de integración.
 * </p>
 */
public final class Despachador {

    private static final Set<String> OPERACIONES_QUE_ADMITEN_VACIO = Set.of("buscarHueco");

    private final Mapeador mapeador;
    private final ConfiguracionServidor configuracion;
    private final Map<String, Controlador> controladores = new LinkedHashMap<>();

    /**
     * Registra todos los controladores de la aplicación.
     *
     * @param configuracion grafo de dependencias
     */
    public Despachador(ConfiguracionServidor configuracion) {
        this.configuracion = configuracion;
        this.mapeador = new Mapeador(configuracion);
        registrar("pacientes", configuracion.pacienteController, false);
        registrar("medicos", configuracion.doctorController, false);
        registrar("citas", configuracion.citaController, false);
        registrar("solicitudes", configuracion.solicitudController, false);
        registrar("estado-solicitudes", configuracion.estadoSolicitudesController, false);
        registrar("agendas", configuracion.agendaMedicaController, false);
        registrar("auditoria", configuracion.auditoriaController, false);
        registrar("historial", configuracion.historialPruebasController, false);
        registrar("incidencias", configuracion.incidenciaEncuestaController, false);
        registrar("seguimientos", configuracion.seguimientoController, false);
        registrar("informacion-seguimiento", configuracion.informacionSeguimientoController, false);
        registrar("informes", configuracion.informeController, false);
        registrar("informes-operativos", configuracion.informeOperativoController, false);
        registrar("estadisticas-globales", configuracion.estadisticaGlobalController, false);
        registrar("estadisticas-medico", configuracion.estadisticaMedicoController, false);
        registrar("integracion", configuracion.integracionController, true);
        registrar("listas-espera", configuracion.listaEsperaController, false);
        registrar("notificaciones", configuracion.notificacionController, false);
        registrar("parametros", configuracion.parametrosController, false);
        registrar("realizaciones", configuracion.registroController, false);
        registrar("usuarios", configuracion.gestionUsuariosController, false);
    }

    private void registrar(String recurso, Object controlador, boolean inyectaToken) {
        controladores.put(recurso, new Controlador(controlador, inyectaToken));
    }

    /**
     * Ejecuta una operación.
     *
     * @param recurso recurso de la API
     * @param operacion nombre del método del controlador
     * @param usuario usuario autenticado
     * @param token token SSO de la petición
     * @param argumentos array JSON de argumentos
     * @return resultado convertido a DTO, o {@code null} si no devuelve valor
     */
    public Object invocar(String recurso, String operacion, Usuario usuario, String token,
                          JsonNode argumentos) {
        Controlador controlador = controladores.get(recurso);
        if (controlador == null) {
            throw new EntidadNoEncontrada("Recurso no encontrado: " + recurso);
        }
        comprobarPropiedad(recurso, operacion, usuario, argumentos);
        int numeroArgumentos = argumentos == null || !argumentos.isArray() ? 0
                : argumentos.size();
        Method metodo = buscarMetodo(controlador.objeto(), operacion, numeroArgumentos,
                controlador.inyectaToken());
        Object[] valores = construirArgumentos(metodo, controlador.inyectaToken(), usuario, token,
                argumentos);
        try {
            Object resultado = metodo.invoke(controlador.objeto(), valores);
            if (resultado instanceof Optional<?> optional && optional.isEmpty()
                    && !OPERACIONES_QUE_ADMITEN_VACIO.contains(operacion)) {
                throw new EntidadNoEncontrada("No se ha encontrado el recurso solicitado");
            }
            return mapeador.aDto(resultado);
        } catch (InvocationTargetException excepcion) {
            Throwable causa = excepcion.getCause();
            if (causa instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new IllegalStateException(causa);
        } catch (IllegalAccessException excepcion) {
            throw new IllegalStateException("No se puede invocar " + operacion, excepcion);
        }
    }

    private void comprobarPropiedad(String recurso, String operacion, Usuario usuario,
                                    JsonNode argumentos) {
        if (usuario == null || !usuario.tieneRol(Rol.PACIENTE)) {
            return;
        }
        Long propio = configuracion.pacienteRepository.findByDni(usuario.getDni())
                .map(Paciente::getId).orElse(null);
        if (propio == null) {
            throw new AccesoDenegado("El paciente de la sesión no está identificado");
        }
        if (esOperacionPorPaciente(recurso, operacion)) {
            Long solicitado = primerNumero(argumentos);
            if (solicitado == null || !solicitado.equals(propio)) {
                throw new AccesoDenegado("Un paciente solo puede consultar su propia información");
            }
        }
        if ("citas".equals(recurso) && "obtenerCita".equals(operacion)) {
            Long citaId = primerNumero(argumentos);
            Cita cita = citaId == null ? null
                    : configuracion.citaRepository.findById(citaId).orElse(null);
            if (cita == null || cita.getPaciente() == null
                    || !propio.equals(cita.getPaciente().getId())) {
                throw new AccesoDenegado("Un paciente solo puede consultar sus propias citas");
            }
        }
    }

    private static boolean esOperacionPorPaciente(String recurso, String operacion) {
        if (!operacion.startsWith("listar") && !operacion.startsWith("obtener")) {
            return false;
        }
        return switch (recurso) {
            case "citas" -> "listarCitasPorPaciente".equals(operacion);
            case "notificaciones", "informacion-seguimiento", "informes" ->
                    "listarPorPaciente".equals(operacion);
            case "seguimientos" -> "listarPorPaciente".equals(operacion)
                    || "listarReglasPorPaciente".equals(operacion);
            default -> false;
        };
    }

    private static Long primerNumero(JsonNode argumentos) {
        if (argumentos == null || !argumentos.isArray() || argumentos.isEmpty()
                || argumentos.get(0).isNull() || !argumentos.get(0).isNumber()) {
            return null;
        }
        return argumentos.get(0).asLong();
    }

    private Method buscarMetodo(Object controlador, String operacion, int numeroArgumentos,
                                boolean inyectaToken) {
        for (Method metodo : controlador.getClass().getMethods()) {
            if (!metodo.getName().equals(operacion)) {
                continue;
            }
            long esperados = 0;
            for (Class<?> tipo : metodo.getParameterTypes()) {
                if (tipo != Usuario.class) {
                    esperados++;
                }
            }
            if (inyectaToken) {
                esperados--;
            }
            if (esperados == numeroArgumentos) {
                return metodo;
            }
        }
        throw new EntidadNoEncontrada("Operación no encontrada: " + operacion);
    }

    private Object[] construirArgumentos(Method metodo, boolean inyectaToken, Usuario usuario,
                                         String token, JsonNode argumentos) {
        Class<?>[] tipos = metodo.getParameterTypes();
        Object[] valores = new Object[tipos.length];
        int indiceArgumento = 0;
        boolean tokenInyectado = false;
        for (int i = 0; i < tipos.length; i++) {
            if (tipos[i] == Usuario.class) {
                if (usuario == null) {
                    throw new EntidadNoEncontrada("Usuario no autenticado");
                }
                valores[i] = usuario;
                continue;
            }
            if (inyectaToken && !tokenInyectado && tipos[i] == String.class) {
                valores[i] = token;
                tokenInyectado = true;
                continue;
            }
            JsonNode nodo = argumentos == null || !argumentos.isArray() ? null
                    : argumentos.get(indiceArgumento);
            Type generico = metodo.getGenericParameterTypes()[i];
            if (tipos[i] == Set.class && generico instanceof java.lang.reflect.ParameterizedType) {
                valores[i] = Json.MAPPER.convertValue(nodo,
                        Json.MAPPER.getTypeFactory().constructType(generico));
            } else {
                valores[i] = mapeador.aDominio(nodo, tipos[i]);
            }
            indiceArgumento++;
        }
        return valores;
    }

    private record Controlador(Object objeto, boolean inyectaToken) {
    }
}
