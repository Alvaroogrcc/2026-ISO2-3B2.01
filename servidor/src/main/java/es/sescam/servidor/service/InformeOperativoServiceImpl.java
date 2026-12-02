package es.sescam.servidor.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.TipoInformeOperativo;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.DoctorRepository;
import es.sescam.servidor.repository.ListaEsperaRepository;
import es.sescam.servidor.repository.ParametrosMaestrosRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de los informes operativos de admisión (CU-16).
 * <p>
 * Calcula la ocupación a partir de los horarios de atención y las citas no
 * canceladas, los tiempos de espera a partir de las entradas asignadas de las
 * listas de espera y las cancelaciones de las citas del periodo. Cada operación
 * se audita.
 * </p>
 */
public class InformeOperativoServiceImpl implements InformeOperativoService {

    private static final String CANCELADA = "CANCELADA";

    private final DoctorRepository doctorRepository;
    private final CitaRepository citaRepository;
    private final ParametrosMaestrosRepository parametrosMaestrosRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de informes operativos con sus dependencias.
     *
     * @param doctorRepository repositorio de médicos
     * @param citaRepository repositorio de citas
     * @param parametrosMaestrosRepository repositorio de horarios
     * @param listaEsperaRepository repositorio de listas de espera
     * @param auditoria servicio de auditoría
     */
    public InformeOperativoServiceImpl(DoctorRepository doctorRepository,
                                       CitaRepository citaRepository,
                                       ParametrosMaestrosRepository parametrosMaestrosRepository,
                                       ListaEsperaRepository listaEsperaRepository,
                                       Auditoria auditoria) {
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "doctorRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.parametrosMaestrosRepository = Objects.requireNonNull(parametrosMaestrosRepository,
                "parametrosMaestrosRepository");
        this.listaEsperaRepository = Objects.requireNonNull(listaEsperaRepository,
                "listaEsperaRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public InformeOperativo generarOcupacion(Usuario usuario, LocalDate desde, LocalDate hasta) {
        exigirAdministrativo(usuario);
        validarPeriodo(desde, hasta);
        List<String> columnas = List.of("Fecha", "Doctor", "Slots", "Ocupados", "Libres",
                "Ocupacion %");
        List<List<String>> filas = new ArrayList<>();
        LocalDate fecha = desde;
        while (!fecha.isAfter(hasta)) {
            HorarioAtencion horario = horarioActivo(fecha);
            if (horario != null && horarioValido(horario)) {
                List<LocalTime> slots = slots(horario);
                int total = slots.size();
                for (Doctor doctor : doctoresOrdenados()) {
                    Set<LocalTime> ocupadas = horasOcupadas(doctor, fecha);
                    ocupadas.retainAll(slots);
                    int ocupados = ocupadas.size();
                    int libres = Math.max(0, total - ocupados);
                    int porcentaje = Math.round(ocupados * 100f / total);
                    filas.add(List.of(fecha.toString(), nombreDoctor(doctor),
                            String.valueOf(total), String.valueOf(ocupados),
                            String.valueOf(libres), porcentaje + " %"));
                }
            }
            fecha = fecha.plusDays(1);
        }
        auditar(usuario, "informe/ocupacion", "INFORME_OCUPACION");
        return new InformeOperativo(TipoInformeOperativo.OCUPACION, desde, hasta, columnas, filas);
    }

    @Override
    public InformeOperativo generarTiemposEspera(Usuario usuario, LocalDate desde,
                                                  LocalDate hasta) {
        exigirAdministrativo(usuario);
        validarPeriodo(desde, hasta);
        List<String> columnas = List.of("Prueba", "Prioridad", "Asignaciones",
                "Espera media (dias)", "Espera maxima (dias)");
        Map<String, EstadisticaEspera> estadisticas = new LinkedHashMap<>();
        for (ListaEspera entrada : listaEsperaRepository.findAll()) {
            if (entrada.getEstado() != EstadoListaEspera.ASIGNADA
                    || entrada.getFechaEntrada() == null
                    || entrada.getFechaAsignacion() == null) {
                continue;
            }
            LocalDate asignacion = entrada.getFechaAsignacion()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            if (asignacion.isBefore(desde) || asignacion.isAfter(hasta)) {
                continue;
            }
            long dias = Math.max(0, Duration.between(entrada.getFechaEntrada(),
                    entrada.getFechaAsignacion()).toDays());
            String tipo = entrada.getTipoPrueba() == null
                    ? "Sin tipo" : texto(entrada.getTipoPrueba().getNombre());
            String prioridad = entrada.getPrioridad() == null
                    ? "SIN_PRIORIDAD" : entrada.getPrioridad().name();
            estadisticas.computeIfAbsent(tipo + "|" + prioridad,
                    clave -> new EstadisticaEspera(tipo, prioridad)).add(dias);
        }
        List<List<String>> filas = new ArrayList<>();
        estadisticas.values().stream()
                .sorted(Comparator.comparing((EstadisticaEspera e) -> e.tipo)
                        .thenComparing(e -> e.prioridad))
                .forEach(estadistica -> filas.add(List.of(estadistica.tipo,
                        estadistica.prioridad, String.valueOf(estadistica.cantidad),
                        String.format(Locale.ROOT, "%.1f", estadistica.media()),
                        String.valueOf(estadistica.maximo))));
        auditar(usuario, "informe/tiempos-espera", "INFORME_ESPERA");
        return new InformeOperativo(TipoInformeOperativo.TIEMPOS_ESPERA, desde, hasta, columnas,
                filas);
    }

