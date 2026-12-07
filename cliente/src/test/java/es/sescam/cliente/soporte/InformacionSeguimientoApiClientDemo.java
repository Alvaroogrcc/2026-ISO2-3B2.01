package es.sescam.cliente.soporte;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import es.sescam.cliente.model.EstadoSeguimiento;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.service.api.InformacionSeguimientoApiClient;

/**
 * Implementación del contrato API de información de seguimiento (CU-05).
 * <p>
 * En esta iteración no se realizan llamadas HTTP reales: se aplican las
 * validaciones del contrato sobre los datos de demostración del paciente 101 y
 * se generan errores coherentes ({@code 400}, {@code 401}, {@code 403} o
 * {@code 404}). La sustitución por un cliente HTTP real se hará cuando exista el
 * borde REST del servidor.
 * </p>
 */
public class InformacionSeguimientoApiClientDemo implements InformacionSeguimientoApiClient {

    private static final long PACIENTE_DEMO = 101L;
    private static final String NO_ENCONTRADO = "No existe el seguimiento indicado";

    private final String baseUrl;
    private final List<InformacionSeguimientoDTO> seguimientos = new ArrayList<>();

    /**
     * Crea el cliente con la URL base de la API y sus datos de demostración.
     *
     * @param baseUrl URL base de la API
     */
    public InformacionSeguimientoApiClientDemo(String baseUrl) {
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
        seguimientos.add(crearDemo(1L, 1L, 1L, 1L, "Radiografía de tórax", 1,
                LocalDate.of(2026, 12, 10), EstadoSeguimiento.PENDIENTE,
                "No requiere preparación previa. Acuda con su documentación.",
                "No requiere preparación previa.", "Sin requisitos especiales"));
        seguimientos.add(crearDemo(2L, 1L, 2L, 2L, "TAC abdominal con contraste", 2,
                LocalDate.of(2027, 1, 15), EstadoSeguimiento.REPROGRAMADO,
                "Ayuno de 6 horas y analítica renal reciente. Comprobar función renal "
                        + "y alergias al contraste.",
                "Ayuno de 6 horas y analítica renal reciente.",
                "Comprobar función renal y alergias al contraste"));
        seguimientos.add(crearDemo(3L, 2L, 3L, 3L, "Resonancia magnética lumbar", 1,
                LocalDate.of(2026, 12, 24), EstadoSeguimiento.CANCELADO,
                "Retirar objetos metálicos y acudir sin maquillaje. Cribado de implantes "
                        + "metálicos.",
                "Retirar objetos metálicos y acudir sin maquillaje.",
                "Cribado de implantes metálicos"));
    }

    @Override
    public String getBaseUrl() {
        return baseUrl;
    }

