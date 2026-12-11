package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.stubs.admision.ServicioAdmisionStub;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.PacienteServiceImpl;

/**
 * Aceptación CU-12: gestión de pacientes.
 */
class CU12GestionPacientesAceptacionTest {

    private PacienteRepositoryMemoria pacientes;
    private ServicioAdmisionStub admision;
    private AuditoriaStub auditoria;
    private PacienteServiceImpl servicio;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario medico;
    private Usuario pacienteSesion;

    @BeforeEach
    void setUp() {
        pacientes = new PacienteRepositoryMemoria();
        admision = new ServicioAdmisionStub();
        auditoria = new AuditoriaStub();
        servicio = new PacienteServiceImpl(pacientes, auditoria, admision);
        administrativo = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRATIVO);
        administrador = SoporteAceptacion.usuario("admin-sys-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
        pacienteSesion = SoporteAceptacion.usuario("pac-1", Rol.PACIENTE);
    }

    @Test
    @DisplayName("TC-CU-12-01 - Alta de paciente y sincronización con admisión")
    void altaPaciente() {
        Paciente nuevo = datos("12345678Z", "NHC-1");

        Paciente creado = servicio.crear(administrativo, nuevo);

        assertNotNull(creado.getId());
        assertTrue(admision.getSincronizaciones().stream().anyMatch(s -> s.startsWith("ALTA|")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ALTA")));
    }

    @Test
    @DisplayName("TC-CU-12-02 - Datos de paciente nulos")
    void datosNulos() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-12-03 - Nombre en blanco")
    void nombreBlanco() {
        Paciente nuevo = datos("12345678Z", "NHC-1");
        nuevo.setNombre(" ");

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, nuevo));
    }

