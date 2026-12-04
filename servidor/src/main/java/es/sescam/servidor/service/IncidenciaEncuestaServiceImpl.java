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
import es.sescam.servidor.model.EncuestaSatisfaccion;
import es.sescam.servidor.model.EstadoIncidencia;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.IncidenciaPaciente;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.EncuestaSatisfaccionRepository;
import es.sescam.servidor.repository.IncidenciaPacienteRepository;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de incidencias y encuestas de
 * satisfacción (CU-04).
 */
public class IncidenciaEncuestaServiceImpl implements IncidenciaEncuestaService {

    private static final int PUNTUACION_MINIMA = 1;
    private static final int PUNTUACION_MAXIMA = 5;

    private final IncidenciaPacienteRepository incidenciaRepository;
    private final EncuestaSatisfaccionRepository encuestaRepository;
    private final PacienteRepository pacienteRepository;
    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio con sus dependencias.
     *
     * @param incidenciaRepository repositorio de incidencias de pacientes
     * @param encuestaRepository repositorio de encuestas de satisfacción
     * @param pacienteRepository repositorio de pacientes
     * @param solicitudPruebaRepository repositorio de solicitudes de prueba
     * @param auditoria servicio de auditoría
     */
    public IncidenciaEncuestaServiceImpl(IncidenciaPacienteRepository incidenciaRepository,
                                         EncuestaSatisfaccionRepository encuestaRepository,
                                         PacienteRepository pacienteRepository,
                                         SolicitudPruebaRepository solicitudPruebaRepository,
                                         Auditoria auditoria) {
        this.incidenciaRepository = Objects.requireNonNull(incidenciaRepository,
                "incidenciaRepository");
        this.encuestaRepository = Objects.requireNonNull(encuestaRepository, "encuestaRepository");
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository, "pacienteRepository");
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public IncidenciaPaciente registrarIncidencia(Usuario usuario, IncidenciaPaciente incidencia) {
        Paciente paciente = exigirPaciente(usuario);
        validarIncidencia(incidencia);
        validarSolicitudSiExiste(incidencia.getSolicitudId(), paciente.getId());

        IncidenciaPaciente nueva = new IncidenciaPaciente();
        nueva.setPacienteId(paciente.getId());
        nueva.setSolicitudId(incidencia.getSolicitudId());
        nueva.setCategoria(incidencia.getCategoria().trim());
        nueva.setDescripcion(incidencia.getDescripcion().trim());
        nueva.setEstado(EstadoIncidencia.ABIERTA);
        nueva.setFechaRegistro(Instant.now());

        IncidenciaPaciente guardada = incidenciaRepository.save(nueva);
        auditar(usuario, "incidenciaPaciente/" + guardada.getId(), "ALTA");
        return guardada;
    }

    @Override
    public IncidenciaPaciente obtenerIncidencia(Usuario usuario, Long incidenciaId) {
        if (incidenciaId == null) {
            throw new ValidacionIncorrecta("El identificador de la incidencia es obligatorio");
        }
        IncidenciaPaciente incidencia = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la incidencia indicada"));
        if (esAdministracion(usuario)) {
            auditar(usuario, "incidenciaPaciente/" + incidenciaId, "LECTURA");
            return incidencia;
        }
        Paciente paciente = exigirPaciente(usuario);
        if (!Objects.equals(paciente.getId(), incidencia.getPacienteId())) {
            throw new AccesoDenegado("No puede consultar una incidencia de otro paciente");
        }
        auditar(usuario, "incidenciaPaciente/" + incidenciaId, "LECTURA");
        return incidencia;
    }

