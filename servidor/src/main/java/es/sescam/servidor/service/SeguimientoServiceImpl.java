package es.sescam.servidor.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadoReglaSeguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.ReglaSeguimientoRepository;
import es.sescam.servidor.repository.SeguimientoRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de seguimientos periódicos (CU-07).
 */
public class SeguimientoServiceImpl implements SeguimientoService {

    private static final String CITA_PENDIENTE = "PENDIENTE";
    private static final String CITA_CANCELADA = "CANCELADA";
    private static final String RECURSO = "SEGUIMIENTO";

    private final ReglaSeguimientoRepository reglaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final SolicitudPruebaRepository solicitudRepository;
    private final CitaRepository citaRepository;
    private final Auditoria auditoria;

    public SeguimientoServiceImpl(ReglaSeguimientoRepository reglaRepository,
            SeguimientoRepository seguimientoRepository,
            SolicitudPruebaRepository solicitudRepository,
            CitaRepository citaRepository,
            Auditoria auditoria) {
        this.reglaRepository = Objects.requireNonNull(reglaRepository, "reglaRepository");
        this.seguimientoRepository = Objects.requireNonNull(seguimientoRepository, "seguimientoRepository");
        this.solicitudRepository = Objects.requireNonNull(solicitudRepository, "solicitudRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public ReglaSeguimiento programar(Usuario medico, Long solicitudId, Periodicidad periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio) {
        exigirAlgunRol(medico, "Solo los médicos pueden programar seguimientos", Rol.MEDICO);
        validarParametros(solicitudId, periodicidad, numeroSeguimientos, fechaInicio);

        SolicitudPrueba solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new EntidadNoEncontrada("No existe la solicitud de prueba"));
        validarTipoPrueba(solicitud.getTipoPrueba());
        validarPaciente(solicitud);
        validarDoctor(solicitud);

        Instant ahora = Instant.now();
        ReglaSeguimiento regla = new ReglaSeguimiento(null, solicitudId, solicitud.getPaciente().getId(),
                solicitud.getDoctor().getId(), solicitud.getTipoPrueba().getId(), periodicidad,
                numeroSeguimientos, fechaInicio, EstadoReglaSeguimiento.ACTIVA, medico.getId(), ahora);
        regla = reglaRepository.save(regla);

        generarSeguimientos(regla, solicitud, ahora);
        registrarAcceso(medico, "programar");
        auditoria.registrarEvento("REGLA_SEGUIMIENTO", descripcionRegla(regla), ahora);
        return regla;
    }

    @Override
    public List<Seguimiento> listarPorPaciente(Usuario solicitante, Long pacienteId) {
        verificarConsulta(solicitante, "listarPorPaciente");
        validarPacienteId(pacienteId);
        registrarAcceso(solicitante, "listarPorPaciente");
        return seguimientoRepository.findByPacienteId(pacienteId);
    }

    @Override
    public List<ReglaSeguimiento> listarReglasPorPaciente(Usuario solicitante, Long pacienteId) {
        verificarConsulta(solicitante, "listarReglasPorPaciente");
        validarPacienteId(pacienteId);
        registrarAcceso(solicitante, "listarReglasPorPaciente");
        return reglaRepository.findByPacienteId(pacienteId);
    }

    @Override
    public Seguimiento cancelar(Usuario usuario, Long seguimientoId) {
        verificarGestion(usuario, "cancelar");
        Seguimiento seguimiento = buscarSeguimiento(seguimientoId);
        if (seguimiento.getEstado() == EstadoSeguimiento.CANCELADO) {
            throw new ValidacionIncorrecta("El seguimiento ya está cancelado");
        }

        LocalDate fecha = seguimiento.getFechaPrevista();
        cancelarCita(seguimiento.getCitaId(), fecha, usuario);
        seguimiento.setEstado(EstadoSeguimiento.CANCELADO);
        seguimientoRepository.save(seguimiento);
        registrarAcceso(usuario, "cancelar");
        auditoria.registrarEvento("SEGUIMIENTO_CANCELADO", descripcionSeguimiento(seguimiento), Instant.now());
        return seguimiento;
    }

    @Override
    public Seguimiento reprogramar(Usuario usuario, Long seguimientoId, LocalDate nuevaFecha) {
        verificarGestion(usuario, "reprogramar");
        if (nuevaFecha == null) {
            throw new ValidacionIncorrecta("La nueva fecha es obligatoria");
        }
        Seguimiento seguimiento = buscarSeguimiento(seguimientoId);
        if (seguimiento.getEstado() == EstadoSeguimiento.REPROGRAMADO) {
            throw new ValidacionIncorrecta("El seguimiento ya está reprogramado");
        }

        LocalDate fechaAnterior = seguimiento.getFechaPrevista();
        seguimiento.setFechaPrevista(nuevaFecha);
        seguimiento.setEstado(EstadoSeguimiento.REPROGRAMADO);
        seguimientoRepository.save(seguimiento);
        registrarAcceso(usuario, "reprogramar");
        auditoria.registrarEvento("SEGUIMIENTO_REPROGRAMADO",
                descripcionSeguimiento(seguimiento) + "; fecha anterior=" + fechaAnterior, Instant.now());
        return seguimiento;
    }

