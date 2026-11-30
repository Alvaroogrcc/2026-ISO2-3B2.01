package es.sescam.servidor.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.InformeClinicoRepository;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.RegistroRealizacionRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación del historial de pruebas diagnósticas (CU-03).
 * <p>
 * Resuelve el paciente de la sesión a partir de su DNI, filtra las solicitudes
 * realizadas o informadas, incorpora la fecha de realización registrada en CU-10
 * y el informe clínico de CU-09 cuando existe, y audita cada consulta. Los datos
 * se leen de los repositorios en cada petición, por lo que el historial refleja
 * las altas y modificaciones del sistema.
 * </p>
 */
public class HistorialPruebasServiceImpl implements HistorialPruebasService {

    private static final int LONGITUD_RESUMEN = 180;

    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final RegistroRealizacionRepository registroRealizacionRepository;
    private final InformeClinicoRepository informeClinicoRepository;
    private final PacienteRepository pacienteRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio del historial de pruebas con sus dependencias.
     *
     * @param solicitudPruebaRepository repositorio de solicitudes de prueba
     * @param registroRealizacionRepository repositorio de realizaciones
     * @param informeClinicoRepository repositorio de informes clínicos
     * @param pacienteRepository repositorio de pacientes
     * @param auditoria servicio de auditoría
     */
    public HistorialPruebasServiceImpl(SolicitudPruebaRepository solicitudPruebaRepository,
                                       RegistroRealizacionRepository registroRealizacionRepository,
                                       InformeClinicoRepository informeClinicoRepository,
                                       PacienteRepository pacienteRepository,
                                       Auditoria auditoria) {
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.registroRealizacionRepository = Objects.requireNonNull(registroRealizacionRepository,
                "registroRealizacionRepository");
        this.informeClinicoRepository = Objects.requireNonNull(informeClinicoRepository,
                "informeClinicoRepository");
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository, "pacienteRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public List<EntradaHistorialPrueba> listarMisPruebas(Usuario usuario) {
        Paciente paciente = exigirPaciente(usuario);
        List<EntradaHistorialPrueba> historial = new ArrayList<>();
        for (SolicitudPrueba solicitud : solicitudPruebaRepository.findByPacienteId(
                paciente.getId())) {
            if (esCompletada(solicitud)) {
                historial.add(convertir(solicitud, false));
            }
        }
        historial.sort(ordenDescendente());
        auditar(usuario, "historial/paciente/" + paciente.getId(), "LECTURA");
        return historial;
    }

    @Override
    public EntradaHistorialPrueba obtenerDetalle(Usuario usuario, Long solicitudId) {
        Paciente paciente = exigirPaciente(usuario);
        if (solicitudId == null) {
            throw new ValidacionIncorrecta("El identificador de la solicitud es obligatorio");
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la prueba en el historial"));
        if (solicitud.getPaciente() == null
                || !Objects.equals(solicitud.getPaciente().getId(), paciente.getId())) {
            throw new AccesoDenegado("No puede consultar el historial de otro paciente");
        }
        if (!esCompletada(solicitud)) {
            throw new EntidadNoEncontrada("No se ha encontrado la prueba en el historial");
        }
        auditar(usuario, "historial/prueba/" + solicitudId, "LECTURA_DETALLE");
        return convertir(solicitud, true);
    }

    private Paciente exigirPaciente(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.PACIENTE)) {
            throw new AccesoDenegado("Solo los pacientes pueden consultar su historial de pruebas");
        }
        return pacienteRepository.findByDni(usuario.getDni())
                .orElseThrow(() -> new AccesoDenegado(
                        "No se ha podido identificar al paciente de la sesión"));
    }

    private boolean esCompletada(SolicitudPrueba solicitud) {
        return solicitud.getEstado() == EstadoSolicitud.REALIZADA
                || solicitud.getEstado() == EstadoSolicitud.INFORMADA;
    }

    private EntradaHistorialPrueba convertir(SolicitudPrueba solicitud, boolean incluirContenido) {
        RegistroRealizacion registro = registroRealizacionRepository
                .findBySolicitudId(solicitud.getId())
                .orElse(null);
        InformeClinico informe = informeClinicoRepository
                .findBySolicitudId(solicitud.getId())
                .stream()
                .findFirst()
                .orElse(null);
        TipoPrueba tipoPrueba = solicitud.getTipoPrueba();
        return new EntradaHistorialPrueba(
                solicitud.getId(),
                registro == null ? null : registro.getCitaId(),
                tipoPrueba == null ? null : tipoPrueba.getId(),
                tipoPrueba == null ? null : tipoPrueba.getNombre(),
                tipoPrueba == null || tipoPrueba.getModalidad() == null
                        ? null : tipoPrueba.getModalidad().name(),
                solicitud.getFechaSolicitud(),
                registro == null ? null : registro.getFechaHoraRealizacion(),
                solicitud.getEstado(),
                informe == null ? null : informe.getId(),
                informe == null ? null : resumen(informe),
                incluirContenido && informe != null ? informe.getContenido() : null);
    }

    private String resumen(InformeClinico informe) {
        if (informe.getConclusion() != null && !informe.getConclusion().isBlank()) {
            return informe.getConclusion().trim();
        }
        return truncar(informe.getContenido());
    }

    private String truncar(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.length() <= LONGITUD_RESUMEN
                ? limpio
                : limpio.substring(0, LONGITUD_RESUMEN) + "...";
    }

    private Comparator<EntradaHistorialPrueba> ordenDescendente() {
        return Comparator
                .comparing(EntradaHistorialPrueba::getFechaRealizacion,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(EntradaHistorialPrueba::getFechaSolicitud,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(EntradaHistorialPrueba::getSolicitudId,
                        Comparator.nullsLast(Comparator.reverseOrder()));
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }
}
