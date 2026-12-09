package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.admision.ServicioAdmisionStub;
import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.service.PacienteServiceImpl;

/**
 * Aceptación CU-12: gestión de pacientes.
 */
class CU12GestionPacientesAceptacionTest {

    @Test
    void administrativoPuedeCrearConsultarModificarYDarDeBaja() {
        AuditoriaStub auditoria = new AuditoriaStub();
        ServicioAdmisionStub admision = new ServicioAdmisionStub();
        PacienteServiceImpl servicio = new PacienteServiceImpl(new PacienteRepositoryMemoria(), auditoria, admision);
        var admin = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRATIVO);

        Paciente nuevo = SoporteAceptacion.paciente(null, "12345678Z");
        nuevo.setDireccion("Calle 1");
        nuevo.setTelefono("600000000");
        nuevo.setEmail("p@correo.test");

        Paciente creado = servicio.crear(admin, nuevo);
        assertNotNull(creado.getId());
        assertTrue(admision.getSincronizaciones().stream().anyMatch(s -> s.startsWith("ALTA|")));

        Paciente cambios = SoporteAceptacion.paciente(null, "12345678Z");
        cambios.setNombre("Nombre nuevo");
        cambios.setDireccion("Calle 2");
        cambios.setNumeroHistoriaClinica(creado.getNumeroHistoriaClinica());
        Paciente actualizado = servicio.actualizar(admin, creado.getId(), cambios);
        assertEquals("Nombre nuevo", actualizado.getNombre());
        assertEquals("Calle 2", actualizado.getDireccion());

        List<Paciente> listado = servicio.listar(admin);
        assertEquals(1, listado.size());
        assertTrue(listado.get(0).estaActivo());

        servicio.darDeBaja(admin, creado.getId());
        Paciente baja = servicio.obtenerPorId(admin, creado.getId()).orElseThrow();
        assertFalse(baja.estaActivo());
        assertTrue(admision.getSincronizaciones().stream().anyMatch(s -> s.startsWith("BAJA|")));
        assertTrue(auditoria.getEventos().size() >= 4);
    }

    @Test
    void validaRolYDuplicados() {
        ServicioAdmisionStub admision = new ServicioAdmisionStub();
        PacienteServiceImpl servicio = new PacienteServiceImpl(
                new PacienteRepositoryMemoria(), new AuditoriaStub(), admision);
        var medico = SoporteAceptacion.usuario("med-1", Rol.MEDICO);
        var admin = SoporteAceptacion.usuario("admin-1", Rol.ADMINISTRATIVO);

        Paciente p = SoporteAceptacion.paciente(null, "12345678Z");
        servicio.crear(admin, p);

        Paciente duplicado = SoporteAceptacion.paciente(null, "12345678Z");
        duplicado.setNumeroHistoriaClinica("NHC-otro");
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(admin, duplicado));
        assertThrows(AccesoDenegado.class,
                () -> servicio.crear(medico, SoporteAceptacion.paciente(null, "87654321X")));
    }
}
