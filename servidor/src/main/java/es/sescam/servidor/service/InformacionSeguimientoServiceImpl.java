package es.sescam.servidor.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.catalogo.CatalogoPruebas;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.InformacionSeguimiento;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Protocolo;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.PacienteRepository;
import es.sescam.servidor.repository.ParametrosMaestrosRepository;
import es.sescam.servidor.repository.ReglaSeguimientoRepository;
import es.sescam.servidor.repository.SeguimientoRepository;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Implementación de las reglas de negocio de la información de seguimiento y
 * revisiones (CU-05).
 * <p>
 * Resuelve el paciente de la sesión a partir de su DNI, aplica el control de
 * acceso por rol, compone las recomendaciones a partir del protocolo del tipo de
 * prueba o, en su defecto, del catálogo de pruebas, y audita cada consulta. Los
 * datos se leen de los repositorios en cada petición, de modo que las
 * reprogramaciones del CU-07 se reflejan de forma inmediata.
 * </p>
 */
public class InformacionSeguimientoServiceImpl implements InformacionSeguimientoService {

    private static final String RECURSO = "SEGUIMIENTO";
    private static final String RECOMENDACION_GENERICA =
            "Consulte con su médico para conocer las recomendaciones de esta prueba.";
    private static final String SIN_PERMISO_CONSULTA =
            "No tiene permisos para consultar información de seguimiento";

    private final SeguimientoRepository seguimientoRepository;
    private final ReglaSeguimientoRepository reglaRepository;
    private final PacienteRepository pacienteRepository;
    private final CatalogoPruebas catalogoPruebas;
    private final ParametrosMaestrosRepository parametrosMaestrosRepository;
    private final Auditoria auditoria;

