package es.sescam.cliente.soporte;


import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

import es.sescam.cliente.model.PeriodicidadDTO;
import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.SeguimientoApiClient;

/**
 * Implementación de contrato del cliente de seguimientos (CU-07).
 * <p>
 * No realiza llamadas HTTP reales: aplica las validaciones del contrato, mantiene
 * los seguimientos en memoria de demostración y devuelve errores coherentes
 * ({@code 400}, {@code 401} o {@code 403}) hasta que exista el borde REST.
 * </p>
 */
public class SeguimientoApiClientDemo implements SeguimientoApiClient {

    private final String baseUrl;
    private final List<ReglaSeguimientoDTO> reglas =
            Collections.synchronizedList(new ArrayList<>());
    private final List<SeguimientoDTO> seguimientos =
            Collections.synchronizedList(new ArrayList<>());
    private final AtomicLong secuenciaReglas = new AtomicLong(0);
    private final AtomicLong secuenciaSeguimientos = new AtomicLong(0);

    public SeguimientoApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public ReglaSeguimientoDTO programar(Solicitante solicitante, Long solicitudId,
            PeriodicidadDTO periodicidad, int numeroSeguimientos, LocalDate fechaInicio) {
        validarSolicitante(solicitante);
        exigirDoctor(solicitante);
        validarParametros(solicitudId, periodicidad, numeroSeguimientos, fechaInicio);

        ReglaSeguimientoDTO regla = new ReglaSeguimientoDTO();
        regla.setId(secuenciaReglas.incrementAndGet());
        regla.setSolicitudId(solicitudId);
        regla.setPacienteId(solicitudId);
        regla.setDoctorId(solicitudId);
        regla.setTipoPruebaId(solicitudId);
        regla.setPeriodicidad(periodicidad);
        regla.setNumeroSeguimientos(numeroSeguimientos);
        regla.setFechaInicio(fechaInicio);
        regla.setEstado("ACTIVA");
        regla.setUsuarioCreador(solicitante.getDni());
        regla.setFechaCreacion(Instant.now());
        reglas.add(regla);

        generarSeguimientos(regla, periodicidad, fechaInicio);
        return copiarRegla(regla);
    }