    private void verificarConsulta(Usuario usuario, String accion) {
        exigirAlgunRol(usuario, "No tiene permisos para " + accion + " seguimientos",
                Rol.PACIENTE, Rol.MEDICO, Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
    }

    private void verificarGestion(Usuario usuario, String accion) {
        exigirAlgunRol(usuario, "No tiene permisos para " + accion + " seguimientos",
                Rol.MEDICO, Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
    }

    private void exigirAlgunRol(Usuario usuario, String mensaje, Rol... roles) {
        if (usuario == null) {
            throw new AccesoDenegado(mensaje);
        }
        for (Rol rol : roles) {
            if (usuario.tieneRol(rol)) {
                return;
            }
        }
        throw new AccesoDenegado(mensaje);
    }

    private void validarParametros(Long solicitudId, Periodicidad periodicidad,
            int numeroSeguimientos, LocalDate fechaInicio) {
        if (solicitudId == null || periodicidad == null || fechaInicio == null || numeroSeguimientos <= 0) {
            throw new ValidacionIncorrecta("Los parámetros del seguimiento no son válidos");
        }
    }

    private void validarTipoPrueba(TipoPrueba tipoPrueba) {
        if (tipoPrueba == null || tipoPrueba.getId() == null) {
            throw new EntidadNoEncontrada("No existe el tipo de prueba de la solicitud");
        }
    }

    private void validarPaciente(SolicitudPrueba solicitud) {
        if (solicitud.getPaciente() == null || solicitud.getPaciente().getId() == null) {
            throw new EntidadNoEncontrada("No existe el paciente de la solicitud");
        }
    }

    private void validarDoctor(SolicitudPrueba solicitud) {
        if (solicitud.getDoctor() == null || solicitud.getDoctor().getId() == null) {
            throw new EntidadNoEncontrada("No existe el médico de la solicitud");
        }
    }

    private void validarPacienteId(Long pacienteId) {
        if (pacienteId == null) {
            throw new ValidacionIncorrecta("El identificador del paciente es obligatorio");
        }
    }

    private Seguimiento buscarSeguimiento(Long seguimientoId) {
        if (seguimientoId == null) {
            throw new ValidacionIncorrecta("El identificador del seguimiento es obligatorio");
        }
        return seguimientoRepository.findById(seguimientoId)
                .orElseThrow(() -> new EntidadNoEncontrada("No existe el seguimiento"));
    }

    private void generarSeguimientos(ReglaSeguimiento regla, SolicitudPrueba solicitud, Instant ahora) {
        for (int orden = 1; orden <= regla.getNumeroSeguimientos(); orden++) {
            LocalDate fecha = regla.getFechaInicio().plusDays((long) (orden - 1) * regla.getPeriodicidad().getDias());
            Cita cita = new Cita();
            cita.setFecha(fecha);
            cita.setPaciente(solicitud.getPaciente());
            cita.setDoctor(solicitud.getDoctor());
            cita.setEstado(CITA_PENDIENTE);
            cita = citaRepository.save(cita);

            Seguimiento seguimiento = new Seguimiento(null, regla.getId(), cita.getId(),
                    solicitud.getPaciente().getId(), orden, fecha, EstadoSeguimiento.PENDIENTE);
            seguimientoRepository.save(seguimiento);
        }
        auditoria.registrarEvento("CITAS_SEGUIMIENTO_GENERADAS",
                "regla=" + regla.getId() + "; numero=" + regla.getNumeroSeguimientos(), ahora);
    }

    private void cancelarCita(Long citaId, LocalDate fecha, Usuario usuario) {
        if (citaId == null) {
            return;
        }
        Cita cita = citaRepository.findById(citaId).orElse(null);
        if (cita == null) {
            return;
        }
        if (CITA_CANCELADA.equals(cita.getEstado())) {
            return;
        }
        cita.setEstado(CITA_CANCELADA);
        citaRepository.save(cita);
        auditoria.registrarEvento("CITA_SEGUIMIENTO_CANCELADA",
                "cita=" + citaId + "; fecha=" + fecha + "; usuario=" + usuario.getId(), Instant.now());
    }

    private void registrarAcceso(Usuario usuario, String accion) {
        auditoria.registrarAcceso(usuario.getId(), RECURSO, accion, Instant.now());
    }

    private String descripcionRegla(ReglaSeguimiento regla) {
        return "regla=" + regla.getId() + "; solicitud=" + regla.getSolicitudId()
                + "; paciente=" + regla.getPacienteId() + "; periodicidad=" + regla.getPeriodicidad()
                + "; numero=" + regla.getNumeroSeguimientos() + "; usuario=" + regla.getUsuarioCreador();
    }

    private String descripcionSeguimiento(Seguimiento seguimiento) {
        return "seguimiento=" + seguimiento.getId() + "; regla=" + seguimiento.getReglaId()
                + "; paciente=" + seguimiento.getPacienteId() + "; fecha=" + seguimiento.getFechaPrevista();
    }
}