    /**
     * Crea el servicio de información de seguimiento con sus dependencias.
     *
     * @param seguimientoRepository repositorio de seguimientos
     * @param reglaRepository repositorio de reglas de seguimiento
     * @param pacienteRepository repositorio de pacientes
     * @param catalogoPruebas catálogo de tipos de prueba
     * @param parametrosMaestrosRepository repositorio de protocolos y parámetros
     * @param auditoria servicio de auditoría
     */
    public InformacionSeguimientoServiceImpl(SeguimientoRepository seguimientoRepository,
            ReglaSeguimientoRepository reglaRepository,
            PacienteRepository pacienteRepository,
            CatalogoPruebas catalogoPruebas,
            ParametrosMaestrosRepository parametrosMaestrosRepository,
            Auditoria auditoria) {
        this.seguimientoRepository = Objects.requireNonNull(seguimientoRepository,
                "seguimientoRepository");
        this.reglaRepository = Objects.requireNonNull(reglaRepository, "reglaRepository");
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository, "pacienteRepository");
        this.catalogoPruebas = Objects.requireNonNull(catalogoPruebas, "catalogoPruebas");
        this.parametrosMaestrosRepository = Objects.requireNonNull(parametrosMaestrosRepository,
                "parametrosMaestrosRepository");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
    }

    @Override
    public List<InformacionSeguimiento> listarMisSeguimientos(Usuario usuario) {
        Paciente paciente = exigirPaciente(usuario,
                "Solo los pacientes pueden consultar sus seguimientos");
        List<InformacionSeguimiento> resultado =
                construir(seguimientoRepository.findByPacienteId(paciente.getId()));
        auditar(usuario, "LECTURA");
        return resultado;
    }

    @Override
    public List<InformacionSeguimiento> listarRevisionesProgramadas(Usuario usuario) {
        Paciente paciente = exigirPaciente(usuario,
                "Solo los pacientes pueden consultar sus revisiones programadas");
        List<InformacionSeguimiento> revisiones = new ArrayList<>();
        for (InformacionSeguimiento informacion
                : construir(seguimientoRepository.findByPacienteId(paciente.getId()))) {
            if (informacion.getEstado() == EstadoSeguimiento.PENDIENTE
                    || informacion.getEstado() == EstadoSeguimiento.REPROGRAMADO) {
                revisiones.add(informacion);
            }
        }
        auditar(usuario, "LECTURA_REVISIONES");
        return revisiones;
    }

    @Override
    public InformacionSeguimiento obtenerDetalle(Usuario usuario, Long seguimientoId) {
        if (seguimientoId == null) {
            throw new ValidacionIncorrecta("El identificador del seguimiento es obligatorio");
        }
        Seguimiento seguimiento = seguimientoRepository.findById(seguimientoId)
                .orElseThrow(() -> new EntidadNoEncontrada("No existe el seguimiento"));
        verificarAccesoDetalle(usuario, seguimiento);
        auditar(usuario, "LECTURA_DETALLE");
        return convertir(seguimiento);
    }

    @Override
    public List<InformacionSeguimiento> listarPorPaciente(Usuario usuario, Long pacienteId) {
        if (pacienteId == null) {
            throw new ValidacionIncorrecta("El identificador del paciente es obligatorio");
        }
        if (esPersonal(usuario)) {
            auditar(usuario, "LECTURA");
            return construir(seguimientoRepository.findByPacienteId(pacienteId));
        }

        exigirAlgunRol(usuario, SIN_PERMISO_CONSULTA, Rol.PACIENTE);
        Paciente propio = pacienteDeSesion(usuario);
        if (!pacienteId.equals(propio.getId())) {
            throw new AccesoDenegado("No puede consultar los seguimientos de otro paciente");
        }
        auditar(usuario, "LECTURA");
        return construir(seguimientoRepository.findByPacienteId(pacienteId));
    }

    private Paciente exigirPaciente(Usuario usuario, String mensaje) {
        exigirAlgunRol(usuario, mensaje, Rol.PACIENTE);
        return pacienteDeSesion(usuario);
    }

    private Paciente pacienteDeSesion(Usuario usuario) {
        return pacienteRepository.findByDni(usuario.getDni())
                .orElseThrow(() -> new AccesoDenegado(
                        "No se ha podido identificar al paciente de la sesión"));
    }

    private void verificarAccesoDetalle(Usuario usuario, Seguimiento seguimiento) {
        if (esPersonal(usuario)) {
            return;
        }
        exigirAlgunRol(usuario, SIN_PERMISO_CONSULTA, Rol.PACIENTE);
        Paciente propio = pacienteDeSesion(usuario);
        if (!Objects.equals(propio.getId(), seguimiento.getPacienteId())) {
            throw new AccesoDenegado("No puede consultar un seguimiento de otro paciente");
        }
    }

    private boolean esPersonal(Usuario usuario) {
        return usuario != null
                && (usuario.tieneRol(Rol.MEDICO)
                        || usuario.tieneRol(Rol.ADMINISTRATIVO)
                        || usuario.tieneRol(Rol.ADMINISTRADOR_SISTEMA));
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

    private List<InformacionSeguimiento> construir(List<Seguimiento> seguimientos) {
        List<InformacionSeguimiento> resultado = new ArrayList<>();
        for (Seguimiento seguimiento : seguimientos) {
            resultado.add(convertir(seguimiento));
        }
        resultado.sort(Comparator
                .comparing(InformacionSeguimiento::getFechaPrevista,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(InformacionSeguimiento::getSeguimientoId,
                        Comparator.nullsLast(Comparator.naturalOrder())));
        return resultado;
    }

    private InformacionSeguimiento convertir(Seguimiento seguimiento) {
        ReglaSeguimiento regla = buscarRegla(seguimiento.getReglaId());
        Long tipoPruebaId = regla == null ? null : regla.getTipoPruebaId();
        TipoPrueba tipoPrueba = buscarTipoPrueba(tipoPruebaId);
        Protocolo protocolo = buscarProtocolo(tipoPruebaId);
        String preparacion = preparacionPrevia(tipoPrueba);
        String requisitos = requisitosSeguridad(tipoPrueba);
        String recomendaciones = construirRecomendaciones(protocolo, preparacion, requisitos);

        return new InformacionSeguimiento(seguimiento.getId(), seguimiento.getReglaId(),
                seguimiento.getCitaId(), seguimiento.getPacienteId(), tipoPruebaId,
                nombreTipoPrueba(tipoPrueba), seguimiento.getNumeroOrden(),
                seguimiento.getFechaPrevista(), seguimiento.getEstado(), recomendaciones,
                preparacion, requisitos);
    }

    private ReglaSeguimiento buscarRegla(Long reglaId) {
        if (reglaId == null) {
            return null;
        }
        return reglaRepository.findById(reglaId).orElse(null);
    }

    private TipoPrueba buscarTipoPrueba(Long tipoPruebaId) {
        if (tipoPruebaId == null) {
            return null;
        }
        return catalogoPruebas.obtenerPorId(tipoPruebaId).orElse(null);
    }

    private Protocolo buscarProtocolo(Long tipoPruebaId) {
        if (tipoPruebaId == null) {
            return null;
        }
        for (Protocolo protocolo : parametrosMaestrosRepository.findAllProtocolos()) {
            if (tipoPruebaId.equals(protocolo.getTipoPruebaId())) {
                return protocolo;
            }
        }
        return null;
    }

    private String nombreTipoPrueba(TipoPrueba tipoPrueba) {
        return tipoPrueba == null ? null : tipoPrueba.getNombre();
    }

    private String preparacionPrevia(TipoPrueba tipoPrueba) {
        return tipoPrueba == null ? null : tipoPrueba.getPreparacionPrevia();
    }

    private String requisitosSeguridad(TipoPrueba tipoPrueba) {
        return tipoPrueba == null ? null : tipoPrueba.getRequisitosSeguridad();
    }

    private String construirRecomendaciones(Protocolo protocolo, String preparacion,
            String requisitos) {
        String recomendaciones = protocolo == null
                ? unir(preparacion, requisitos)
                : unir(protocolo.getDescripcion(), protocolo.getPasos());
        return recomendaciones.isBlank() ? RECOMENDACION_GENERICA : recomendaciones;
    }

    private String unir(String... textos) {
        StringBuilder resultado = new StringBuilder();
        for (String texto : textos) {
            if (texto == null || texto.isBlank()) {
                continue;
            }
            if (!resultado.isEmpty()) {
                resultado.append(' ');
            }
            resultado.append(texto.trim());
        }
        return resultado.toString();
    }

    private void auditar(Usuario usuario, String accion) {
        auditoria.registrarAcceso(usuario.getId(), RECURSO, accion, Instant.now());
    }
}
