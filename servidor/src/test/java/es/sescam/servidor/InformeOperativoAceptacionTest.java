package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.InformeOperativo;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeOperativoService;
import es.sescam.servidor.service.InformeOperativoServiceImpl;

class InformeOperativoAceptacionTest {

    @Test
    void admisionGeneraYExportaLosTresInformes() {
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametros =
                new ParametrosMaestrosRepositoryMemoria();
        ListaEsperaRepositoryMemoria listas = new ListaEsperaRepositoryMemoria();
        AuditoriaStub auditoria = new AuditoriaStub();
        InformeOperativoService servicio = new InformeOperativoServiceImpl(doctores, citas,
                parametros, listas, auditoria);

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        doctores.save(doctor);
        Paciente paciente = new Paciente();
        paciente.setId(1L);
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        LocalDate lunes = LocalDate.of(2026, 11, 30);

        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));
        citas.save(new Cita(null, lunes, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        citas.save(new Cita(null, lunes, LocalTime.of(8, 30), "CANCELADA", paciente, doctor));

        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("TAC abdominal");
        ListaEspera lista = new ListaEspera();
        lista.setEstado(EstadoListaEspera.ASIGNADA);
        lista.setTipoPrueba(tipo);
        lista.setPrioridad(Prioridad.URGENTE);
        lista.setFechaEntrada(Instant.parse("2026-11-20T10:00:00Z"));
        lista.setFechaAsignacion(Instant.parse("2026-11-23T10:00:00Z"));
        listas.save(lista);

        Usuario administrativo = new Usuario("u-adm", "adm", "Admisión",
                EnumSet.of(Rol.ADMINISTRATIVO));

        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, lunes, lunes);
        assertEquals(1, ocupacion.getFilas().size());
        assertEquals("4", ocupacion.getFilas().get(0).get(2));
        assertEquals("1", ocupacion.getFilas().get(0).get(3));
        assertEquals("25 %", ocupacion.getFilas().get(0).get(5));

        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        assertEquals(1, espera.getFilas().size());
        assertEquals("3.0", espera.getFilas().get(0).get(3));

        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo,
                lunes, lunes);
        assertEquals(1, cancelaciones.getFilas().size());

        String csv = servicio.exportar(administrativo, ocupacion);
        assertTrue(csv.startsWith("Fecha;Doctor;Slots;Ocupados;Libres;Ocupacion %"));
        assertEquals(3, List.of(ocupacion, espera, cancelaciones).size());
    }
}
