package es.sescam.servidor.integracion;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import es.sescam.servidor.integracion.stubs.admision.ServicioAdmision;
import es.sescam.servidor.auditoria.Auditoria;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.stubs.hce.ServicioHCE;
import es.sescam.servidor.integracion.stubs.imagenes.ServicioImagenes;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.seguridad.Rol;

/**
 * Implementación de la integración con los sistemas hospitalarios (CU-20).
 * <p>
 * Orquesta el SSO, la validación de esquemas, la auditoría, la delegación en los
 * adaptadores de HCE/Admisión/RIS-PACS y el registro de fallos con reintentos.
 * No realiza llamadas de red: los adaptadores son stubs en esta iteración.
 * </p>
 */
public class ServicioIntegracionHospitalariaImpl implements ServicioIntegracionHospitalaria {

    private static final String RECURSO_INTEGRACION = "integracion:";

    private final ServicioSesionIntegracion sesiones;
    private final ValidadorEsquemaIntegracion validador;
    private final ServicioHCE servicioHCE;
    private final ProveedorAntecedentesHCE proveedorAntecedentes;
    private final ServicioAdmision servicioAdmision;
    private final ServicioImagenes servicioImagenes;
    private final Auditoria auditoria;
    private final FalloIntegracionRepository fallos;
    private final PoliticaReintentos politica;
    private final Clock clock;
    private final Map<Long, OperacionReintentable> reintentos = new ConcurrentHashMap<>();

