package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.repository.UsuarioRepositoryMemoria;
import es.sescam.servidor.seguridad.ControlAccesoBasico;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.GestionUsuariosServiceImpl;

/**
 * Aceptación CU-18: gestión de usuarios y roles por el administrador del sistema.
 */
class CU18GestionUsuariosAceptacionTest {

    private GestionUsuariosServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Usuario admin;

    @BeforeEach
    void setUp() {
        auditoria = new AuditoriaStub();
        servicio = new GestionUsuariosServiceImpl(new UsuarioRepositoryMemoria(),
                new ControlAccesoBasico(auditoria), auditoria);
        admin = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRADOR_SISTEMA);
    }

    @Test
    void adminCreaUsuarioAsignaRolesYDesactiva() {
        Usuario creado = servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));
        assertNotNull(creado);
        assertTrue(creado.isActivo());
        assertTrue(creado.tieneRol(Rol.MEDICO));

        Usuario actualizado = servicio.asignarRoles(admin, "u1", EnumSet.of(Rol.MEDICO, Rol.ADMINISTRATIVO));
        assertEquals(Set.of(Rol.MEDICO, Rol.ADMINISTRATIVO), actualizado.getRoles());

        servicio.desactivarUsuario(admin, "u1");
        assertFalse(servicio.obtenerUsuario(admin, "u1").isActivo());
        assertEquals(1, servicio.listarUsuarios(admin).size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("USUARIO_CREADO")));
    }

    @Test
    void soloElAdministradorGestionaUsuarios() {
        Usuario medico = SoporteAceptacion.usuario("m1", Rol.MEDICO);
        assertThrows(AccesoDenegado.class,
                () -> servicio.crearUsuario(medico, "u2", "u2", "U2", EnumSet.of(Rol.PACIENTE)));
        assertThrows(AccesoDenegado.class, () -> servicio.listarUsuarios(medico));
    }
}
