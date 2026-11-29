package es.sescam.servidor.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoCita;
import es.sescam.servidor.model.Incidencia;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.IncidenciaRepository;
import es.sescam.servidor.repository.RegistroRealizacionRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio del CU-10.
 * <p>
 * Comprueba el rol del médico, valida la cita y la solicitud de prueba, documenta
 * las incidencias vinculándolas a la prueba y al paciente, actualiza el estado de
 * la cita a {@code REALIZADA} y audita todos los accesos a datos clínicos.
 * </p>
 */
public class RegistroRealizacionServiceImpl implements RegistroRealizacionService {

    private final RegistroRealizacionRepository registroRepository;
    private final IncidenciaRepository incidenciaRepository;
    private final CitaRepository citaRepository;
    private final SolicitudPruebaRepository solicitudRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio con sus dependencias inyectadas por constructor.
     *
     * @param registroRepository repositorio de registros de realización
     * @param incidenciaRepository repositorio de incidencias
     * @param citaRepository repositorio de citas
     * @param solicitudRepository repositorio de solicitudes de prueba
     * @param auditoria servicio de auditoría centralizada
     */
    public RegistroRealizacionServiceImpl(RegistroRealizacionRepository registroRepository,
                                          IncidenciaRepository incidenciaRepository,
                                          CitaRepository citaRepository,
                                          SolicitudPruebaRepository solicitudRepository,
                                          Auditoria auditoria) {
        this.registroRepository = Objects.requireNonNull(registroRepository, "registroRepository");
        this.incidenciaRepository = Objects.requireNonNull(incidenciaRepository, "incidenciaRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.solicitudRepository = Objects.requireNonNull(solicitudRepository, "solicitudRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public RegistroRealizacion registrar(Usuario usuario, RegistroRealizacion realizacion) {
        exigirMedico(usuario);
        validarRealizacion(realizacion);
        Long citaId = realizacion.getCitaId();
        Long solicitudId = realizacion.getSolicitudId();
        Cita cita = obtenerCita(usuario, citaId);
        SolicitudPrueba solicitud = obtenerSolicitud(usuario, solicitudId);
        Long pacienteId = resolverPaciente(cita, solicitud);
        validarEstado(cita);
        Instant fechaHora = Instant.now();
        List<Incidencia> incidencias = prepararIncidencias(
                realizacion.getIncidencias(), citaId, solicitudId, pacienteId, fechaHora);
        guardarIncidencias(usuario, incidencias);
        cita.setEstado(EstadoCita.REALIZADA.name());
        citaRepository.save(cita);
        auditar(usuario, "cita/" + citaId, "REALIZACION");
        completarRegistro(realizacion, pacienteId, fechaHora, incidencias);
        RegistroRealizacion guardado = registroRepository.save(realizacion);
        auditar(usuario, "registroRealizacion/" + guardado.getId(), "ALTA");
        return guardado;
    }

    @Override
    public Optional<RegistroRealizacion> obtenerPorCita(Usuario usuario, Long citaId) {
        exigirMedico(usuario);
        exigirIdentificador(citaId, "El identificador de la cita es obligatorio");
        auditar(usuario, "registroRealizacion/cita/" + citaId, "LECTURA");
        return registroRepository.findByCitaId(citaId);
    }

    @Override
    public List<Incidencia> listarIncidenciasPorSolicitud(Usuario usuario, Long solicitudId) {
        exigirMedico(usuario);
        exigirIdentificador(solicitudId, "El identificador de la solicitud es obligatorio");
        auditar(usuario, "incidencia/solicitud/" + solicitudId, "LECTURA");
        return incidenciaRepository.findBySolicitudId(solicitudId);
    }

    @Override
    public List<Incidencia> listarIncidenciasPorPaciente(Usuario usuario, Long pacienteId) {
        exigirMedico(usuario);
        exigirIdentificador(pacienteId, "El identificador del paciente es obligatorio");
        auditar(usuario, "incidencia/paciente/" + pacienteId, "LECTURA");
        return incidenciaRepository.findByPacienteId(pacienteId);
    }

    private Cita obtenerCita(Usuario usuario, Long citaId) {
        auditar(usuario, "cita/" + citaId, "LECTURA");
        return citaRepository.findById(citaId)
                .orElseThrow(() -> new EntidadNoEncontrada("No se ha encontrado la cita indicada"));
    }

    private SolicitudPrueba obtenerSolicitud(Usuario usuario, Long solicitudId) {
        auditar(usuario, "solicitudPrueba/" + solicitudId, "LECTURA");
        return solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No se ha encontrado la solicitud de prueba indicada"));
    }

    private Long resolverPaciente(Cita cita, SolicitudPrueba solicitud) {
        if (cita.getPaciente() == null || cita.getPaciente().getId() == null
                || solicitud.getPaciente() == null || solicitud.getPaciente().getId() == null) {
            throw new EntidadNoEncontrada("No se ha encontrado el paciente de la cita o de la solicitud");
        }
        Long pacienteCita = cita.getPaciente().getId();
        if (!Objects.equals(pacienteCita, solicitud.getPaciente().getId())) {
            throw new ValidacionIncorrecta(
                    "La solicitud indicada no corresponde al paciente de la cita");
        }
        return pacienteCita;
    }

    private void validarEstado(Cita cita) {
        if (!EstadoCita.CONFIRMADA.name().equals(cita.getEstado())) {
            throw new ValidacionIncorrecta(
                    "Solo se puede registrar la realización de una cita confirmada");
        }
    }

    private List<Incidencia> prepararIncidencias(List<Incidencia> datos, Long citaId,
            Long solicitudId, Long pacienteId, Instant fechaHora) {
        List<Incidencia> incidencias = new ArrayList<>();
        if (datos == null || datos.isEmpty()) {
            return incidencias;
        }
        for (Incidencia incidencia : datos) {
            if (incidencia == null || esBlanco(incidencia.getDescripcion())) {
                throw new ValidacionIncorrecta("La descripción de la incidencia es obligatoria");
            }
        }
        for (Incidencia incidencia : datos) {
            incidencias.add(new Incidencia(null, citaId, solicitudId, pacienteId,
                    incidencia.getDescripcion().trim(), fechaHora));
        }
        return incidencias;
    }

    private void guardarIncidencias(Usuario usuario, List<Incidencia> incidencias) {
        for (Incidencia incidencia : incidencias) {
            Incidencia guardada = incidenciaRepository.save(incidencia);
            auditar(usuario, "incidencia/" + guardada.getId(), "ALTA");
        }
    }

    private void completarRegistro(RegistroRealizacion realizacion, Long pacienteId,
            Instant fechaHora, List<Incidencia> incidencias) {
        realizacion.setPacienteId(pacienteId);
        realizacion.setEstadoCita(EstadoCita.REALIZADA.name());
        realizacion.setFechaHoraRealizacion(fechaHora);
        realizacion.setIncidencias(incidencias);
    }

    private void exigirMedico(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.MEDICO)) {
            throw new AccesoDenegado("Solo los médicos pueden registrar la realización de pruebas");
        }
    }

    private void validarRealizacion(RegistroRealizacion realizacion) {
        if (realizacion == null) {
            throw new ValidacionIncorrecta("Los datos de la realización son obligatorios");
        }
        exigirIdentificador(realizacion.getCitaId(), "El identificador de la cita es obligatorio");
        exigirIdentificador(realizacion.getSolicitudId(),
                "El identificador de la solicitud de prueba es obligatorio");
    }

    private void exigirIdentificador(Long id, String mensaje) {
        if (id == null) {
            throw new ValidacionIncorrecta(mensaje);
        }
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }

    private boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }
}
