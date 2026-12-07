package es.sescam.servidor.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.AdherenciaSeguimientoMedico;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.model.UsoRecursoMedico;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.DoctorRepository;
import es.sescam.servidor.repository.RegistroRealizacionRepository;
import es.sescam.servidor.repository.SeguimientoRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de estadísticas personales del médico (CU-11).
 */
public class EstadisticaMedicoServiceImpl implements EstadisticaMedicoService {

    private static final ZoneId ZONA = ZoneId.of("Europe/Madrid");

    private final DoctorRepository doctorRepository;
    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final CitaRepository citaRepository;
    private final RegistroRealizacionRepository registroRealizacionRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final Auditoria auditoria;

    public EstadisticaMedicoServiceImpl(DoctorRepository doctorRepository,
                                        SolicitudPruebaRepository solicitudPruebaRepository,
                                        CitaRepository citaRepository,
                                        RegistroRealizacionRepository registroRealizacionRepository,
                                        SeguimientoRepository seguimientoRepository,
                                        Auditoria auditoria) {
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "doctorRepository");
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.registroRealizacionRepository = Objects.requireNonNull(registroRealizacionRepository,
                "registroRealizacionRepository");
        this.seguimientoRepository = Objects.requireNonNull(seguimientoRepository,
                "seguimientoRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public EstadisticasMedico obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta) {
        Doctor doctor = exigirDoctor(usuario);
        validarPeriodo(desde, hasta);

        List<SolicitudPrueba> solicitudes = solicitudesDelDoctor(doctor.getId(), desde, hasta);
        List<UsoRecursoMedico> usoRecursos = calcularUsoRecursos(solicitudes);
        List<Seguimiento> seguimientos = seguimientosDelDoctor(doctor.getId(), desde, hasta);
        List<AdherenciaSeguimientoMedico> adherencia = calcularAdherencia(seguimientos);

        long totalSolicitudes = solicitudes.size();
        long solicitudesConEspera = 0;
        long sumaDiasEspera = 0;
        for (SolicitudPrueba solicitud : solicitudes) {
            Long dias = diasEspera(solicitud);
            if (dias != null) {
                solicitudesConEspera++;
                sumaDiasEspera += dias;
            }
        }
        double mediaEspera = solicitudesConEspera == 0 ? 0d
                : (double) sumaDiasEspera / (double) solicitudesConEspera;

        long totalSeguimientos = seguimientos.size();
        long adheridos = 0;
        for (Seguimiento seguimiento : seguimientos) {
            if (seguimiento.getEstado() == EstadoSeguimiento.PENDIENTE
                    || seguimiento.getEstado() == EstadoSeguimiento.REPROGRAMADO) {
                adheridos++;
            }
        }
        double porcentaje = totalSeguimientos == 0 ? 0d
                : (adheridos * 100d) / (double) totalSeguimientos;

        EstadisticasMedico estadisticas = new EstadisticasMedico();
        estadisticas.setDoctorId(doctor.getId());
        estadisticas.setDoctorNombre(nombreDoctor(doctor));
        estadisticas.setDesde(desde);
        estadisticas.setHasta(hasta);
        estadisticas.setTotalSolicitudes(totalSolicitudes);
        estadisticas.setSolicitudesConEspera(solicitudesConEspera);
        estadisticas.setTiempoEsperaMedioDias(mediaEspera);
        estadisticas.setUsoRecursos(usoRecursos);
        estadisticas.setTotalSeguimientos(totalSeguimientos);
        estadisticas.setSeguimientosAdheridos(adheridos);
        estadisticas.setPorcentajeAdherencia(porcentaje);
        estadisticas.setAdherenciaPorEstado(adherencia);

        auditar(usuario, "estadisticas/medico/" + doctor.getId());
        return estadisticas;
    }