    /**
     * Crea el servicio con sus dependencias.
     *
     * @param sesiones validación de sesiones SSO
     * @param validador validador de esquemas HL7/FHIR/DICOM
     * @param servicioHCE integración de solicitudes e informes con la HCE
     * @param proveedorAntecedentes consulta de antecedentes a la HCE
     * @param servicioAdmision integración con Admisión
     * @param servicioImagenes integración con RIS/PACS
     * @param auditoria registro centralizado de auditoría
     * @param fallos repositorio de fallos de integración
     * @param politica política de reintentos
     * @param clock reloj para fechas de auditoría y fallos
     */
    public ServicioIntegracionHospitalariaImpl(ServicioSesionIntegracion sesiones,
                                               ValidadorEsquemaIntegracion validador,
                                               ServicioHCE servicioHCE,
                                               ProveedorAntecedentesHCE proveedorAntecedentes,
                                               ServicioAdmision servicioAdmision,
                                               ServicioImagenes servicioImagenes,
                                               Auditoria auditoria,
                                               FalloIntegracionRepository fallos,
                                               PoliticaReintentos politica,
                                               Clock clock) {
        this.sesiones = Objects.requireNonNull(sesiones, "sesiones");
        this.validador = Objects.requireNonNull(validador, "validador");
        this.servicioHCE = Objects.requireNonNull(servicioHCE, "servicioHCE");
        this.proveedorAntecedentes = Objects.requireNonNull(proveedorAntecedentes,
                "proveedorAntecedentes");
        this.servicioAdmision = Objects.requireNonNull(servicioAdmision, "servicioAdmision");
        this.servicioImagenes = Objects.requireNonNull(servicioImagenes, "servicioImagenes");
        this.auditoria = Objects.requireNonNull(auditoria, "auditoria");
        this.fallos = Objects.requireNonNull(fallos, "fallos");
        this.politica = Objects.requireNonNull(politica, "politica");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public List<AntecedenteClinico> obtenerAntecedentes(ContextoIntegracion contexto,
                                                        Long pacienteId) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.HCE,
                "CONSULTAR_ANTECEDENTES", Rol.MEDICO, Rol.ADMINISTRADOR_SISTEMA);
        if (pacienteId == null) {
            throw new ValidacionIncorrecta("El identificador del paciente es obligatorio");
        }
        auditarAcceso(sesion, SistemaHospitalario.HCE, "CONSULTAR_ANTECEDENTES");
        Supplier<List<AntecedenteClinico>> accion =
                () -> proveedorAntecedentes.obtenerAntecedentes(pacienteId);
        return ejecutarConReintentos(sesion, SistemaHospitalario.HCE, "CONSULTAR_ANTECEDENTES",
                null, accion, () -> accion.get());
    }

    @Override
    public void enviarSolicitud(ContextoIntegracion contexto, SolicitudPrueba solicitud) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.HCE,
                "ENVIAR_SOLICITUD", Rol.MEDICO);
        if (solicitud == null) {
            throw new ValidacionIncorrecta("La solicitud es obligatoria");
        }
        MensajeIntegracion mensaje = ConstructorMensajesIntegracion.solicitudHL7(solicitud);
        validarMensaje(sesion, SistemaHospitalario.HCE, "ENVIAR_SOLICITUD", mensaje);
        auditarAcceso(sesion, SistemaHospitalario.HCE, "ENVIAR_SOLICITUD");
        Supplier<Void> accion = () -> {
            servicioHCE.enviarSolicitud(solicitud);
            return null;
        };
        ejecutarConReintentos(sesion, SistemaHospitalario.HCE, "ENVIAR_SOLICITUD",
                mensaje.tipo(), accion, () -> accion.get());
    }

    @Override
    public void enviarInforme(ContextoIntegracion contexto, InformeClinico informe) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.HCE,
                "ENVIAR_INFORME", Rol.MEDICO);
        if (informe == null) {
            throw new ValidacionIncorrecta("El informe es obligatorio");
        }
        MensajeIntegracion mensaje = ConstructorMensajesIntegracion.informeFHIR(informe);
        validarMensaje(sesion, SistemaHospitalario.HCE, "ENVIAR_INFORME", mensaje);
        auditarAcceso(sesion, SistemaHospitalario.HCE, "ENVIAR_INFORME");
        Supplier<Void> accion = () -> {
            servicioHCE.enviarInforme(informe);
            return null;
        };
        ejecutarConReintentos(sesion, SistemaHospitalario.HCE, "ENVIAR_INFORME",
                mensaje.tipo(), accion, () -> accion.get());
    }

    @Override
    public void sincronizarPaciente(ContextoIntegracion contexto, Paciente paciente,
                                    OperacionAdmision operacion) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.ADMISION,
                "SINCRONIZAR_PACIENTE", Rol.ADMINISTRATIVO, Rol.ADMINISTRADOR_SISTEMA);
        if (paciente == null || operacion == null) {
            throw new ValidacionIncorrecta(
                    "El paciente y la operación de sincronización son obligatorios");
        }
        MensajeIntegracion mensaje = ConstructorMensajesIntegracion.pacienteFHIR(paciente);
        String accionAuditada = "SINCRONIZAR_" + operacion;
        validarMensaje(sesion, SistemaHospitalario.ADMISION, accionAuditada, mensaje);
        auditarAcceso(sesion, SistemaHospitalario.ADMISION, accionAuditada);
        Supplier<Void> accion = () -> {
            switch (operacion) {
                case ALTA -> servicioAdmision.sincronizarAlta(paciente);
                case MODIFICACION -> servicioAdmision.sincronizarModificacion(paciente);
                case BAJA -> servicioAdmision.sincronizarBaja(paciente);
            }
            return null;
        };
        ejecutarConReintentos(sesion, SistemaHospitalario.ADMISION, accionAuditada,
                mensaje.tipo(), accion, () -> accion.get());
    }

    @Override
    public List<ImagenMedica> listarImagenes(ContextoIntegracion contexto,
                                             MensajeIntegracion mensajeDicom) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.RIS_PACS,
                "LISTAR_IMAGENES", Rol.MEDICO, Rol.ADMINISTRADOR_SISTEMA);
        if (mensajeDicom == null) {
            throw new ValidacionIncorrecta("El mensaje DICOM del estudio es obligatorio");
        }
        validarMensaje(sesion, SistemaHospitalario.RIS_PACS, "LISTAR_IMAGENES", mensajeDicom);
        String estudioId = ConstructorMensajesIntegracion.extraerAtributoDicom(mensajeDicom,
                "StudyInstanceUID");
        if (estudioId.isBlank()) {
            throw new ValidacionIncorrecta("El mensaje DICOM no informa el estudio");
        }
        auditarAcceso(sesion, SistemaHospitalario.RIS_PACS, "LISTAR_IMAGENES");
        Supplier<List<ImagenMedica>> accion = () -> servicioImagenes.listarImagenes(estudioId);
        return ejecutarConReintentos(sesion, SistemaHospitalario.RIS_PACS, "LISTAR_IMAGENES",
                mensajeDicom.tipo(), accion, () -> accion.get());
    }

    @Override
    public List<FalloIntegracion> consultarFallos(ContextoIntegracion contexto) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.GESTION,
                "CONSULTAR_FALLOS", Rol.ADMINISTRADOR_SISTEMA);
        auditarAcceso(sesion, SistemaHospitalario.GESTION, "CONSULTAR_FALLOS");
        return fallos.findAll();
    }

    @Override
    public FalloIntegracion reintentar(ContextoIntegracion contexto, Long falloId) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.GESTION,
                "REINTENTAR_FALLO", Rol.ADMINISTRADOR_SISTEMA);
        if (falloId == null) {
            throw new ValidacionIncorrecta("El identificador del fallo es obligatorio");
        }
        FalloIntegracion fallo = fallos.findById(falloId)
                .orElseThrow(() -> new EntidadNoEncontrada(
                        "No existe el fallo de integración indicado"));
        auditarAcceso(sesion, SistemaHospitalario.GESTION, "REINTENTAR_FALLO");
        if (fallo.getEstado() == EstadoIntegracion.RESUELTA) {
            return fallo;
        }
        OperacionReintentable reintento = reintentos.get(falloId);
        if (reintento == null) {
            throw new ValidacionIncorrecta("El fallo no admite reintento automático");
        }
        fallo.incrementarIntento();
        fallo.setEstado(EstadoIntegracion.EN_REINTENTO);
        fallos.save(fallo);
        try {
            reintento.ejecutar();
            fallo.setEstado(EstadoIntegracion.RESUELTA);
            reintentos.remove(falloId);
            auditoria.registrarEvento("INTEGRACION_REINTENTADA",
                    "sistema=" + fallo.getSistema() + "; operacion=" + fallo.getOperacion()
                            + "; fallo=" + falloId, clock.instant());
        } catch (RuntimeException excepcion) {
            EstadoIntegracion nuevoEstado = fallo.getIntentos() >= politica.maxIntentos()
                    ? EstadoIntegracion.FALLIDA : EstadoIntegracion.PENDIENTE;
            fallo.setEstado(nuevoEstado);
            auditoria.registrarEvento("INTEGRACION_FALLIDA",
                    "sistema=" + fallo.getSistema() + "; operacion=" + fallo.getOperacion()
                            + "; intentos=" + fallo.getIntentos(), clock.instant());
        }
        fallos.save(fallo);
        return fallo;
    }

    @Override
    public int reintentarPendientes(ContextoIntegracion contexto) {
        SesionIntegracion sesion = autorizar(contexto, SistemaHospitalario.GESTION,
                "REINTENTAR_PENDIENTES", Rol.ADMINISTRADOR_SISTEMA);
        auditarAcceso(sesion, SistemaHospitalario.GESTION, "REINTENTAR_PENDIENTES");
        int resueltos = 0;
        for (FalloIntegracion fallo : fallos.findPendientes()) {
            FalloIntegracion actualizado = reintentar(contexto, fallo.getId());
            if (actualizado.getEstado() == EstadoIntegracion.RESUELTA) {
                resueltos++;
            }
        }
        return resueltos;
    }

    private SesionIntegracion autorizar(ContextoIntegracion contexto, SistemaHospitalario destino,
                                        String operacion, Rol... roles) {
        SesionIntegracion sesion = autenticar(contexto, destino, operacion);
        for (Rol rol : roles) {
            if (sesion.tieneRol(rol)) {
                return sesion;
            }
        }
        rechazar(sesion.usuarioId(), destino, operacion, MotivoRechazoIntegracion.SIN_PERMISO);
        throw new AccesoDenegado("El usuario no tiene permiso para " + operacion
                + " en " + destino);
    }

    private SesionIntegracion autenticar(ContextoIntegracion contexto, SistemaHospitalario destino,
                                         String operacion) {
        if (contexto == null) {
            rechazar("desconocido", destino, operacion, MotivoRechazoIntegracion.TOKEN_AUSENTE);
            throw new AccesoDenegado("El contexto de integración es obligatorio");
        }
        ResultadoAutenticacion resultado = sesiones.validar(contexto.tokenSSO());
        if (!resultado.aceptada()) {
            String usuarioId = resultado.usuarioId() == null || resultado.usuarioId().isBlank()
                    ? "desconocido" : resultado.usuarioId();
            rechazar(usuarioId, destino, operacion, resultado.motivo());
            throw new AccesoDenegado("La sesión SSO no es válida para " + destino
                    + ": " + resultado.motivo());
        }
        return resultado.sesion().orElseThrow(() -> new IllegalStateException(
                "Resultado de autenticación aceptado sin sesión"));
    }

    private void validarMensaje(SesionIntegracion sesion, SistemaHospitalario destino,
                                String operacion, MensajeIntegracion mensaje) {
        ResultadoValidacion resultado = validador.validar(mensaje);
        if (resultado.valido()) {
            return;
        }
        String detalle = String.join("; ", resultado.errores());
        registrarFallo(sesion, destino, operacion, mensaje.tipo(), detalle,
                EstadoIntegracion.FALLIDA, 0);
        auditarAcceso(sesion, destino, "RECHAZADO_ESQUEMA");
        auditoria.registrarEvento("INTEGRACION_RECHAZADA",
                "sistema=" + destino + "; operacion=" + operacion
                        + "; motivo=ESQUEMA_INVALIDO; detalle=" + detalle, clock.instant());
        throw new ValidacionIncorrecta("El mensaje " + mensaje.tipo()
                + " no cumple el esquema: " + detalle);
    }

    private <T> T ejecutarConReintentos(SesionIntegracion sesion, SistemaHospitalario destino,
                                        String operacion, TipoMensajeIntegracion tipo,
                                        Supplier<T> accion, OperacionReintentable reintento) {
        RuntimeException ultimo = null;
        int intentos = 0;
        while (intentos < politica.maxIntentos()) {
            intentos++;
            try {
                return accion.get();
            } catch (RuntimeException excepcion) {
                ultimo = excepcion;
            }
        }
        FalloIntegracion fallo = registrarFallo(sesion, destino, operacion, tipo,
                descripcionSegura(ultimo), EstadoIntegracion.PENDIENTE, intentos);
        if (reintento != null) {
            reintentos.put(fallo.getId(), reintento);
        }
        auditoria.registrarEvento("INTEGRACION_FALLIDA",
                "sistema=" + destino + "; operacion=" + operacion + "; intentos=" + intentos,
                clock.instant());
        throw new IntegracionFallida("No se pudo completar " + operacion + " con " + destino,
                fallo.getId());
    }

    private FalloIntegracion registrarFallo(SesionIntegracion sesion, SistemaHospitalario destino,
                                            String operacion, TipoMensajeIntegracion tipo,
                                            String detalle, EstadoIntegracion estado, int intentos) {
        FalloIntegracion fallo = new FalloIntegracion(null, destino, operacion, tipo, detalle,
                clock.instant(), sesion.usuarioId(), intentos, estado);
        return fallos.save(fallo);
    }

    private void auditarAcceso(SesionIntegracion sesion, SistemaHospitalario destino,
                               String operacion) {
        auditoria.registrarAcceso(sesion.usuarioId(), RECURSO_INTEGRACION + destino,
                operacion, clock.instant());
    }

    private void rechazar(String usuarioId, SistemaHospitalario destino, String operacion,
                          MotivoRechazoIntegracion motivo) {
        String usuario = usuarioId == null || usuarioId.isBlank() ? "desconocido" : usuarioId;
        auditoria.registrarAcceso(usuario, RECURSO_INTEGRACION + destino, "RECHAZADO",
                clock.instant());
        auditoria.registrarEvento("INTEGRACION_RECHAZADA",
                "sistema=" + destino + "; operacion=" + operacion + "; motivo=" + motivo,
                clock.instant());
    }

    private String descripcionSegura(Throwable excepcion) {
        if (excepcion == null) {
            return "Error de comunicación con el sistema externo";
        }
        return "Error de comunicación con el sistema externo ("
                + excepcion.getClass().getSimpleName() + ")";
    }
}
