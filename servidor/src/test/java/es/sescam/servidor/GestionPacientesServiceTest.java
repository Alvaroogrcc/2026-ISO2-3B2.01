package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.admision.ServicioAdmisionStub;
import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.PacienteService;
import es.sescam.servidor.service.PacienteServiceImpl;

class GestionPacientesServiceTest {

    private PacienteRepositoryMemoria repositorio;
    private AuditoriaStub auditoria;
    private ServicioAdmisionStub admision;
    private PacienteService servicio;
    private Usuario administrativo;
    private Usuario medico;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        repositorio = new PacienteRepositoryMemoria();
        auditoria = new AuditoriaStub();
        admision = new ServicioAdmisionStub();
        servicio = new PacienteServiceImpl(repositorio, auditoria, admision);
        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        administrador = new Usuario("sys-1", "sys", "Sys", EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
    }

    @Test
    void altaNormalNormalizaDatosAuditaYSincroniza() {
        Paciente paciente = paciente(null, "  Ana ", " López ", " 12345678A ", null, " HC-1 ");

        Paciente guardado = servicio.crear(administrativo, paciente);

        assertNotNull(guardado.getId());
        assertEquals("Ana", guardado.getNombre());
        assertEquals("López", guardado.getApellidos());
        assertEquals("12345678A", guardado.getDni());
        assertEquals("HC-1", guardado.getNumeroHistoriaClinica());
        assertTrue(guardado.estaActivo());
        assertEquals(List.of("ALTA|" + guardado.getId()), admision.getSincronizaciones());
        assertTrue(auditoria.getEventos().get(0).contains("ALTA"));
    }

    @Test
    void altaSinHistoriaClinicaLaDejaNula() {
        Paciente guardado = servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "1", null, "   "));

        assertNull(guardado.getNumeroHistoriaClinica());
    }

    @Test
    void altaRechazaDniYHistoriaClinicaDuplicados() {
        servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "123", null, "HC-1"));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, paciente(null, "Luis", "Perez", "123", null, "HC-2")));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, paciente(null, "Luis", "Perez", "456", null, "HC-1")));
        assertEquals(1, repositorio.findAll().size());
        assertEquals(1, admision.getSincronizaciones().size());
    }

    @Test
    void altaValidaDatosObligatoriosYFechaFutura() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, paciente(null, " ", "Lopez", "1", null, null)));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, paciente(null, "Ana", null, "1", null, null)));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "  ", null, null)));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo,
                        paciente(null, "Ana", "Lopez", "1", LocalDate.now().plusDays(1), null)));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void escrituraSoloPermiteAdministrativo() {
        Paciente datos = paciente(null, "Ana", "Lopez", "1", null, null);

        assertThrows(AccesoDenegado.class, () -> servicio.crear(medico, datos));
        assertThrows(AccesoDenegado.class, () -> servicio.crear(administrador, datos));
        assertThrows(AccesoDenegado.class, () -> servicio.crear(null, datos));
        Paciente guardado = servicio.crear(administrativo, datos);
        assertThrows(AccesoDenegado.class, () -> servicio.actualizar(medico, guardado.getId(), datos));
        assertThrows(AccesoDenegado.class, () -> servicio.darDeBaja(medico, guardado.getId()));
        assertTrue(auditoria.getEventos().size() == 1);
    }

    @Test
    void actualizarNormalCopiaDatosAuditaYSincroniza() {
        Paciente guardado = servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "123", null, "HC-1"));
        Paciente datos = new Paciente(null, " Ana2 ", " Lopez2 ", " 123 ", LocalDate.of(1990, 1, 1),
                "600", "a@b.com", "Calle 1", " HC-2 ");

        Paciente actualizado = servicio.actualizar(administrativo, guardado.getId(), datos);

        assertEquals("Ana2", actualizado.getNombre());
        assertEquals("Lopez2", actualizado.getApellidos());
        assertEquals("HC-2", actualizado.getNumeroHistoriaClinica());
        assertEquals(LocalDate.of(1990, 1, 1), actualizado.getFechaNacimiento());
        assertEquals(List.of("ALTA|1", "MODIFICACION|1"), admision.getSincronizaciones());
        assertTrue(auditoria.getEventos().get(1).contains("MODIFICACION"));
    }

    @Test
    void actualizarRechazaPacienteInexistenteBajaYDuplicados() {
        Paciente guardado = servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "123", null, "HC-1"));
        Paciente otro = servicio.crear(administrativo, paciente(null, "Luis", "Perez", "456", null, "HC-2"));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.actualizar(administrativo, null, otro));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.actualizar(administrativo, 99L, otro));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizar(administrativo, guardado.getId(),
                        paciente(null, "Luis", "Perez", "456", null, "HC-3")));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizar(administrativo, guardado.getId(),
                        paciente(null, "Luis", "Perez", "789", null, "HC-2")));

        servicio.darDeBaja(administrativo, otro.getId());
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizar(administrativo, otro.getId(),
                        paciente(null, "Luis", "Perez", "456", null, "HC-2")));
    }

    @Test
    void bajaLogicaConservaRegistroYAudita() {
        Paciente guardado = servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "123", null, null));

        servicio.darDeBaja(administrativo, guardado.getId());

        Paciente baja = repositorio.findById(guardado.getId()).orElseThrow();
        assertFalse(baja.estaActivo());
        assertEquals(LocalDate.now(), baja.getFechaBaja());
        assertEquals(List.of("ALTA|1", "BAJA|1"), admision.getSincronizaciones());
        assertTrue(auditoria.getEventos().get(1).contains("BAJA"));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.darDeBaja(administrativo, guardado.getId()));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.darDeBaja(administrativo, 99L));
    }

    @Test
    void consultasNormalesAuditanYDevuelvenDatos() {
        Paciente guardado = servicio.crear(administrativo, paciente(null, "Ana", "Lopez", "123", null, null));

        assertEquals(guardado.getId(), servicio.obtenerPorId(medico, guardado.getId()).orElseThrow().getId());
        assertEquals(guardado.getId(), servicio.buscarPorDni(administrador, " 123 ").orElseThrow().getId());
        assertEquals(1, servicio.listar(medico).size());
        assertTrue(servicio.obtenerPorId(medico, 99L).isEmpty());
        assertTrue(servicio.buscarPorDni(medico, "999").isEmpty());
        assertEquals(6, auditoria.getEventos().size());
    }

    @Test
    void consultasValidadasYRechazanRolesNoAutorizados() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorId(medico, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.buscarPorDni(medico, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.buscarPorDni(medico, "  "));

        Usuario sinRol = new Usuario("x", "x", "X", EnumSet.noneOf(Rol.class));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(sinRol, 1L));
        assertThrows(AccesoDenegado.class, () -> servicio.buscarPorDni(null, "1"));
        assertThrows(AccesoDenegado.class, () -> servicio.listar(sinRol));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    private Paciente paciente(Long id, String nombre, String apellidos, String dni,
                              LocalDate fechaNacimiento, String historiaClinica) {
        return new Paciente(id, nombre, apellidos, dni, fechaNacimiento, "600", "a@b.com", "Calle 1",
                historiaClinica);
    }
}
