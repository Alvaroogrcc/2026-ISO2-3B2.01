package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.admision.ServicioAdmisionStub;
import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.hce.ServicioHCEStub;
import es.sescam.servidor.imagenes.ServicioImagenesStub;
import es.sescam.servidor.integracion.ContextoIntegracion;
import es.sescam.servidor.integracion.ConstructorMensajesIntegracion;
import es.sescam.servidor.integracion.EstadoIntegracion;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.FalloIntegracionRepositoryMemoria;
import es.sescam.servidor.integracion.IntegracionFallida;
import es.sescam.servidor.integracion.MensajeIntegracion;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.PoliticaReintentos;
import es.sescam.servidor.integracion.ProveedorAntecedentesHCEStub;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalaria;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalariaImpl;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
import es.sescam.servidor.integracion.TipoMensajeIntegracion;
import es.sescam.servidor.integracion.ValidadorEsquemaIntegracionCompuesto;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.ServicioAutenticacionSSOMemoria;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Pruebas de la fachada de integración hospitalaria (CU-20): validación de
 * esquemas, auditoría, rechazo de sesiones y reintentos.
 */
class ServicioIntegracionHospitalariaImplTest {

    private static final Instant AHORA = Instant.parse("2026-12-02T09:14:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private AuditoriaStub auditoria;
    private ServicioHCEStub hce;
    private ProveedorAntecedentesHCEStub antecedentes;
    private ServicioAdmisionStub admision;
    private ServicioImagenesStub imagenes;
    private FalloIntegracionRepositoryMemoria fallos;
    private ServicioSesionIntegracionSSO sesiones;
    private ServicioAutenticacionSSOMemoria sso;
    private ServicioIntegracionHospitalaria servicio;

    private Usuario medico;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario pacienteUsuario;

    private Paciente paciente;
    private SolicitudPrueba solicitud;
    private InformeClinico informe;
    private MensajeIntegracion mensajeDicom;

    @BeforeEach
    void setUp() {
        auditoria = new AuditoriaStub();
        hce = new ServicioHCEStub();
        antecedentes = new ProveedorAntecedentesHCEStub();
        admision = new ServicioAdmisionStub();
        imagenes = new ServicioImagenesStub();
        fallos = new FalloIntegracionRepositoryMemoria();
        sso = new ServicioAutenticacionSSOMemoria();
        sesiones = new ServicioSesionIntegracionSSO(sso, CLOCK);
        servicio = new ServicioIntegracionHospitalariaImpl(sesiones,
                new ValidadorEsquemaIntegracionCompuesto(), hce, antecedentes, admision, imagenes,
                auditoria, fallos, PoliticaReintentos.porDefecto(), CLOCK);

        medico = new Usuario("u-med", "medico", "Médico Ficticio", EnumSet.of(Rol.MEDICO), true);
        administrativo = new Usuario("u-adm", "adm", "Adm Ficticio",
                EnumSet.of(Rol.ADMINISTRATIVO), true);
        administrador = new Usuario("u-root", "root", "Root Ficticio",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA), true);
        pacienteUsuario = new Usuario("u-pac", "pac", "Pac Ficticio", "00000001A",
                EnumSet.of(Rol.PACIENTE), true);
        registrar("tok-med", medico);
        registrar("tok-adm", administrativo);
        registrar("tok-root", administrador);
        registrar("tok-pac", pacienteUsuario);

        paciente = new Paciente(1L, "Ana", "Lopez", "00000001A", LocalDate.of(1990, 1, 1),
                "600000001", "paciente@example.invalid", "Calle 1", "HC1");
        Doctor doctor = new Doctor(1L, "Marta", "Ruiz", "00000003C", "COL-1", "Radiología",
                "600000003", "medico@example.invalid");
        TipoPrueba tipoPrueba = new TipoPrueba(1L, "Radiografía", Modalidad.RX, "Sala 1", 15,
                "Ninguna", false, false, "Ninguno", Prioridad.ORDINARIA, false);

        solicitud = new SolicitudPrueba();
        solicitud.setId(1L);
        solicitud.setFechaSolicitud(AHORA);
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipoPrueba);

        informe = new InformeClinico();
        informe.setId(1L);
        informe.setFecha(AHORA);
        informe.setPaciente(paciente);
        informe.setDoctor(doctor);
        informe.setConclusion("Sin hallazgos significativos");

