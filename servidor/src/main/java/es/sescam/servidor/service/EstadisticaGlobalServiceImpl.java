package es.sescam.servidor.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.catalogo.CatalogoPruebas;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.FilaEstadistica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepository;
import es.sescam.servidor.repository.DoctorRepository;
import es.sescam.servidor.repository.InformeClinicoRepository;
import es.sescam.servidor.repository.ListaEsperaRepository;
import es.sescam.servidor.repository.NotificacionRepository;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.SeguimientoRepository;
import es.sescam.servidor.repository.SolicitudPruebaRepository;
import es.sescam.servidor.repository.UsuarioRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de estadísticas globales y reportes consolidados (CU-21).
 * <p>
 * Agrega los datos de los repositorios por módulo, rol, tipo de prueba y estado,
 * aplica los filtros solicitados por el administrador y permite exportar el
 * resultado a CSV. Cada operación se audita.
 * </p>
 */
public class EstadisticaGlobalServiceImpl implements EstadisticaGlobalService {

    private static final String TODOS = "TODOS";
    private static final String SIN_TIPO = "SIN_TIPO";
    private static final String SIN_ESTADO = "SIN_ESTADO";

    private final PacienteRepository pacienteRepository;
    private final DoctorRepository doctorRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitudPruebaRepository solicitudPruebaRepository;
    private final CitaRepository citaRepository;
    private final InformeClinicoRepository informeClinicoRepository;
    private final NotificacionRepository notificacionRepository;
    private final ListaEsperaRepository listaEsperaRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final CatalogoPruebas catalogoPruebas;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de estadísticas globales con sus dependencias.
     *
     * @param pacienteRepository repositorio de pacientes
     * @param doctorRepository repositorio de médicos
     * @param usuarioRepository repositorio de usuarios
     * @param solicitudPruebaRepository repositorio de solicitudes
     * @param citaRepository repositorio de citas
     * @param informeClinicoRepository repositorio de informes
     * @param notificacionRepository repositorio de notificaciones
     * @param listaEsperaRepository repositorio de listas de espera
     * @param seguimientoRepository repositorio de seguimientos
     * @param catalogoPruebas catálogo de tipos de prueba
     * @param auditoria servicio de auditoría
     */
    public EstadisticaGlobalServiceImpl(PacienteRepository pacienteRepository,
                                        DoctorRepository doctorRepository,
                                        UsuarioRepository usuarioRepository,
                                        SolicitudPruebaRepository solicitudPruebaRepository,
                                        CitaRepository citaRepository,
                                        InformeClinicoRepository informeClinicoRepository,
                                        NotificacionRepository notificacionRepository,
                                        ListaEsperaRepository listaEsperaRepository,
                                        SeguimientoRepository seguimientoRepository,
                                        CatalogoPruebas catalogoPruebas,
                                        Auditoria auditoria) {
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository,
                "pacienteRepository");
        this.doctorRepository = Objects.requireNonNull(doctorRepository, "doctorRepository");
        this.usuarioRepository = Objects.requireNonNull(usuarioRepository, "usuarioRepository");
        this.solicitudPruebaRepository = Objects.requireNonNull(solicitudPruebaRepository,
                "solicitudPruebaRepository");
        this.citaRepository = Objects.requireNonNull(citaRepository, "citaRepository");
        this.informeClinicoRepository = Objects.requireNonNull(informeClinicoRepository,
                "informeClinicoRepository");
        this.notificacionRepository = Objects.requireNonNull(notificacionRepository,
                "notificacionRepository");
        this.listaEsperaRepository = Objects.requireNonNull(listaEsperaRepository,
                "listaEsperaRepository");
        this.seguimientoRepository = Objects.requireNonNull(seguimientoRepository,
                "seguimientoRepository");
        this.catalogoPruebas = Objects.requireNonNull(catalogoPruebas, "catalogoPruebas");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public EstadisticasGlobales obtenerEstadisticas(Usuario usuario, LocalDate desde,
                                                     LocalDate hasta, String modulo, Rol rol,
                                                     Long tipoPruebaId) {
        exigirAdministrador(usuario);
        validarPeriodo(desde, hasta);
        Map<String, FilaEstadistica> acumulado = new LinkedHashMap<>();
        acumularPacientesYMedicos(acumulado);
        acumularUsuarios(acumulado);
        acumularSolicitudes(acumulado, desde, hasta);
        acumularCitas(acumulado, desde, hasta);
        acumularInformes(acumulado, desde, hasta);
        acumularNotificaciones(acumulado, desde, hasta);
        acumularListasEspera(acumulado, desde, hasta);
        acumularSeguimientos(acumulado, desde, hasta);
        List<FilaEstadistica> filas = filtrar(acumulado.values(), modulo, rol, tipoPruebaId);
        auditar(usuario, "estadisticas/globales", "ESTADISTICAS");
        return new EstadisticasGlobales(desde, hasta, filas);
    }

