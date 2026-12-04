package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.integracion.MotivoRechazoIntegracion;
import es.sescam.servidor.integracion.ResultadoAutenticacion;
import es.sescam.servidor.integracion.ServicioSesionIntegracion;
import es.sescam.servidor.integracion.ServicioSesionIntegracionSSO;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.ServicioAutenticacionSSOMemoria;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Pruebas de la validación de sesiones SSO de la integración (CU-20,
 * RNF-SEG-03): caducidad, revocación y usuarios dados de baja.
 */
class ServicioSesionIntegracionSSOTest {

    private static final Instant AHORA = Instant.parse("2026-12-01T11:12:00Z");
    private static final Clock CLOCK = Clock.fixed(AHORA, ZoneOffset.UTC);

    private ServicioAutenticacionSSOMemoria sso;
    private ServicioSesionIntegracion sesiones;
    private Usuario activo;

    @BeforeEach
    void setUp() {
        sso = new ServicioAutenticacionSSOMemoria();
        sesiones = new ServicioSesionIntegracionSSO(sso, CLOCK);
        activo = new Usuario("u-med", "medico", "Médico Ficticio", EnumSet.of(Rol.MEDICO), true);
    }

    @Test
    void aceptaTokenValidoDeUsuarioActivo() {
        sso.registrarSesion("tok-valido", activo);

        ResultadoAutenticacion resultado = sesiones.validar("tok-valido");

        assertTrue(resultado.aceptada());
        assertEquals("u-med", resultado.sesion().orElseThrow().usuarioId());
        assertTrue(resultado.sesion().orElseThrow().tieneRol(Rol.MEDICO));
    }

    @Test
    void rechazaTokenAusente() {
        assertEquals(MotivoRechazoIntegracion.TOKEN_AUSENTE, sesiones.validar(null).motivo());
        assertEquals(MotivoRechazoIntegracion.TOKEN_AUSENTE, sesiones.validar("   ").motivo());
    }

    @Test
    void rechazaTokenCaducado() {
        sso.registrarSesion("tok-caducado", activo);
        sesiones.registrarIdentidad("tok-caducado", activo);
        sesiones.registrarCaducidad("tok-caducado", AHORA.minusSeconds(1));

        ResultadoAutenticacion resultado = sesiones.validar("tok-caducado");

        assertFalse(resultado.aceptada());
        assertEquals(MotivoRechazoIntegracion.TOKEN_CADUCADO, resultado.motivo());
        assertEquals("u-med", resultado.usuarioId());
    }

    @Test
    void rechazaTokenRevocado() {
        sso.registrarSesion("tok-revocado", activo);
        sesiones.registrarIdentidad("tok-revocado", activo);
        sso.revocarSesion("tok-revocado");

        ResultadoAutenticacion resultado = sesiones.validar("tok-revocado");

        assertFalse(resultado.aceptada());
        assertEquals(MotivoRechazoIntegracion.TOKEN_REVOCADO, resultado.motivo());
        assertEquals("u-med", resultado.usuarioId());
    }

    @Test
    void rechazaUsuarioDadoDeBaja() {
        Usuario inactivo = new Usuario("u-baja", "baja", "Usuario Ficticio",
                EnumSet.of(Rol.MEDICO), false);
        sso.registrarSesion("tok-baja", inactivo);
        sesiones.registrarIdentidad("tok-baja", inactivo);

        ResultadoAutenticacion resultado = sesiones.validar("tok-baja");

        assertFalse(resultado.aceptada());
        assertEquals(MotivoRechazoIntegracion.USUARIO_INACTIVO, resultado.motivo());
        assertEquals("u-baja", resultado.usuarioId());
    }

    @Test
    void rechazaTokenDesconocidoSinIdentidadRegistrada() {
        ResultadoAutenticacion resultado = sesiones.validar("tok-desconocido");

        assertFalse(resultado.aceptada());
        assertEquals(MotivoRechazoIntegracion.NO_AUTENTICADO, resultado.motivo());
    }
}