        mensajeDicom = ConstructorMensajesIntegracion.estudioDICOM("1.2.3", "1.2.3.4",
                "1.2.3.4.5", "RX");
    }

    @Test
    void consultaAntecedentesYLosAudita() {
        List<es.sescam.servidor.integracion.AntecedenteClinico> resultado =
                servicio.obtenerAntecedentes(contexto("tok-med", medico), 1L);

        assertEquals(2, resultado.size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.startsWith("ACCESO|")
                        && evento.contains("integracion:HCE")
                        && evento.contains("CONSULTAR_ANTECEDENTES")));
    }

    @Test
    void enviaSolicitudEInformeALaHce() {
        servicio.enviarSolicitud(contexto("tok-med", medico), solicitud);
        servicio.enviarInforme(contexto("tok-med", medico), informe);

        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertEquals(1, hce.getInformesEnviados().size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("ENVIAR_SOLICITUD")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("ENVIAR_INFORME")));
    }

    @Test
    void sincronizaAltasModificacionesYBajasConAdmision() {
        servicio.sincronizarPaciente(contexto("tok-adm", administrativo), paciente,
                OperacionAdmision.ALTA);
        servicio.sincronizarPaciente(contexto("tok-adm", administrativo), paciente,
                OperacionAdmision.MODIFICACION);
        servicio.sincronizarPaciente(contexto("tok-adm", administrativo), paciente,
                OperacionAdmision.BAJA);

        assertEquals(List.of("ALTA|1", "MODIFICACION|1", "BAJA|1"),
                admision.getSincronizaciones());
    }

    @Test
    void listaImagenesDelEstudioSoloTrasValidarElMensajeDicom() {
        List<ImagenMedica> resultado = servicio.listarImagenes(contexto("tok-med", medico),
                mensajeDicom);

        assertEquals(3, resultado.size());
        assertTrue(resultado.stream().allMatch(imagen -> "1.2.3".equals(imagen.getEstudioId())));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("integracion:RIS_PACS")
                        && evento.contains("LISTAR_IMAGENES")));
    }

    @Test
    void rechazaMensajeInvalidoSinProcesarNadaYPersisteElFallo() {
        SolicitudPrueba incompleta = new SolicitudPrueba();

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.enviarSolicitud(contexto("tok-med", medico), incompleta));

        assertTrue(hce.getSolicitudesEnviadas().isEmpty());
        List<FalloIntegracion> registrados = fallos.findAll();
        assertEquals(1, registrados.size());
        assertEquals(EstadoIntegracion.FALLIDA, registrados.get(0).getEstado());
        assertEquals(TipoMensajeIntegracion.HL7, registrados.get(0).getTipoMensaje());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECHAZADO_ESQUEMA")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INTEGRACION_RECHAZADA")));
    }

    @Test
    void registraElFalloTrasAgotarLosReintentosYPermiteReintentarlo() {
        antecedentes.programarFallos(3);

        IntegracionFallida fallo = assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("tok-med", medico), 1L));
        assertNotNull(fallo.getFalloId());

        List<FalloIntegracion> pendientes = fallos.findPendientes();
        assertEquals(1, pendientes.size());
        FalloIntegracion registrado = pendientes.get(0);
        assertEquals(3, registrado.getIntentos());
        assertEquals(EstadoIntegracion.PENDIENTE, registrado.getEstado());

        antecedentes.programarFallos(0);
        FalloIntegracion resuelto = servicio.reintentar(contexto("tok-root", administrador),
                registrado.getId());

        assertEquals(EstadoIntegracion.RESUELTA, resuelto.getEstado());
        assertTrue(fallos.findPendientes().isEmpty());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INTEGRACION_REINTENTADA")));
    }

    @Test
    void unReintentoQueVuelveAFallarDejaElFalloComoFallido() {
        antecedentes.programarFallos(4);
        assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("tok-med", medico), 1L));
        FalloIntegracion registrado = fallos.findPendientes().get(0);

        FalloIntegracion actualizado = servicio.reintentar(contexto("tok-root", administrador),
                registrado.getId());

        assertEquals(EstadoIntegracion.FALLIDA, actualizado.getEstado());
        assertTrue(fallos.findPendientes().isEmpty());
    }

    @Test
    void reintentaTodosLosPendientes() {
        antecedentes.programarFallos(3);
        assertThrows(IntegracionFallida.class,
                () -> servicio.obtenerAntecedentes(contexto("tok-med", medico), 1L));
        antecedentes.programarFallos(0);

        int resueltos = servicio.reintentarPendientes(contexto("tok-root", administrador));

        assertEquals(1, resueltos);
        assertTrue(fallos.findPendientes().isEmpty());
    }

    @Test
    void rechazaYAuditaElTokenRevocado() {
        Usuario medicoRevocado = new Usuario("u-rev", "rev", "Rev Ficticio",
                EnumSet.of(Rol.MEDICO), true);
        sso.registrarSesion("tok-rev", medicoRevocado);
        sesiones.registrarIdentidad("tok-rev", medicoRevocado);
        sso.revocarSesion("tok-rev");

        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                contexto("tok-rev", medicoRevocado), 1L));

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INTEGRACION_RECHAZADA")
                        && evento.contains("TOKEN_REVOCADO")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.startsWith("ACCESO|") && evento.contains("u-rev")));
    }

    @Test
    void rechazaYAuditaElUsuarioSinRolSuficiente() {
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerAntecedentes(
                contexto("tok-pac", pacienteUsuario), 1L));

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("INTEGRACION_RECHAZADA")
                        && evento.contains("SIN_PERMISO")));
    }

    @Test
    void soloUnAdministradorPuedeConsultarYReintentarFallos() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.consultarFallos(contexto("tok-med", medico)));
        assertEquals(List.of(), servicio.consultarFallos(contexto("tok-root", administrador)));
    }

    private ContextoIntegracion contexto(String token, Usuario usuario) {
        return new ContextoIntegracion(token, usuario);
    }

    private void registrar(String token, Usuario usuario) {
        sso.registrarSesion(token, usuario);
        sesiones.registrarIdentidad(token, usuario);
    }
}
