package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import es.sescam.servidor.integracion.AntecedenteClinico;
import es.sescam.servidor.integracion.ContextoIntegracion;
import es.sescam.servidor.integracion.ConstructorMensajesIntegracion;
import es.sescam.servidor.integracion.EstadoIntegracion;
import es.sescam.servidor.integracion.FalloIntegracion;
import es.sescam.servidor.integracion.FalloIntegracionRepositoryMemoria;
import es.sescam.servidor.integracion.IntegracionFallida;
import es.sescam.servidor.integracion.OperacionAdmision;
import es.sescam.servidor.integracion.PoliticaReintentos;
import es.sescam.servidor.integracion.ProveedorAntecedentesHCEStub;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalaria;
import es.sescam.servidor.integracion.ServicioIntegracionHospitalariaImpl;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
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
 * Prueba de aceptación del CU-20 con los adaptadores en memoria y stubs de la
 * iteración: SSO, HCE, Admisión y RIS/PACS, validadores de esquema, auditoría y
 * política de reintentos.
 */
class IntegracionHospitalariaAceptacionTest {

    private static final Instant AHORA = Instant.parse("2026-12-04T10:07:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private AuditoriaStub auditoria;
    private ServicioHCEStub hce;
    private ProveedorAntecedentesHCEStub antecedentes;
    private ServicioAdmisionStub admision;
    private ServicioImagenesStub imagenes;
    private FalloIntegracionRepositoryMemoria fallos;
    private ServicioAutenticacionSSOMemoria sso;
    private ServicioSesionIntegracionSSO sesiones;
    private ServicioIntegracionHospitalaria integracion;

    private Usuario medico;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario pacienteUsuario;
    private Paciente paciente;
    private SolicitudPrueba solicitud;
    private InformeClinico informe;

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
        integracion = new ServicioIntegracionHospitalariaImpl(sesiones,
                new ValidadorEsquemaIntegracionCompuesto(), hce, antecedentes, admision, imagenes,
                auditoria, fallos, PoliticaReintentos.porDefecto(), CLOCK);

        medico = registrar("tok-med", new Usuario("u-med", "medico", "Médico Ficticio",
                EnumSet.of(Rol.MEDICO), true));
        administrativo = registrar("tok-adm", new Usuario("u-adm", "adm", "Adm Ficticio",
                EnumSet.of(Rol.ADMINISTRATIVO), true));
        administrador = registrar("tok-root", new Usuario("u-root", "root", "Root Ficticio",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA), true));
        pacienteUsuario = registrar("tok-pac", new Usuario("u-pac", "pac", "Pac Ficticio",
                "00000001A", EnumSet.of(Rol.PACIENTE), true));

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
    }

    @Test
    void flujoCompletoDeIntercambioConSsoHceAdmisionYRisPacs() {
        List<AntecedenteClinico> lista = integracion.obtenerAntecedentes(
                contexto("tok-med", medico), 1L);
        integracion.enviarSolicitud(contexto("tok-med", medico), solicitud);
        integracion.enviarInforme(contexto("tok-med", medico), informe);
        integracion.sincronizarPaciente(contexto("tok-adm", administrativo), paciente,
                OperacionAdmision.ALTA);
        integracion.sincronizarPaciente(contexto("tok-adm", administrativo), paciente,
                OperacionAdmision.MODIFICACION);
        List<ImagenMedica> estudio = integracion.listarImagenes(contexto("tok-med", medico),
                ConstructorMensajesIntegracion.estudioDICOM("1.2.3", "1.2.3.4", "1.2.3.4.5",
                        "RX"));

        assertEquals(2, lista.size());
        assertEquals(1, hce.getSolicitudesEnviadas().size());
        assertEquals(1, hce.getInformesEnviados().size());
        assertEquals(List.of("ALTA|1", "MODIFICACION|1"), admision.getSincronizaciones());
        assertEquals(3, estudio.size());

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("integracion:HCE")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("integracion:ADMISION")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("integracion:RIS_PACS")));
    }

    @Test
    void mensajeInvalidoSeRechazaSinDatosParcialesYSeRegistraElFallo() {
        SolicitudPrueba invalida = new SolicitudPrueba();

        assertThrows(ValidacionIncorrecta.class,
                () -> integracion.enviarSolicitud(contexto("tok-med", medico), invalida));

        assertTrue(hce.getSolicitudesEnviadas().isEmpty());
        assertEquals(1, fallos.findAll().size());
        assertEquals(EstadoIntegracion.FALLIDA, fallos.findAll().get(0).getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("RECHAZADO_ESQUEMA")));
    }

    @Test
    void falloDeComunicacionSeRegistraYSeResuelveAlReintentar() {
        antecedentes.programarFallos(3);

        IntegracionFallida fallo = assertThrows(IntegracionFallida.class,
                () -> integracion.obtenerAntecedentes(contexto("tok-med", medico), 1L));
        FalloIntegracion registrado = fallos.findById(fallo.getFalloId()).orElseThrow();
        assertEquals(EstadoIntegracion.PENDIENTE, registrado.getEstado());
        assertEquals(3, registrado.getIntentos());

        antecedentes.programarFallos(0);
        FalloIntegracion resuelto = integracion.reintentar(contexto("tok-root", administrador),
                registrado.getId());

        assertEquals(EstadoIntegracion.RESUELTA, resuelto.getEstado());
        assertEquals(2, integracion.obtenerAntecedentes(contexto("tok-med", medico), 1L).size());
    }

    @Test
    void rechazaTokensCaducadosRevocadosYUsuariosInactivosDejandoRastro() {
        Usuario caducado = new Usuario("u-cad", "cad", "Cad Ficticio",
                EnumSet.of(Rol.MEDICO), true);
        sso.registrarSesion("tok-cad", caducado);
        sesiones.registrarIdentidad("tok-cad", caducado);
        sesiones.registrarCaducidad("tok-cad", AHORA.minusSeconds(60));

        Usuario revocado = new Usuario("u-rev", "rev", "Rev Ficticio",
                EnumSet.of(Rol.MEDICO), true);
        sso.registrarSesion("tok-rev", revocado);
        sesiones.registrarIdentidad("tok-rev", revocado);
        sso.revocarSesion("tok-rev");

        Usuario inactivo = new Usuario("u-baja", "baja", "Baja Ficticia",
                EnumSet.of(Rol.MEDICO), false);
        sso.registrarSesion("tok-baja", inactivo);
        sesiones.registrarIdentidad("tok-baja", inactivo);

        assertThrows(AccesoDenegado.class,
                () -> integracion.obtenerAntecedentes(contexto("tok-cad", caducado), 1L));
        assertThrows(AccesoDenegado.class,
                () -> integracion.obtenerAntecedentes(contexto("tok-rev", revocado), 1L));
        assertThrows(AccesoDenegado.class,
                () -> integracion.obtenerAntecedentes(contexto("tok-baja", inactivo), 1L));

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("TOKEN_CADUCADO")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("TOKEN_REVOCADO")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("USUARIO_INACTIVO")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.startsWith("ACCESO|") && evento.contains("u-cad")));
    }

    @Test
    void soloElAdministradorGestionaLosFallosYElPacienteNoAccedeADatosClinicos() {
        assertThrows(AccesoDenegado.class,
                () -> integracion.consultarFallos(contexto("tok-med", medico)));
        assertThrows(AccesoDenegado.class,
                () -> integracion.obtenerAntecedentes(contexto("tok-pac", pacienteUsuario), 1L));

        assertEquals(List.of(), integracion.consultarFallos(contexto("tok-root", administrador)));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(evento -> evento.contains("SIN_PERMISO")));
    }

    private ContextoIntegracion contexto(String token, Usuario usuario) {
        return new ContextoIntegracion(token, usuario);
    }

    private Usuario registrar(String token, Usuario usuario) {
        sso.registrarSesion(token, usuario);
        sesiones.registrarIdentidad(token, usuario);
        return usuario;
    }
}