    @Test
    @DisplayName("TC-CU-12-04 - Apellidos nulos")
    void apellidosNulos() {
        Paciente nuevo = datos("12345678Z", "NHC-1");
        nuevo.setApellidos(null);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, nuevo));
    }

    @Test
    @DisplayName("TC-CU-12-05 - DNI en blanco")
    void dniBlanco() {
        Paciente nuevo = datos("12345678Z", "NHC-1");
        nuevo.setDni(" ");

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, nuevo));
    }

    @Test
    @DisplayName("TC-CU-12-06 - Fecha de nacimiento futura")
    void fechaNacimientoFutura() {
        Paciente nuevo = datos("12345678Z", "NHC-1");
        nuevo.setFechaNacimiento(LocalDate.now().plusDays(1));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(administrativo, nuevo));
    }

    @Test
    @DisplayName("TC-CU-12-07 - DNI duplicado")
    void dniDuplicado() {
        servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        Paciente duplicado = datos("12345678Z", "NHC-otro");

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, duplicado));
    }

    @Test
    @DisplayName("TC-CU-12-08 - Historia clínica duplicada")
    void historiaClinicaDuplicada() {
        servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        Paciente duplicado = datos("87654321X", "NHC-1");

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(administrativo, duplicado));
    }

    @Test
    @DisplayName("TC-CU-12-09 - El médico no da de alta pacientes")
    void medicoNoDaDeAlta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.crear(medico, datos("12345678Z", "NHC-1")));
    }

    @Test
    @DisplayName("TC-CU-12-10 - El administrador del sistema también da de alta")
    void administradorDaDeAlta() {
        Paciente creado = servicio.crear(administrador, datos("12345678Z", "NHC-1"));

        assertNotNull(creado.getId());
        assertTrue(admision.getSincronizaciones().stream().anyMatch(s -> s.startsWith("ALTA|")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ALTA")));
    }

    @Test
    @DisplayName("TC-CU-12-11 - Modificación correcta y sincronización")
    void modificacionCorrecta() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        Paciente cambios = datos("12345678Z", "NHC-1");
        cambios.setNombre("Nombre nuevo");
        cambios.setDireccion("Calle 2");

        Paciente actualizado = servicio.actualizar(administrativo, creado.getId(), cambios);

        assertEquals("Nombre nuevo", actualizado.getNombre());
        assertEquals("Calle 2", actualizado.getDireccion());
        assertTrue(admision.getSincronizaciones().stream()
                .anyMatch(s -> s.startsWith("MODIFICACION|")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|MODIFICACION")));
    }

    @Test
    @DisplayName("TC-CU-12-12 - Modificar un paciente inexistente")
    void modificarInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizar(administrativo, 999L,
                datos("12345678Z", "NHC-1")));
    }

    @Test
    @DisplayName("TC-CU-12-13 - No se modifica un paciente dado de baja")
    void modificarPacienteDeBaja() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        servicio.darDeBaja(administrativo, creado.getId());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(administrativo,
                creado.getId(), datos("12345678Z", "NHC-1")));
    }

    @Test
    @DisplayName("TC-CU-12-14 - No se puede usar el DNI de otro paciente al modificar")
    void modificarConDniAjeno() {
        servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        Paciente segundo = servicio.crear(administrativo, datos("87654321X", "NHC-2"));
        Paciente cambios = datos("12345678Z", "NHC-2");

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizar(administrativo, segundo.getId(), cambios));
    }

    @Test
    @DisplayName("TC-CU-12-15 - Se conserva el propio DNI al modificar")
    void modificarConPropioDni() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        Paciente cambios = datos("12345678Z", "NHC-1");
        cambios.setNombre("Otro nombre");

        Paciente actualizado = servicio.actualizar(administrativo, creado.getId(), cambios);

        assertEquals("Otro nombre", actualizado.getNombre());
    }

    @Test
    @DisplayName("TC-CU-12-16 - Baja lógica y sincronización")
    void bajaLogica() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));

        servicio.darDeBaja(administrativo, creado.getId());

        Paciente baja = servicio.obtenerPorId(administrativo, creado.getId()).orElseThrow();
        assertFalse(baja.estaActivo());
        assertTrue(admision.getSincronizaciones().stream().anyMatch(s -> s.startsWith("BAJA|")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|BAJA")));
    }

    @Test
    @DisplayName("TC-CU-12-17 - No se da de baja dos veces")
    void bajaDosVeces() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        servicio.darDeBaja(administrativo, creado.getId());

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.darDeBaja(administrativo, creado.getId()));
    }

    @Test
    @DisplayName("TC-CU-12-18 - Baja de un paciente inexistente")
    void bajaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.darDeBaja(administrativo, 999L));
    }

    @Test
    @DisplayName("TC-CU-12-19 - Consulta por identificador")
    void consultaPorId() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));

        Paciente encontrado = servicio.obtenerPorId(administrativo, creado.getId()).orElseThrow();

        assertEquals(creado.getId(), encontrado.getId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-12-20 - Identificador nulo en la consulta")
    void consultaIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerPorId(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-12-21 - El paciente no consulta datos de gestión")
    void pacienteNoConsulta() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerPorId(pacienteSesion, creado.getId()));
    }

    @Test
    @DisplayName("TC-CU-12-22 - Búsqueda por DNI con espacios")
    void busquedaPorDniConEspacios() {
        servicio.crear(administrativo, datos("12345678Z", "NHC-1"));

        Paciente encontrado = servicio.buscarPorDni(medico, " 12345678Z ").orElseThrow();

        assertEquals("12345678Z", encontrado.getDni());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-12-23 - Búsqueda con DNI en blanco")
    void busquedaDniBlanco() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.buscarPorDni(medico, " "));
    }

    @Test
    @DisplayName("TC-CU-12-24 - El listado incluye pacientes dados de baja")
    void listadoIncluyeBaja() {
        Paciente creado = servicio.crear(administrativo, datos("12345678Z", "NHC-1"));
        servicio.darDeBaja(administrativo, creado.getId());

        List<Paciente> listado = servicio.listar(administrativo);

        assertEquals(1, listado.size());
        assertFalse(listado.get(0).estaActivo());
    }

    @Test
    @DisplayName("TC-CU-12-25 - El paciente no lista pacientes")
    void pacienteNoLista() {
        assertThrows(AccesoDenegado.class, () -> servicio.listar(pacienteSesion));
    }

    private Paciente datos(String dni, String historiaClinica) {
        Paciente paciente = SoporteAceptacion.paciente(null, dni);
        paciente.setNumeroHistoriaClinica(historiaClinica);
        return paciente;
    }
}