    private Doctor exigirDoctor(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.MEDICO)) {
            throw new AccesoDenegado("Solo los médicos pueden consultar sus estadísticas");
        }
        return doctorRepository.findByDni(usuario.getDni())
                .orElseThrow(() -> new AccesoDenegado("No se ha podido identificar al médico de la sesión"));
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new ValidacionIncorrecta("El periodo indicado no es válido");
        }
    }

    private List<SolicitudPrueba> solicitudesDelDoctor(Long doctorId, LocalDate desde, LocalDate hasta) {
        List<SolicitudPrueba> resultado = new ArrayList<>();
        for (SolicitudPrueba solicitud : solicitudPruebaRepository.findByDoctorId(doctorId)) {
            LocalDate fecha = fechaSolicitud(solicitud);
            if (fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta)) {
                resultado.add(solicitud);
            }
        }
        resultado.sort(Comparator.comparing(this::fechaSolicitud,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return resultado;
    }

    private Long diasEspera(SolicitudPrueba solicitud) {
        LocalDate solicitudFecha = fechaSolicitud(solicitud);
        if (solicitudFecha == null) {
            return null;
        }
        LocalDate fechaRealizacion = fechaRealizacion(solicitud);
        if (fechaRealizacion == null) {
            return null;
        }
        long dias = ChronoUnit.DAYS.between(solicitudFecha, fechaRealizacion);
        return Math.max(0, dias);
    }

    private LocalDate fechaRealizacion(SolicitudPrueba solicitud) {
        if (solicitud != null && solicitud.getId() != null) {
            RegistroRealizacion registro = registroRealizacionRepository.findBySolicitudId(solicitud.getId())
                    .orElse(null);
            if (registro != null && registro.getFechaHoraRealizacion() != null) {
                return registro.getFechaHoraRealizacion().atZone(ZONA).toLocalDate();
            }
        }
        return null;
    }

    private List<UsoRecursoMedico> calcularUsoRecursos(List<SolicitudPrueba> solicitudes) {
        Map<String, UsoRecursoMedico> acumulado = new LinkedHashMap<>();
        for (SolicitudPrueba solicitud : solicitudes) {
            TipoPrueba tipo = solicitud.getTipoPrueba();
            String nombreTipo = tipo == null || tipo.getNombre() == null ? "Sin tipo" : tipo.getNombre();
            String recurso = tipo == null || tipo.getEquipoSalaRequeridos() == null
                    || tipo.getEquipoSalaRequeridos().isBlank() ? "No especificado"
                    : tipo.getEquipoSalaRequeridos();
            String clave = nombreTipo + "|" + recurso;
            UsoRecursoMedico fila = acumulado.get(clave);
            if (fila == null) {
                fila = new UsoRecursoMedico(nombreTipo, recurso, 0, 0);
                acumulado.put(clave, fila);
            }
            fila.setCantidadSolicitudes(fila.getCantidadSolicitudes() + 1);
            int duracion = tipo != null && tipo.getDuracionEstimadaMinutos() != null
                    ? tipo.getDuracionEstimadaMinutos() : 0;
            fila.setDuracionTotalMinutos(fila.getDuracionTotalMinutos() + duracion);
        }
        List<UsoRecursoMedico> resultado = new ArrayList<>(acumulado.values());
        resultado.sort(Comparator.comparing(UsoRecursoMedico::getTipoPrueba,
                Comparator.nullsLast(String::compareToIgnoreCase)));
        return resultado;
    }

    private List<Seguimiento> seguimientosDelDoctor(Long doctorId, LocalDate desde, LocalDate hasta) {
        List<Seguimiento> resultado = new ArrayList<>();
        for (Seguimiento seguimiento : seguimientoRepository.findAll()) {
            if (seguimiento == null || !perteneceAlDoctor(seguimiento, doctorId)) {
                continue;
            }
            LocalDate fecha = seguimiento.getFechaPrevista();
            if (fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta)) {
                resultado.add(seguimiento);
            }
        }
        return resultado;
    }

    private boolean perteneceAlDoctor(Seguimiento seguimiento, Long doctorId) {
        Long citaId = seguimiento.getCitaId();
        if (citaId == null) {
            return false;
        }
        Cita cita = citaRepository.findById(citaId).orElse(null);
        return cita != null && cita.getDoctor() != null
                && Objects.equals(doctorId, cita.getDoctor().getId());
    }

    private List<AdherenciaSeguimientoMedico> calcularAdherencia(List<Seguimiento> seguimientos) {
        Map<String, Long> conteo = new LinkedHashMap<>();
        for (EstadoSeguimiento estado : EstadoSeguimiento.values()) {
            conteo.put(estado.name(), 0L);
        }
        for (Seguimiento seguimiento : seguimientos) {
            String estado = seguimiento.getEstado() == null ? "DESCONOCIDO"
                    : seguimiento.getEstado().name();
            conteo.put(estado, conteo.getOrDefault(estado, 0L) + 1);
        }
        List<AdherenciaSeguimientoMedico> resultado = new ArrayList<>();
        for (Map.Entry<String, Long> entry : conteo.entrySet()) {
            resultado.add(new AdherenciaSeguimientoMedico(entry.getKey(), entry.getValue()));
        }
        return resultado;
    }

    private LocalDate fechaSolicitud(SolicitudPrueba solicitud) {
        Instant fecha = solicitud.getFechaSolicitud();
        return fecha == null ? null : fecha.atZone(ZONA).toLocalDate();
    }

    private String nombreDoctor(Doctor doctor) {
        String nombre = doctor.getNombre() == null ? "" : doctor.getNombre().trim();
        String apellidos = doctor.getApellidos() == null ? "" : doctor.getApellidos().trim();
        return (nombre + " " + apellidos).trim();
    }

    private void auditar(Usuario usuario, String recurso) {
        auditoria.registrarAcceso(usuario.getId(), recurso, "LECTURA", Instant.now());
    }
}
