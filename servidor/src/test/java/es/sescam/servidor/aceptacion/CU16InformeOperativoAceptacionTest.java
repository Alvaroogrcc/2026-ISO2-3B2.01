package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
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

/**
 * Aceptación CU-16: generación de informes operativos de admisión.
 */
class CU16InformeOperativoAceptacionTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private AuditoriaStub auditoria;
    private InformeOperativoService servicio;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        CitaRepositoryMemoria citas = new CitaRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametros =
                new ParametrosMaestrosRepositoryMemoria();
        ListaEsperaRepositoryMemoria listas = new ListaEsperaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new InformeOperativoServiceImpl(doctores, citas, parametros, listas,
                auditoria);

        Doctor doctor = SoporteAceptacion.doctor(1L, "00000002B");
        doctores.save(doctor);
        Paciente paciente = SoporteAceptacion.paciente(1L, "00000001A");

        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30, true));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 30), "CANCELADA", paciente, doctor));

        TipoPrueba tipo = new TipoPrueba(1L, "TAC abdominal", null, "Sala TAC-1", 30, null,
                false, false, null, Prioridad.URGENTE, true);
        ListaEspera lista = new ListaEspera();
        lista.setEstado(EstadoListaEspera.ASIGNADA);
        lista.setTipoPrueba(tipo);
        lista.setPrioridad(Prioridad.URGENTE);
        lista.setFechaEntrada(Instant.parse("2026-11-20T10:00:00Z"));
        lista.setFechaAsignacion(Instant.parse("2026-11-23T10:00:00Z"));
        listas.save(lista);

        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    void admisionGeneraYExportaLosTresInformes() {
        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, LUNES, LUNES);
        assertEquals(1, ocupacion.getFilas().size());
        assertEquals("4", ocupacion.getFilas().get(0).get(2));
        assertEquals("1", ocupacion.getFilas().get(0).get(3));
        assertEquals("25 %", ocupacion.getFilas().get(0).get(5));

        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        assertEquals(1, espera.getFilas().size());
        assertEquals("3.0", espera.getFilas().get(0).get(3));

        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo, LUNES,
                LUNES);
        assertEquals(1, cancelaciones.getFilas().size());

        String csv = servicio.exportar(administrativo, ocupacion);
        assertTrue(csv.startsWith("Fecha;Doctor;Slots;Ocupados;Libres;Ocupacion %"));
        assertEquals(3, List.of(ocupacion, espera, cancelaciones).size());

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_OCUPACION")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_ESPERA")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_CANCELACIONES")));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|EXPORTACION")));
    }

    @Test
    void aplicaElControlDeAccesoYLasValidacionesDePeriodo() {
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.generarOcupacion(medico, LUNES, LUNES));
        assertThrows(AccesoDenegado.class,
                () -> servicio.exportar(medico, new InformeOperativo()));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarOcupacion(administrativo, LUNES, LUNES.minusDays(1)));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarTiemposEspera(administrativo, null, LUNES));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarCancelaciones(administrativo, LUNES, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.exportar(administrativo, null));
    }
}
