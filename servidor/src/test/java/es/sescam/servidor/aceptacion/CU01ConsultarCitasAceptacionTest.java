package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaServiceImpl;

/**
 * Aceptación CU-01: consulta de citas del paciente.
 * Trazabilidad: docs/testing/CU-01-diseno-pruebas.md (TC-CU-01-01..03).
 */
class CU01ConsultarCitasAceptacionTest {

    @Test
    @DisplayName("TC-CU-01-01 - Lista citas del paciente y filtra las de otros pacientes")
    void listaCitasDelPacienteYFiltraOtros() {
        CitaRepositoryMemoria repo = new CitaRepositoryMemoria();
        CitaServiceImpl servicio = new CitaServiceImpl(repo, new AuditoriaStub());
        Usuario admin = new Usuario("u-admin", "admin", "Admin", EnumSet.of(Rol.ADMINISTRATIVO));

        Cita c1 = new Cita(null, LocalDate.of(2026, 11, 20), LocalTime.of(9, 0), "PENDIENTE",
                SoporteAceptacion.paciente(10L, "11111111A"), SoporteAceptacion.doctor(20L, "22222222B"));
        Cita c2 = new Cita(null, LocalDate.of(2026, 11, 21), LocalTime.of(10, 0), "PENDIENTE",
                SoporteAceptacion.paciente(99L, "33333333C"), SoporteAceptacion.doctor(20L, "22222222B"));
        servicio.crear(c1);
        servicio.crear(c2);
        servicio.asignarCita(c1.getId(), c1.getFecha(), c1.getHora(), admin);

        List<Cita> citasPaciente10 = servicio.listarPorPaciente(10L);

        assertEquals(1, citasPaciente10.size());
        assertEquals(10L, citasPaciente10.get(0).getPaciente().getId());
        assertEquals("CONFIRMADA", citasPaciente10.get(0).getEstado());
    }

    @Test
    @DisplayName("TC-CU-01-02 - Rechaza identificador de paciente nulo")
    void rechazaIdentificadorPacienteNulo() {
        CitaServiceImpl servicio = new CitaServiceImpl(new CitaRepositoryMemoria(), new AuditoriaStub());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarPorPaciente(null));
    }

    @Test
    @DisplayName("TC-CU-01-03 - Devuelve lista vacía cuando el paciente no tiene citas")
    void devuelveListaVaciaCuandoNoHayCitas() {
        CitaServiceImpl servicio = new CitaServiceImpl(new CitaRepositoryMemoria(), new AuditoriaStub());

        List<Cita> citas = servicio.listarPorPaciente(99L);

        assertEquals(0, citas.size());
    }
}
