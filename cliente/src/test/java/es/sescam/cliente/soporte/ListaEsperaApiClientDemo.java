package es.sescam.cliente.soporte;


import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.ListaEsperaApiClient;

/**
 * Implementación del contrato API de listas de espera (CU-15).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se aplican las
 * validaciones del contrato y se trabaja sobre una lista de demostración de tres
 * entradas con prioridades distintas. Los errores se devuelven con los códigos
 * coherentes del contrato ({@code 400}, {@code 401}, {@code 403} o {@code 404}).
 * </p>
 */
public class ListaEsperaApiClientDemo implements ListaEsperaApiClient {

    private static final String ESTADO_EN_ESPERA = "EN_ESPERA";
    private static final String ESTADO_ASIGNADA = "ASIGNADA";
    private static final String ESTADO_RETIRADA = "RETIRADA";

    private final String baseUrl;
    private final List<ListaEsperaDTO> entradas = new ArrayList<>();
    private long secuencia = 3;

    /**
     * Crea el cliente con la URL base de la API y su lista de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public ListaEsperaApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        entradas.add(new ListaEsperaDTO(1L, 101L, 201L, 301L, 1L, "Radiografía de tórax",
                PrioridadSolicitud.URGENTE, Instant.parse("2026-11-20T08:00:00Z"),
                ESTADO_EN_ESPERA, null));
        entradas.add(new ListaEsperaDTO(2L, 102L, 202L, 302L, 2L, "TAC abdominal",
                PrioridadSolicitud.PREFERENTE, Instant.parse("2026-11-21T09:00:00Z"),
                ESTADO_EN_ESPERA, null));
        entradas.add(new ListaEsperaDTO(3L, 103L, 203L, 303L, 3L, "Resonancia magnética lumbar",
                PrioridadSolicitud.ORDINARIA, Instant.parse("2026-11-22T10:00:00Z"),
                ESTADO_EN_ESPERA, null));
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public ListaEsperaDTO agregar(Solicitante solicitante, Long solicitudId, Long citaId,
                                  PrioridadSolicitud prioridad) {
        validarAcceso(solicitante);
        exigirParametro(solicitudId, "El identificador de la solicitud es obligatorio");
        exigirParametro(citaId, "El identificador de la cita es obligatorio");
        if (prioridad == null) {
            throw peticionInvalida("La prioridad es obligatoria");
        }
        secuencia++;
        ListaEsperaDTO entrada = new ListaEsperaDTO(secuencia, 100L, solicitudId, citaId, 1L,
                "Prueba de demostración", prioridad, Instant.now(), ESTADO_EN_ESPERA, null);
        entradas.add(entrada);
        return entrada;
    }

    @Override
    public List<ListaEsperaDTO> listarPendientes(Solicitante solicitante, Long tipoPruebaId) {
        validarAcceso(solicitante);
        List<ListaEsperaDTO> pendientes = new ArrayList<>();
        for (ListaEsperaDTO entrada : entradas) {
            if (ESTADO_EN_ESPERA.equals(entrada.getEstado())
                    && (tipoPruebaId == null || tipoPruebaId.equals(entrada.getTipoPruebaId()))) {
                pendientes.add(entrada);
            }
        }
        pendientes.sort(Comparator
                .comparingInt((ListaEsperaDTO entrada) -> rangoPrioridad(entrada.getPrioridad()))
                .thenComparing(ListaEsperaDTO::getFechaEntrada,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return pendientes;
    }

    @Override
    public ListaEsperaDTO reordenar(Solicitante solicitante, Long id,
                                    PrioridadSolicitud nuevaPrioridad) {
        validarAcceso(solicitante);
        exigirParametro(id, "El identificador de la entrada es obligatorio");
        if (nuevaPrioridad == null) {
            throw peticionInvalida("La prioridad es obligatoria");
        }
        ListaEsperaDTO entrada = buscarEntrada(id);
        if (!ESTADO_EN_ESPERA.equals(entrada.getEstado())) {
            throw peticionInvalida("La entrada no está en espera");
        }
        entrada.setPrioridad(nuevaPrioridad);
        return entrada;
    }

    @Override
    public void retirar(Solicitante solicitante, Long id) {
        validarAcceso(solicitante);
        exigirParametro(id, "El identificador de la entrada es obligatorio");
        ListaEsperaDTO entrada = buscarEntrada(id);
        if (!ESTADO_EN_ESPERA.equals(entrada.getEstado())) {
            throw peticionInvalida("La entrada no está en espera");
        }
        entrada.setEstado(ESTADO_RETIRADA);
    }

    @Override
    public Optional<LocalTime> buscarHueco(Solicitante solicitante, Long doctorId, LocalDate fecha) {
        validarAcceso(solicitante);
        exigirParametro(doctorId, "El identificador del doctor es obligatorio");
        if (fecha == null) {
            throw peticionInvalida("La fecha es obligatoria");
        }
        return Optional.of(LocalTime.of(9, 0));
    }

    @Override
    public ListaEsperaDTO asignarSiguiente(Solicitante solicitante, Long tipoPruebaId,
                                           Long doctorId, LocalDate fecha) {
        validarAcceso(solicitante);
        exigirParametro(tipoPruebaId, "El identificador del tipo de prueba es obligatorio");
        exigirParametro(doctorId, "El identificador del doctor es obligatorio");
        if (fecha == null) {
            throw peticionInvalida("La fecha es obligatoria");
        }
        for (ListaEsperaDTO entrada : listarPendientes(solicitante, tipoPruebaId)) {
            entrada.setEstado(ESTADO_ASIGNADA);
            entrada.setFechaAsignacion(Instant.now());
            return entrada;
        }
        throw noEncontrada("No hay entradas en espera para el tipo de prueba indicado");
    }

    private void validarAcceso(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
        if (solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo el personal administrativo puede gestionar listas de espera", 403));
        }
    }

    private void exigirParametro(Long valor, String mensaje) {
        if (valor == null) {
            throw peticionInvalida(mensaje);
        }
    }

    private ListaEsperaDTO buscarEntrada(Long id) {
        for (ListaEsperaDTO entrada : entradas) {
            if (id.equals(entrada.getId())) {
                return entrada;
            }
        }
        throw noEncontrada("No se ha encontrado la entrada de lista de espera indicada");
    }

    private int rangoPrioridad(PrioridadSolicitud prioridad) {
        if (prioridad == PrioridadSolicitud.URGENTE) {
            return 0;
        }
        if (prioridad == PrioridadSolicitud.PREFERENTE) {
            return 1;
        }
        if (prioridad == PrioridadSolicitud.ORDINARIA) {
            return 2;
        }
        return Integer.MAX_VALUE;
    }

    private ApiException peticionInvalida(String mensaje) {
        return new ApiException(new ApiError("LISTA_ESPERA_INVALID_REQUEST", mensaje, 400));
    }

    private ApiException noEncontrada(String mensaje) {
        return new ApiException(new ApiError("LISTA_ESPERA_NOT_FOUND", mensaje, 404));
    }
}