    @Override
    public List<IncidenciaPaciente> listarIncidencias(Usuario usuario) {
        exigirAdministracion(usuario);
        List<IncidenciaPaciente> incidencias = new ArrayList<>(incidenciaRepository.findAll());
        incidencias.sort(Comparator.comparing(IncidenciaPaciente::getFechaRegistro,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(IncidenciaPaciente::getId, Comparator.nullsLast(Comparator.reverseOrder())));
        auditar(usuario, "incidenciaPaciente", "LECTURA");
        return incidencias;
    }

    @Override
    public IncidenciaPaciente cambiarEstadoIncidencia(Usuario usuario, Long incidenciaId,
                                                      EstadoIncidencia nuevoEstado) {
        exigirAdministracion(usuario);
        if (incidenciaId == null) {
            throw new ValidacionIncorrecta("El identificador de la incidencia es obligatorio");
        }
        if (nuevoEstado == null) {
            throw new ValidacionIncorrecta("El estado de la incidencia es obligatorio");
        }
        IncidenciaPaciente incidencia = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la incidencia indicada"));
        incidencia.setEstado(nuevoEstado);
        IncidenciaPaciente guardada = incidenciaRepository.save(incidencia);
        auditar(usuario, "incidenciaPaciente/" + incidenciaId, "MODIFICACION");
        return guardada;
    }

    @Override
    public EncuestaSatisfaccion responderEncuesta(Usuario usuario, EncuestaSatisfaccion encuesta) {
        Paciente paciente = exigirPaciente(usuario);
        validarEncuesta(encuesta);
        SolicitudPrueba solicitud = obtenerSolicitudRealizada(encuesta.getSolicitudId(), paciente.getId());
        if (encuestaRepository.findBySolicitudId(solicitud.getId()).isPresent()) {
            throw new ValidacionIncorrecta("Ya existe una encuesta registrada para esta prueba");
        }

        EncuestaSatisfaccion nueva = new EncuestaSatisfaccion();
        nueva.setPacienteId(paciente.getId());
        nueva.setSolicitudId(solicitud.getId());
        nueva.setPuntuacion(encuesta.getPuntuacion());
        nueva.setComentario(limpiarOpcional(encuesta.getComentario()));
        nueva.setFechaRespuesta(Instant.now());

        EncuestaSatisfaccion guardada = encuestaRepository.save(nueva);
        auditar(usuario, "encuestaSatisfaccion/" + guardada.getId(), "ALTA");
        return guardada;
    }

    private void validarIncidencia(IncidenciaPaciente incidencia) {
        if (incidencia == null) {
            throw new ValidacionIncorrecta("Los datos de la incidencia son obligatorios");
        }
        if (esBlanco(incidencia.getCategoria())) {
            throw new ValidacionIncorrecta("La categoría de la incidencia es obligatoria");
        }
        if (esBlanco(incidencia.getDescripcion())) {
            throw new ValidacionIncorrecta("La descripción de la incidencia es obligatoria");
        }
    }

    private void validarEncuesta(EncuestaSatisfaccion encuesta) {
        if (encuesta == null) {
            throw new ValidacionIncorrecta("Los datos de la encuesta son obligatorios");
        }
        if (encuesta.getSolicitudId() == null) {
            throw new ValidacionIncorrecta("El identificador de la prueba es obligatorio");
        }
        if (encuesta.getPuntuacion() < PUNTUACION_MINIMA || encuesta.getPuntuacion() > PUNTUACION_MAXIMA) {
            throw new ValidacionIncorrecta("La puntuación debe estar entre 1 y 5");
        }
    }

    private void validarSolicitudSiExiste(Long solicitudId, Long pacienteId) {
        if (solicitudId == null) {
            return;
        }
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la prueba indicada"));
        if (solicitud.getPaciente() == null || !Objects.equals(solicitud.getPaciente().getId(), pacienteId)) {
            throw new AccesoDenegado("No puede registrar una incidencia sobre una prueba de otro paciente");
        }
    }

    private SolicitudPrueba obtenerSolicitudRealizada(Long solicitudId, Long pacienteId) {
        SolicitudPrueba solicitud = solicitudPruebaRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la prueba indicada"));
        if (solicitud.getPaciente() == null || !Objects.equals(solicitud.getPaciente().getId(), pacienteId)) {
            throw new AccesoDenegado("No puede responder una encuesta de una prueba de otro paciente");
        }
        if (solicitud.getEstado() != EstadoSolicitud.REALIZADA
                && solicitud.getEstado() != EstadoSolicitud.INFORMADA) {
            throw new ValidacionIncorrecta("Solo se puede valorar una prueba ya realizada");
        }
        return solicitud;
    }

    private Paciente exigirPaciente(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.PACIENTE)) {
            throw new AccesoDenegado("Solo los pacientes pueden realizar esta operación");
        }
        return pacienteRepository.findByDni(usuario.getDni())
                .orElseThrow(() -> new AccesoDenegado("No se ha podido identificar al paciente de la sesión"));
    }

    private void exigirAdministracion(Usuario usuario) {
        if (!esAdministracion(usuario)) {
            throw new AccesoDenegado("No tiene permisos para gestionar incidencias");
        }
    }

    private boolean esAdministracion(Usuario usuario) {
        return usuario != null
                && (usuario.tieneRol(Rol.ADMINISTRATIVO)
                || usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA));
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }

    private String limpiarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }
}
