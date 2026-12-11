package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.ConstructorMensajesIntegracion;
import es.sescam.servidor.integracion.ContextoIntegracion;
import es.sescam.servidor.integracion.EstadoIntegracion;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.FalloIntegracionRepositoryMemoria;
import es.sescam.servidor.integracion.IntegracionFallida;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.PoliticaReintentos;
import es.sescam.servidor.integracion.ProveedorAntecedentesHCEStub;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalariaImpl;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
import es.sescam.servidor.integracion.TipoMensajeIntegracion;
import es.sescam.servidor.integracion.ValidadorEsquemaIntegracionCompuesto;
import es.sescam.servidor.integracion.stubs.admision.ServicioAdmisionStub;
import es.sescam.servidor.integracion.stubs.hce.ServicioHCEStub;
import es.sescam.servidor.integracion.stubs.imagenes.ServicioImagenesStub;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.ServicioAutenticacionSSOMemoria;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Aceptación CU-20: integración con los sistemas hospitalarios.
 */
class CU20IntegracionHospitalariaAceptacionTest {

    private static final Instant AHORA = Instant.parse("2026-11-29T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private ServicioAutenticacionSSOMemoria sso;
    private ServicioSesionIntegracionSSO sesiones;
    private ServicioHCEStub hce;
    private ProveedorAntecedentesHCEStub proveedor;
    private ServicioAdmisionStub admision;
    private ServicioImagenesStub imagenes;
    private AuditoriaStub auditoria;
    private FalloIntegracionRepositoryMemoria fallos;
    private ServicioIntegracionHospitalariaImpl servicio;
    private Usuario administrador;
    private Usuario medico;
    private Usuario administrativo;
    private Paciente paciente;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        sso = new ServicioAutenticacionSSOMemoria();
        sesiones = new ServicioSesionIntegracionSSO(sso, CLOCK);
        hce = new ServicioHCEStub();
        proveedor = new ProveedorAntecedentesHCEStub();
        admision = new ServicioAdmisionStub();
        imagenes = new ServicioImagenesStub();
        auditoria = new AuditoriaStub();
        fallos = new FalloIntegracionRepositoryMemoria();
        servicio = new ServicioIntegracionHospitalariaImpl(sesiones,
                new ValidadorEsquemaIntegracionCompuesto(), hce, proveedor, admision, imagenes,
                auditoria, fallos, PoliticaReintentos.porDefecto(), CLOCK);

        administrador = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);
        sso.registrarSesion("t-admin", administrador);
        sso.registrarSesion("t-med", medico);
        sso.registrarSesion("t-adm", administrativo);