    @Override
    public InformeOperativo generarCancelaciones(Usuario usuario, LocalDate desde,
                                                  LocalDate hasta) {
        exigirAdministrativo(usuario);
        validarPeriodo(desde, hasta);
        List<String> columnas = List.of("Fecha", "Hora", "Doctor", "Paciente");
        List<Cita> canceladas = new ArrayList<>();
        for (Cita cita : citaRepository.findAll()) {
            if (CANCELADA.equals(cita.getEstado()) && cita.getFecha() != null
                    && !cita.getFecha().isBefore(desde) && !cita.getFecha().isAfter(hasta)) {
                canceladas.add(cita);
            }
        }
        canceladas.sort(Comparator.comparing(Cita::getFecha)
                .thenComparing(Cita::getHora, Comparator.nullsLast(Comparator.naturalOrder())));
        List<List<String>> filas = new ArrayList<>();
        for (Cita cita : canceladas) {
            filas.add(List.of(cita.getFecha().toString(),
                    cita.getHora() == null ? "" : cita.getHora().toString(),
                    nombreDoctor(cita.getDoctor()),
                    nombrePaciente(cita.getPaciente())));
        }
        auditar(usuario, "informe/cancelaciones", "INFORME_CANCELACIONES");
        return new InformeOperativo(TipoInformeOperativo.CANCELACIONES, desde, hasta, columnas,
                filas);
    }

    @Override
    public String exportar(Usuario usuario, InformeOperativo informe) {
        exigirAdministrativo(usuario);
        if (informe == null) {
            throw new ValidacionIncorrecta("El informe a exportar es obligatorio");
        }
        StringBuilder csv = new StringBuilder();
        csv.append(String.join(";", informe.getColumnas())).append('\n');
        for (List<String> fila : informe.getFilas()) {
            List<String> valores = new ArrayList<>();
            for (String valor : fila) {
                valores.add(valor == null ? "" : valor);
            }
            csv.append(String.join(";", valores)).append('\n');
        }
        auditar(usuario, "informe/exportacion", "EXPORTACION");
        return csv.toString();
    }

    private void exigirAdministrativo(Usuario usuario) {
        if (usuario == null
                || !(usuario.tieneRol(Rol.ADMINISTRATIVO)
                        || usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA))) {
            throw new AccesoDenegado(
                    "Solo admisión o el administrador pueden generar informes operativos");
        }
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ValidacionIncorrecta("El periodo del informe no es válido");
        }
    }

    private List<Doctor> doctoresOrdenados() {
        List<Doctor> doctores = new ArrayList<>(doctorRepository.findAll());
        doctores.sort(Comparator.comparing(Doctor::getId,
                Comparator.nullsLast(Comparator.naturalOrder())));
        return doctores;
    }

    private HorarioAtencion horarioActivo(LocalDate fecha) {
        return parametrosMaestrosRepository.findAllHorarios().stream()
                .filter(Objects::nonNull)
                .filter(horario -> Boolean.TRUE.equals(horario.getActivo()))
                .filter(horario -> fecha.getDayOfWeek() == horario.getDiaSemana())
                .min(Comparator.comparing(HorarioAtencion::getHoraInicio,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private boolean horarioValido(HorarioAtencion horario) {
        return horario.getHoraInicio() != null && horario.getHoraFin() != null
                && horario.getDuracionSlotMinutos() != null
                && horario.getDuracionSlotMinutos() > 0
                && horario.getHoraInicio().isBefore(horario.getHoraFin());
    }

    private List<LocalTime> slots(HorarioAtencion horario) {
        List<LocalTime> slots = new ArrayList<>();
        LocalTime slot = horario.getHoraInicio();
        while (!slot.plusMinutes(horario.getDuracionSlotMinutos()).isAfter(horario.getHoraFin())) {
            slots.add(slot);
            slot = slot.plusMinutes(horario.getDuracionSlotMinutos());
        }
        return slots;
    }

    private Set<LocalTime> horasOcupadas(Doctor doctor, LocalDate fecha) {
        Set<LocalTime> ocupadas = new HashSet<>();
        for (Cita cita : citaRepository.findByDoctorIdAndFecha(doctor.getId(), fecha)) {
            if (cita.getHora() != null && !CANCELADA.equals(cita.getEstado())) {
                ocupadas.add(cita.getHora());
            }
        }
        return ocupadas;
    }

    private String nombreDoctor(Doctor doctor) {
        if (doctor == null) {
            return "";
        }
        return (texto(doctor.getNombre()) + " " + texto(doctor.getApellidos())).trim();
    }

    private String nombrePaciente(Paciente paciente) {
        if (paciente == null) {
            return "";
        }
        return (texto(paciente.getNombre()) + " " + texto(paciente.getApellidos())).trim();
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }

    /**
     * Acumulado de espera por prueba y prioridad.
     */
    private static final class EstadisticaEspera {

        private final String tipo;
        private final String prioridad;
        private int cantidad;
        private long suma;
        private long maximo;

        private EstadisticaEspera(String tipo, String prioridad) {
            this.tipo = tipo;
            this.prioridad = prioridad;
        }

        private void add(long dias) {
            cantidad++;
            suma += dias;
            maximo = Math.max(maximo, dias);
        }

        private double media() {
            return (double) suma / cantidad;
        }
    }
}