    @Override
    public String exportar(Usuario usuario, EstadisticasGlobales estadisticas) {
        exigirAdministrador(usuario);
        if (estadisticas == null) {
            throw new ValidacionIncorrecta("Las estadísticas a exportar son obligatorias");
        }
        StringBuilder csv = new StringBuilder();
        csv.append("Modulo;Rol;TipoPrueba;Estado;Cantidad\n");
        for (FilaEstadistica fila : estadisticas.getFilas()) {
            csv.append(fila.getModulo()).append(';')
                    .append(fila.getRol()).append(';')
                    .append(fila.getTipoPrueba()).append(';')
                    .append(fila.getEstado()).append(';')
                    .append(fila.getCantidad()).append('\n');
        }
        auditar(usuario, "estadisticas/exportacion", "EXPORTACION_ESTADISTICAS");
        return csv.toString();
    }

    private void acumularPacientesYMedicos(Map<String, FilaEstadistica> acumulado) {
        for (int i = 0; i < pacienteRepository.findAll().size(); i++) {
            acumular(acumulado, "PACIENTES", TODOS, TODOS, TODOS);
        }
        for (int i = 0; i < doctorRepository.findAll().size(); i++) {
            acumular(acumulado, "MEDICOS", TODOS, TODOS, TODOS);
        }
    }

    private void acumularUsuarios(Map<String, FilaEstadistica> acumulado) {
        for (Usuario usuario : usuarioRepository.findAll()) {
            for (Rol rol : usuario.getRoles()) {
                acumular(acumulado, "USUARIOS", rol.name(), TODOS, TODOS);
            }
        }
    }

    private void acumularSolicitudes(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                                     LocalDate hasta) {
        for (SolicitudPrueba solicitud : solicitudPruebaRepository.findAll()) {
            if (enPeriodo(solicitud.getFechaSolicitud(), desde, hasta)) {
                acumular(acumulado, "SOLICITUDES", TODOS,
                        tipoPrueba(solicitud.getTipoPrueba()), estado(solicitud.getEstado()));
            }
        }
    }

    private void acumularCitas(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                               LocalDate hasta) {
        for (Cita cita : citaRepository.findAll()) {
            if (enPeriodo(cita.getFecha(), desde, hasta)) {
                acumular(acumulado, "CITAS", TODOS, TODOS, estado(cita.getEstado()));
            }
        }
    }

    private void acumularInformes(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                                  LocalDate hasta) {
        for (InformeClinico informe : informeClinicoRepository.findAll()) {
            if (enPeriodo(informe.getFecha(), desde, hasta)) {
                acumular(acumulado, "INFORMES", TODOS, TODOS, estado(informe.getEstado()));
            }
        }
    }

    private void acumularNotificaciones(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                                        LocalDate hasta) {
        for (Notificacion notificacion : notificacionRepository.findAll()) {
            if (enPeriodo(notificacion.getFechaCreacion(), desde, hasta)) {
                acumular(acumulado, "NOTIFICACIONES", TODOS, TODOS,
                        estado(notificacion.getEstado()));
            }
        }
    }