        paciente = SoporteAceptacion.paciente(1L, "00000001A");
        doctor = SoporteAceptacion.doctor(2L, "00000002B");
    }

    @Test
    @DisplayName("TC-CU-20-01 - Un contexto nulo es rechazado")
    void contextoNulo() {
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(null, 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("TOKEN_AUSENTE")));
    }

    @Test
    @DisplayName("TC-CU-20-02 - Un token en blanco es rechazado")
    void tokenEnBlanco() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerAntecedentes(new ContextoIntegracion(" ", medico), 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("TOKEN_AUSENTE")));
    }

    @Test
    @DisplayName("TC-CU-20-03 - Un token desconocido es rechazado")
    void tokenDesconocido() {
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                new ContextoIntegracion("t-desconocido", medico), 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("NO_AUTENTICADO")));
    }

    @Test
    @DisplayName("TC-CU-20-04 - Un token caducado es rechazado")
    void tokenCaducado() {
        sesiones.registrarIdentidad("t-cad", medico);
        sesiones.registrarCaducidad("t-cad", AHORA.minusSeconds(1));

        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                new ContextoIntegracion("t-cad", medico), 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("TOKEN_CADUCADO")));
    }

    @Test
    @DisplayName("TC-CU-20-05 - Un token revocado es rechazado")
    void tokenRevocado() {
        sesiones.registrarIdentidad("t-rev", medico);

        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                new ContextoIntegracion("t-rev", medico), 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("TOKEN_REVOCADO")));
    }

    @Test
    @DisplayName("TC-CU-20-06 - Un usuario inactivo es rechazado")
    void usuarioInactivo() {
        Usuario inactivo = new Usuario("inact-1", "inact-1", "Usuario Inactivo",
                java.util.Set.of(Rol.MEDICO), false);
        sesiones.registrarIdentidad("t-inact", inactivo);

        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                new ContextoIntegracion("t-inact", inactivo), 1L));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("USUARIO_INACTIVO")));
    }

    @Test
    @DisplayName("TC-CU-20-07 - Un rol insuficiente es rechazado")
    void rolInsuficiente() {
        assertThrows(AccesoDenegado.class, () -> servicio.enviarSolicitud(
                contexto("t-adm"), solicitudValida()));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("SIN_PERMISO")));
    }

    @Test
    @DisplayName("TC-CU-20-08 - El médico obtiene antecedentes")
    void obtenerAntecedentes() {
        List<AntecedenteClinico> antecedentes = servicio.obtenerAntecedentes(
                contexto("t-med"), 1L);

        assertEquals(2, antecedentes.size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("CONSULTAR_ANTECEDENTES")));
    }

    @Test
    @DisplayName("TC-CU-20-09 - Identificador de paciente nulo")
    void pacienteIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerAntecedentes(contexto("t-med"), null));
    }

    @Test
    @DisplayName("TC-CU-20-10 - Enviar una solicitud válida")
    void enviarSolicitudValida() {
        servicio.enviarSolicitud(contexto("t-med"), solicitudValida());

        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ENVIAR_SOLICITUD")));
    }

    @Test
    @DisplayName("TC-CU-20-11 - Enviar una solicitud nula")
    void enviarSolicitudNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarSolicitud(contexto("t-med"), null));
    }

    @Test
    @DisplayName("TC-CU-20-12 - Solicitud con esquema inválido")
    void solicitudEsquemaInvalido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarSolicitud(contexto("t-med"), new SolicitudPrueba()));

        assertEquals(1, fallos.findAll().size());
        assertEquals(EstadoIntegracion.FALLIDA, fallos.findAll().get(0).getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("INTEGRACION_RECHAZADA")));
    }

    @Test
    @DisplayName("TC-CU-20-13 - Enviar un informe válido")
    void enviarInformeValido() {
        servicio.enviarInforme(contexto("t-med"), informeValido());

        assertEquals(1, hce.getInformesEnviados().size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("ENVIAR_INFORME")));
    }

    @Test
    @DisplayName("TC-CU-20-14 - Enviar un informe nulo")
    void enviarInformeNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarInforme(contexto("t-med"), null));
    }

    @Test
    @DisplayName("TC-CU-20-15 - Informe con esquema inválido")
    void informeEsquemaInvalido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarInforme(contexto("t-med"), new InformeClinico()));

        assertEquals(1, fallos.findAll().size());
        assertEquals(EstadoIntegracion.FALLIDA, fallos.findAll().get(0).getEstado());
    }

    @Test
    @DisplayName("TC-CU-20-16 - Fallo de la HCE tras agotar reintentos")
    void falloHceTrasReintentos() {
        proveedor.programarFallos(3);

        assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("t-med"), 1L));

        assertEquals(1, fallos.findAll().size());
        FalloIntegracion fallo = fallos.findAll().get(0);
        assertEquals(EstadoIntegracion.PENDIENTE, fallo.getEstado());
        assertEquals(3, fallo.getIntentos());
    }

    @Test
    @DisplayName("TC-CU-20-17 - Recuperación tras fallos transitorios")
    void recuperacionTrasFallos() {
        proveedor.programarFallos(2);

        List<AntecedenteClinico> antecedentes = servicio.obtenerAntecedentes(
                contexto("t-med"), 1L);

        assertEquals(2, antecedentes.size());
        assertTrue(fallos.findAll().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-20-18 - Sincronizar el alta de un paciente")
    void sincronizarAlta() {
        servicio.sincronizarPaciente(contexto("t-adm"), paciente, OperacionAdmision.ALTA);

        assertEquals(List.of("ALTA|1"), admision.getSincronizaciones());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("SINCRONIZAR_ALTA")));
    }

    @Test
    @DisplayName("TC-CU-20-19 - Sincronizar modificación y baja")
    void sincronizarModificacionYBaja() {
        servicio.sincronizarPaciente(contexto("t-adm"), paciente,
                OperacionAdmision.MODIFICACION);
        servicio.sincronizarPaciente(contexto("t-adm"), paciente, OperacionAdmision.BAJA);

        assertEquals(List.of("MODIFICACION|1", "BAJA|1"), admision.getSincronizaciones());
    }

    @Test
    @DisplayName("TC-CU-20-20 - Sincronizar un paciente nulo")
    void sincronizarPacienteNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.sincronizarPaciente(
                contexto("t-adm"), null, OperacionAdmision.ALTA));
    }

    @Test
    @DisplayName("TC-CU-20-21 - Sincronizar sin operación")
    void sincronizarSinOperacion() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.sincronizarPaciente(
                contexto("t-adm"), paciente, null));
    }

    @Test
    @DisplayName("TC-CU-20-22 - Listar imágenes de un estudio")
    void listarImagenes() {
        List<ImagenMedica> resultado = servicio.listarImagenes(contexto("t-med"),
                ConstructorMensajesIntegracion.estudioDICOM("1.2.3", "1.2.3.4", "1.2.3.4.5", "CT"));

        assertEquals(3, resultado.size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("LISTAR_IMAGENES")));
    }

    @Test
    @DisplayName("TC-CU-20-23 - Listar imágenes sin mensaje")
    void listarImagenesSinMensaje() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarImagenes(contexto("t-med"), null));
    }

    @Test
    @DisplayName("TC-CU-20-24 - Mensaje DICOM incompleto")
    void mensajeDicomIncompleto() {
        MensajeIntegracion mensaje = new MensajeIntegracion(TipoMensajeIntegracion.DICOM,
                "2024e", "StudyInstanceUID=1.2.3");

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarImagenes(contexto("t-med"), mensaje));
        assertEquals(1, fallos.findAll().size());
        assertEquals(EstadoIntegracion.FALLIDA, fallos.findAll().get(0).getEstado());
    }

    @Test
    @DisplayName("TC-CU-20-25 - El administrador consulta los fallos")
    void consultarFallos() {
        registrarFalloDeEsquema();

        assertEquals(1, servicio.consultarFallos(contexto("t-admin")).size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("CONSULTAR_FALLOS")));
    }

    @Test
    @DisplayName("TC-CU-20-26 - El médico no consulta los fallos")
    void medicoNoConsultaFallos() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarFallos(contexto("t-med")));
    }

    @Test
    @DisplayName("TC-CU-20-27 - Reintentar con identificador nulo")
    void reintentarIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(contexto("t-admin"), null));
    }

    @Test
    @DisplayName("TC-CU-20-28 - Reintentar un fallo inexistente")
    void reintentarInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.reintentar(contexto("t-admin"), 999L));
    }

    @Test
    @DisplayName("TC-CU-20-29 - Reintentar un fallo sin operación")
    void reintentarFalloNoReintentable() {
        registrarFalloDeEsquema();
        Long falloId = fallos.findAll().get(0).getId();

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reintentar(contexto("t-admin"), falloId));
    }

    @Test
    @DisplayName("TC-CU-20-30 - Reintentar un fallo de la HCE")
    void reintentarFalloHce() {
        proveedor.programarFallos(3);
        IntegracionFallida excepcion = assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("t-med"), 1L));

        FalloIntegracion reintentado = servicio.reintentar(contexto("t-admin"),
                excepcion.getFalloId());

        assertEquals(EstadoIntegracion.RESUELTA, reintentado.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("INTEGRACION_REINTENTADA")));
    }

    @Test
    @DisplayName("TC-CU-20-31 - Reintentar todos los pendientes")
    void reintentarPendientes() {
        proveedor.programarFallos(3);
        assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("t-med"), 1L));

        assertEquals(1, servicio.reintentarPendientes(contexto("t-admin")));
        assertEquals(EstadoIntegracion.RESUELTA, fallos.findAll().get(0).getEstado());
    }

    private ContextoIntegracion contexto(String token) {
        Usuario usuario = switch (token) {
            case "t-admin" -> administrador;
            case "t-adm" -> administrativo;
            default -> medico;
        };
        return new ContextoIntegracion(token, usuario);
    }

    private SolicitudPrueba solicitudValida() {
        TipoPrueba tipo = new TipoPrueba(1L, "Radiografía de tórax", null, "Sala RX-1", 10,
                null, false, false, null, Prioridad.ORDINARIA, true);
        return new SolicitudPrueba(10L, Instant.parse("2026-11-10T10:00:00Z"),
                Prioridad.ORDINARIA, "indicación", "justificación", EstadoSolicitud.PENDIENTE,
                paciente, doctor, tipo, false, null, false, false, "v1", "validador");
    }

    private InformeClinico informeValido() {
        return new InformeClinico(1L, Instant.parse("2026-11-20T10:00:00Z"), "contenido",
                "Conclusión", EstadoInforme.FIRMADO, solicitudValida(), paciente, doctor);
    }

    private void registrarFalloDeEsquema() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarSolicitud(contexto("t-med"), new SolicitudPrueba()));
    }
}
