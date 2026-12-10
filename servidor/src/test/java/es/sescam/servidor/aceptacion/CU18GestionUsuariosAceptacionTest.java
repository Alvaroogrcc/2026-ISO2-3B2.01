package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.repository.UsuarioRepositoryMemoria;
import es.sescam.servidor.seguridad.ControlAccesoBasico;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.GestionUsuariosServiceImpl;

/**
 * Aceptación CU-18: gestión de usuarios y roles.
 */
class CU18GestionUsuariosAceptacionTest {

    private AuditoriaStub auditoria;
    private GestionUsuariosServiceImpl servicio;
    private Usuario admin;
    private Usuario medico;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        auditoria = new AuditoriaStub();
        servicio = new GestionUsuariosServiceImpl(new UsuarioRepositoryMemoria(),
                new ControlAccesoBasico(auditoria), auditoria);
        admin = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-18-01 - Crear un usuario con un rol")
    void crearUsuario() {
        Usuario creado = servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno",
                EnumSet.of(Rol.MEDICO));

        assertNotNull(creado);
        assertTrue(creado.isActivo());
        assertEquals(Set.of(Rol.MEDICO), creado.getRoles());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("USUARIO_CREADO")));
    }

    @Test
    @DisplayName("TC-CU-18-02 - Crear un usuario con varios roles")
    void crearUsuarioVariosRoles() {
        Usuario creado = servicio.crearUsuario(admin, "u2", "medico2", "Medico Dos",
                EnumSet.of(Rol.MEDICO, Rol.ADMINISTRATIVO));

        assertEquals(Set.of(Rol.MEDICO, Rol.ADMINISTRATIVO), creado.getRoles());
    }

    @Test
    @DisplayName("TC-CU-18-03 - Crear con id nulo")
    void crearIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, null,
                "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-04 - Crear con id en blanco")
    void crearIdBlanco() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, " ",
                "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-05 - Crear con nombre de usuario nulo")
    void crearLoginNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                null, "Medico Uno", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-06 - Crear con nombre de usuario en blanco")
    void crearLoginBlanco() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                " ", "Medico Uno", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-07 - Crear con id duplicado")
    void crearIdDuplicado() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                "medico2", "Medico Dos", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-08 - Crear con nombre de usuario duplicado")
    void crearLoginDuplicado() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u2",
                "medico1", "Medico Dos", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-09 - Crear con roles vacíos")
    void crearRolesVacios() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                "medico1", "Medico Uno", EnumSet.noneOf(Rol.class)));
    }

    @Test
    @DisplayName("TC-CU-18-10 - Crear con roles nulos")
    void crearRolesNulos() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                "medico1", "Medico Uno", null));
    }

    @Test
    @DisplayName("TC-CU-18-11 - Crear con un rol nulo")
    void crearRolNulo() {
        Set<Rol> roles = new HashSet<>();
        roles.add(null);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearUsuario(admin, "u1",
                "medico1", "Medico Uno", roles));
    }

    @Test
    @DisplayName("TC-CU-18-12 - Asignar varios roles a un usuario")
    void asignarRoles() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        Usuario actualizado = servicio.asignarRoles(admin, "u1",
                EnumSet.of(Rol.MEDICO, Rol.ADMINISTRATIVO));

        assertEquals(Set.of(Rol.MEDICO, Rol.ADMINISTRATIVO), actualizado.getRoles());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("USUARIO_ROLES_ASIGNADOS")));
    }

    @Test
    @DisplayName("TC-CU-18-13 - Asignar roles a un usuario inexistente")
    void asignarRolesInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.asignarRoles(admin, "999",
                EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-14 - Asignar roles vacíos")
    void asignarRolesVacios() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarRoles(admin, "u1",
                EnumSet.noneOf(Rol.class)));
    }

    @Test
    @DisplayName("TC-CU-18-15 - Asignar roles con id nulo")
    void asignarRolesIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.asignarRoles(admin, null,
                EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-16 - Desactivar un usuario")
    void desactivarUsuario() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        servicio.desactivarUsuario(admin, "u1");

        assertFalse(servicio.obtenerUsuario(admin, "u1").isActivo());
        assertEquals(Set.of(Rol.MEDICO), servicio.obtenerUsuario(admin, "u1").getRoles());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("USUARIO_DESACTIVADO")));
    }

    @Test
    @DisplayName("TC-CU-18-17 - Desactivar dos veces no duplica eventos")
    void desactivarDosVeces() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));
        servicio.desactivarUsuario(admin, "u1");

        servicio.desactivarUsuario(admin, "u1");

        assertFalse(servicio.obtenerUsuario(admin, "u1").isActivo());
        assertEquals(1L, auditoria.getEventos().stream()
                .filter(e -> e.contains("USUARIO_DESACTIVADO"))
                .count());
    }

    @Test
    @DisplayName("TC-CU-18-18 - Desactivar un usuario inexistente")
    void desactivarInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.desactivarUsuario(admin, "999"));
    }

    @Test
    @DisplayName("TC-CU-18-19 - Obtener un usuario existente")
    void obtenerUsuario() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertEquals("u1", servicio.obtenerUsuario(admin, "u1").getId());
    }

    @Test
    @DisplayName("TC-CU-18-20 - Obtener un usuario inexistente")
    void obtenerInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.obtenerUsuario(admin, "999"));
    }

    @Test
    @DisplayName("TC-CU-18-21 - Listar usuarios")
    void listarUsuarios() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));
        servicio.crearUsuario(admin, "u2", "adm1", "Administrativo Uno",
                EnumSet.of(Rol.ADMINISTRATIVO));

        List<Usuario> usuarios = servicio.listarUsuarios(admin);

        assertEquals(2, usuarios.size());
    }

    @Test
    @DisplayName("TC-CU-18-22 - El médico no crea usuarios")
    void medicoNoCrea() {
        assertThrows(AccesoDenegado.class, () -> servicio.crearUsuario(medico, "u1",
                "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO)));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("ACCESO_DENEGADO")));
    }

    @Test
    @DisplayName("TC-CU-18-23 - El médico no asigna roles")
    void medicoNoAsignaRoles() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertThrows(AccesoDenegado.class, () -> servicio.asignarRoles(medico, "u1",
                EnumSet.of(Rol.ADMINISTRATIVO)));
    }

    @Test
    @DisplayName("TC-CU-18-24 - El médico no desactiva usuarios")
    void medicoNoDesactiva() {
        servicio.crearUsuario(admin, "u1", "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO));

        assertThrows(AccesoDenegado.class, () -> servicio.desactivarUsuario(medico, "u1"));
    }

    @Test
    @DisplayName("TC-CU-18-25 - El médico no lista usuarios")
    void medicoNoLista() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarUsuarios(medico));
    }

    @Test
    @DisplayName("TC-CU-18-26 - El administrativo no gestiona usuarios")
    void administrativoNoLista() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarUsuarios(administrativo));
    }

    @Test
    @DisplayName("TC-CU-18-27 - Un administrador inactivo no gestiona")
    void administradorInactivo() {
        Usuario adminInactivo = new Usuario("admin-x", "admin-x", "Admin X",
                Set.of(Rol.ADMINISTRADOR_SISTEMA), false);

        assertThrows(AccesoDenegado.class, () -> servicio.crearUsuario(adminInactivo, "u1",
                "medico1", "Medico Uno", EnumSet.of(Rol.MEDICO)));
    }

    @Test
    @DisplayName("TC-CU-18-28 - Una sesión nula es rechazada")
    void sesionNula() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarUsuarios(null));
    }
}