    private void acumularListasEspera(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                                      LocalDate hasta) {
        for (ListaEspera lista : listaEsperaRepository.findAll()) {
            if (enPeriodo(lista.getFechaEntrada(), desde, hasta)) {
                acumular(acumulado, "LISTAS_ESPERA", TODOS,
                        tipoPrueba(lista.getTipoPrueba()), estado(lista.getEstado()));
            }
        }
    }

    private void acumularSeguimientos(Map<String, FilaEstadistica> acumulado, LocalDate desde,
                                      LocalDate hasta) {
        for (Seguimiento seguimiento : seguimientoRepository.findAll()) {
            if (enPeriodo(seguimiento.getFechaPrevista(), desde, hasta)) {
                acumular(acumulado, "SEGUIMIENTOS", TODOS, TODOS,
                        estado(seguimiento.getEstado()));
            }
        }
    }

    private void acumular(Map<String, FilaEstadistica> acumulado, String modulo, String rol,
                          String tipoPrueba, String estado) {
        String clave = modulo + "|" + rol + "|" + tipoPrueba + "|" + estado;
        FilaEstadistica fila = acumulado.computeIfAbsent(clave,
                k -> new FilaEstadistica(modulo, rol, tipoPrueba, estado, 0));
        fila.setCantidad(fila.getCantidad() + 1);
    }

    private List<FilaEstadistica> filtrar(Iterable<FilaEstadistica> filas, String modulo, Rol rol,
                                          Long tipoPruebaId) {
        String moduloFiltro = modulo == null ? null
                : modulo.trim().toUpperCase(Locale.ROOT);
        String tipoFiltro = null;
        if (tipoPruebaId != null) {
            tipoFiltro = catalogoPruebas.obtenerPorId(tipoPruebaId)
                    .map(TipoPrueba::getNombre)
                    .orElseThrow(() -> new ValidacionIncorrecta(
                            "El tipo de prueba indicado no existe"));
        }
        List<FilaEstadistica> resultado = new ArrayList<>();
        for (FilaEstadistica fila : filas) {
            if (moduloFiltro != null && !moduloFiltro.isBlank()
                    && !fila.getModulo().equalsIgnoreCase(moduloFiltro)) {
                continue;
            }
            if (rol != null && !rol.name().equals(fila.getRol())) {
                continue;
            }
            if (tipoFiltro != null && !tipoFiltro.equals(fila.getTipoPrueba())) {
                continue;
            }
            resultado.add(fila);
        }
        resultado.sort(Comparator.comparing(FilaEstadistica::getModulo)
                .thenComparing(FilaEstadistica::getRol)
                .thenComparing(FilaEstadistica::getTipoPrueba)
                .thenComparing(FilaEstadistica::getEstado));
        return resultado;
    }

    private boolean enPeriodo(Instant fecha, LocalDate desde, LocalDate hasta) {
        if (fecha == null) {
            return false;
        }
        LocalDate dia = fecha.atZone(ZoneId.systemDefault()).toLocalDate();
        return !dia.isBefore(desde) && !dia.isAfter(hasta);
    }

    private boolean enPeriodo(LocalDate fecha, LocalDate desde, LocalDate hasta) {
        return fecha != null && !fecha.isBefore(desde) && !fecha.isAfter(hasta);
    }

    private String tipoPrueba(TipoPrueba tipo) {
        return tipo == null || tipo.getNombre() == null ? SIN_TIPO : tipo.getNombre();
    }

    private String estado(Enum<?> estado) {
        return estado == null ? SIN_ESTADO : estado.name();
    }

    private String estado(String estado) {
        return estado == null || estado.isBlank() ? SIN_ESTADO : estado;
    }

    private void exigirAdministrador(Usuario usuario) {
        if (usuario == null || !usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA)) {
            throw new AccesoDenegado(
                    "Solo el administrador del sistema puede consultar estadísticas globales");
        }
    }

    private void validarPeriodo(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ValidacionIncorrecta("El periodo de las estadísticas no es válido");
        }
    }

    private void auditar(Usuario usuario, String recurso, String accion) {
        auditoria.registrarAcceso(usuario.getId(), recurso, accion, Instant.now());
    }
}