    @Override
    public List<InformacionSeguimientoDTO> listarMisSeguimientos(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "Solo los pacientes pueden consultar sus seguimientos",
                RolSolicitante.PACIENTE);
        return copiarTodos();
    }

    @Override
    public List<InformacionSeguimientoDTO> listarRevisionesProgramadas(Solicitante solicitante) {
        validarSolicitante(solicitante);
        exigirRol(solicitante,
                "Solo los pacientes pueden consultar sus revisiones programadas",
                RolSolicitante.PACIENTE);
        List<InformacionSeguimientoDTO> revisiones = new ArrayList<>();
        for (InformacionSeguimientoDTO seguimiento : seguimientos) {
            if (seguimiento.getEstado() == EstadoSeguimiento.PENDIENTE
                    || seguimiento.getEstado() == EstadoSeguimiento.REPROGRAMADO) {
                revisiones.add(copiar(seguimiento));
            }
        }
        ordenar(revisiones);
        return revisiones;
    }

    @Override
    public InformacionSeguimientoDTO obtenerDetalle(Solicitante solicitante,
            Long seguimientoId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "No tiene permisos para consultar el detalle del seguimiento",
                RolSolicitante.PACIENTE, RolSolicitante.DOCTOR, RolSolicitante.ADMINISTRADOR);
        if (seguimientoId == null) {
            throw peticionInvalida("El identificador del seguimiento es obligatorio");
        }
        return copiar(buscar(seguimientoId));
    }

    @Override
    public List<InformacionSeguimientoDTO> listarPorPaciente(Solicitante solicitante,
            Long pacienteId) {
        validarSolicitante(solicitante);
        exigirRol(solicitante, "No tiene permisos para consultar los seguimientos del paciente",
                RolSolicitante.PACIENTE, RolSolicitante.DOCTOR, RolSolicitante.ADMINISTRADOR);
        if (pacienteId == null) {
            throw peticionInvalida("El identificador del paciente es obligatorio");
        }
        if (solicitante.getRol() == RolSolicitante.PACIENTE
                && !esPacienteDemo(pacienteId)) {
            throw new ApiException(new ApiError("FORBIDDEN",
                    "No puede consultar los seguimientos de otro paciente", 403));
        }
        List<InformacionSeguimientoDTO> resultado = new ArrayList<>();
        for (InformacionSeguimientoDTO seguimiento : seguimientos) {
            if (pacienteId.equals(seguimiento.getPacienteId())) {
                resultado.add(copiar(seguimiento));
            }
        }
        ordenar(resultado);
        return resultado;
    }

    private boolean esPacienteDemo(Long pacienteId) {
        return Long.valueOf(PACIENTE_DEMO).equals(pacienteId);
    }

    private InformacionSeguimientoDTO buscar(Long seguimientoId) {
        for (InformacionSeguimientoDTO seguimiento : seguimientos) {
            if (seguimientoId.equals(seguimiento.getSeguimientoId())) {
                return seguimiento;
            }
        }
        throw new ApiException(new ApiError("INFORMACION_SEGUIMIENTO_NO_ENCONTRADA",
                NO_ENCONTRADO, 404));
    }

    private void validarSolicitante(Solicitante solicitante) {
        if (solicitante == null || solicitante.getDni() == null
                || solicitante.getDni().isBlank()) {
            throw new ApiException(new ApiError("UNAUTHORIZED",
                    "Debe identificarse mediante un DNI válido", 401));
        }
    }

    private void exigirRol(Solicitante solicitante, String mensaje,
            RolSolicitante... roles) {
        for (RolSolicitante rol : roles) {
            if (solicitante.getRol() == rol) {
                return;
            }
        }
        throw new ApiException(new ApiError("FORBIDDEN", mensaje, 403));
    }

    private ApiException peticionInvalida(String mensaje) {
        return new ApiException(new ApiError("INFORMACION_SEGUIMIENTO_INVALID_REQUEST",
                mensaje, 400));
    }

    private List<InformacionSeguimientoDTO> copiarTodos() {
        List<InformacionSeguimientoDTO> resultado = new ArrayList<>();
        for (InformacionSeguimientoDTO seguimiento : seguimientos) {
            resultado.add(copiar(seguimiento));
        }
        ordenar(resultado);
        return resultado;
    }

    private void ordenar(List<InformacionSeguimientoDTO> lista) {
        lista.sort(Comparator
                .comparing(InformacionSeguimientoDTO::getFechaPrevista,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(InformacionSeguimientoDTO::getSeguimientoId,
                        Comparator.nullsLast(Comparator.naturalOrder())));
    }

    private InformacionSeguimientoDTO copiar(InformacionSeguimientoDTO origen) {
        InformacionSeguimientoDTO copia = new InformacionSeguimientoDTO();
        copia.setSeguimientoId(origen.getSeguimientoId());
        copia.setReglaId(origen.getReglaId());
        copia.setCitaId(origen.getCitaId());
        copia.setPacienteId(origen.getPacienteId());
        copia.setTipoPruebaId(origen.getTipoPruebaId());
        copia.setTipoPruebaNombre(origen.getTipoPruebaNombre());
        copia.setNumeroOrden(origen.getNumeroOrden());
        copia.setFechaPrevista(origen.getFechaPrevista());
        copia.setEstado(origen.getEstado());
        copia.setRecomendaciones(origen.getRecomendaciones());
        copia.setPreparacionPrevia(origen.getPreparacionPrevia());
        copia.setRequisitosSeguridad(origen.getRequisitosSeguridad());
        return copia;
    }

    private InformacionSeguimientoDTO crearDemo(Long seguimientoId, Long reglaId, Long citaId,
            Long tipoPruebaId, String tipoPruebaNombre, int numeroOrden, LocalDate fechaPrevista,
            EstadoSeguimiento estado, String recomendaciones, String preparacionPrevia,
            String requisitosSeguridad) {
        InformacionSeguimientoDTO seguimiento = new InformacionSeguimientoDTO();
        seguimiento.setSeguimientoId(seguimientoId);
        seguimiento.setReglaId(reglaId);
        seguimiento.setCitaId(citaId);
        seguimiento.setPacienteId(PACIENTE_DEMO);
        seguimiento.setTipoPruebaId(tipoPruebaId);
        seguimiento.setTipoPruebaNombre(tipoPruebaNombre);
        seguimiento.setNumeroOrden(numeroOrden);
        seguimiento.setFechaPrevista(fechaPrevista);
        seguimiento.setEstado(estado);
        seguimiento.setRecomendaciones(recomendaciones);
        seguimiento.setPreparacionPrevia(preparacionPrevia);
        seguimiento.setRequisitosSeguridad(requisitosSeguridad);
        return seguimiento;
    }
}