    @Override
    public List<SeguimientoDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId) {
        validarSolicitante(solicitante);
        exigirConsulta(solicitante);
        validarId(pacienteId, "El identificador del paciente es obligatorio");
        List<SeguimientoDTO> resultado = new ArrayList<>();
        synchronized (seguimientos) {
            for (SeguimientoDTO seguimiento : seguimientos) {
                if (pacienteId.equals(seguimiento.getPacienteId())) {
                    resultado.add(copiarSeguimiento(seguimiento));
                }
            }
        }
        return resultado;
    }

    @Override
    public List<ReglaSeguimientoDTO> listarReglasPorPaciente(Solicitante solicitante, Long pacienteId) {
        validarSolicitante(solicitante);
        exigirConsulta(solicitante);
        validarId(pacienteId, "El identificador del paciente es obligatorio");
        List<ReglaSeguimientoDTO> resultado = new ArrayList<>();
        synchronized (reglas) {
            for (ReglaSeguimientoDTO regla : reglas) {
                if (pacienteId.equals(regla.getPacienteId())) {
                    resultado.add(copiarRegla(regla));
                }
            }
        }
        return resultado;
    }

    @Override
    public SeguimientoDTO cancelar(Solicitante solicitante, Long seguimientoId) {
        validarSolicitante(solicitante);
        exigirGestion(solicitante);
        SeguimientoDTO seguimiento = buscarSeguimiento(seguimientoId);
        if ("CANCELADO".equals(seguimiento.getEstado())) {
            throw new ApiException(new ApiError("SEGUIMIENTO_YA_CANCELADO",
                    "El seguimiento ya está cancelado", 400));
        }
        seguimiento.setEstado("CANCELADO");
        return copiarSeguimiento(seguimiento);
    }

    @Override
    public SeguimientoDTO reprogramar(Solicitante solicitante, Long seguimientoId, LocalDate nuevaFecha) {
        validarSolicitante(solicitante);
        exigirGestion(solicitante);
        if (nuevaFecha == null) {
            throw new ApiException(new ApiError("SEGUIMIENTO_FECHA_INVALIDA",
                    "La nueva fecha es obligatoria", 400));
        }
        SeguimientoDTO seguimiento = buscarSeguimiento(seguimientoId);
        if ("REPROGRAMADO".equals(seguimiento.getEstado())) {
            throw new ApiException(new ApiError("SEGUIMIENTO_YA_REPROGRAMADO",
                    "El seguimiento ya está reprogramado", 400));
        }
        seguimiento.setFechaPrevista(nuevaFecha);
        seguimiento.setEstado("REPROGRAMADO");
        return copiarSeguimiento(seguimiento);
    }

    private void generarSeguimientos(ReglaSeguimientoDTO regla, PeriodicidadDTO periodicidad,
            LocalDate fechaInicio) {
        for (int orden = 1; orden <= regla.getNumeroSeguimientos(); orden++) {
            SeguimientoDTO seguimiento = new SeguimientoDTO();
            seguimiento.setId(secuenciaSeguimientos.incrementAndGet());
            seguimiento.setReglaId(regla.getId());
            seguimiento.setCitaId(seguimiento.getId());
            seguimiento.setPacienteId(regla.getPacienteId());
            seguimiento.setNumeroOrden(orden);
            seguimiento.setFechaPrevista(fechaInicio.plusDays(
                    (long) (orden - 1) * periodicidad.getDias()));
            seguimiento.setEstado("PENDIENTE");
            seguimientos.add(seguimiento);
        }
    }

    private SeguimientoDTO buscarSeguimiento(Long seguimientoId) {
        validarId(seguimientoId, "El identificador del seguimiento es obligatorio");
        synchronized (seguimientos) {
            for (SeguimientoDTO seguimiento : seguimientos) {
                if (seguimientoId.equals(seguimiento.getId())) {
                    return seguimiento;
                }
            }
        }
        throw new ApiException(new ApiError("SEGUIMIENTO_NO_ENCONTRADO",
                "No existe el seguimiento indicado", 404));
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private void exigirDoctor(Solicitante solicitante) {
        if (solicitante.getRol() != RolSolicitante.DOCTOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo los médicos pueden programar seguimientos", 403));
        }
    }

    private void exigirConsulta(Solicitante solicitante) {
        if (solicitante.getRol() == null) {
            throw new ApiException(new ApiError("FORBIDDEN", "Rol no autorizado", 403));
        }
    }

    private void exigirGestion(Solicitante solicitante) {
        if (solicitante.getRol() != RolSolicitante.DOCTOR
                && solicitante.getRol() != RolSolicitante.ADMINISTRADOR) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "Solo médicos y administradores pueden gestionar seguimientos", 403));
        }
    }

    private void validarParametros(Long solicitudId, PeriodicidadDTO periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio) {
        validarId(solicitudId, "El identificador de la solicitud es obligatorio");
        if (periodicidad == null || fechaInicio == null || numeroSeguimientos <= 0) {
            throw new ApiException(new ApiError("SEGUIMIENTO_INVALID_REQUEST",
                    "Los parámetros del seguimiento no son válidos", 400));
        }
    }

    private void validarId(Long id, String mensaje) {
        if (id == null) {
            throw new ApiException(new ApiError("SOLICITUD_INVALID_REQUEST", mensaje, 400));
        }
    }

    private ReglaSeguimientoDTO copiarRegla(ReglaSeguimientoDTO origen) {
        ReglaSeguimientoDTO copia = new ReglaSeguimientoDTO();
        copia.setId(origen.getId());
        copia.setSolicitudId(origen.getSolicitudId());
        copia.setPacienteId(origen.getPacienteId());
        copia.setDoctorId(origen.getDoctorId());
        copia.setTipoPruebaId(origen.getTipoPruebaId());
        copia.setPeriodicidad(origen.getPeriodicidad());
        copia.setNumeroSeguimientos(origen.getNumeroSeguimientos());
        copia.setFechaInicio(origen.getFechaInicio());
        copia.setEstado(origen.getEstado());
        copia.setUsuarioCreador(origen.getUsuarioCreador());
        copia.setFechaCreacion(origen.getFechaCreacion());
        return copia;
    }

    private SeguimientoDTO copiarSeguimiento(SeguimientoDTO origen) {
        SeguimientoDTO copia = new SeguimientoDTO();
        copia.setId(origen.getId());
        copia.setReglaId(origen.getReglaId());
        copia.setCitaId(origen.getCitaId());
        copia.setPacienteId(origen.getPacienteId());
        copia.setNumeroOrden(origen.getNumeroOrden());
        copia.setFechaPrevista(origen.getFechaPrevista());
        copia.setEstado(origen.getEstado());
        return copia;
    }
}
