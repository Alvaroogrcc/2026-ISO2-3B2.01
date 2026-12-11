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
import org.junit.jupiter.api.DisplayName;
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

    private CitaRepositoryMemoria citas;
    private ListaEsperaRepositoryMemoria listas;
    private AuditoriaStub auditoria;
    private InformeOperativoService servicio;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario medico;
    private Doctor doctor;
    private Paciente paciente;
    private TipoPrueba tipo;

    @BeforeEach
    void setUp() {
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        ParametrosMaestrosRepositoryMemoria parametros = new ParametrosMaestrosRepositoryMemoria();
        listas = new ListaEsperaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new InformeOperativoServiceImpl(doctores, citas, parametros, listas, auditoria);

        doctor = doctores.save(SoporteAceptacion.doctor(1L, "00000002B"));
        paciente = SoporteAceptacion.paciente(1L, "00000001A");

        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30, true));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 30), "CANCELADA", paciente, doctor));

        tipo = new TipoPrueba(1L, "TAC abdominal", null, "Sala TAC-1", 30, null,
                false, false, null, Prioridad.URGENTE, true);
        listas.save(listaAsignada(tipo, Instant.parse("2026-11-20T10:00:00Z"),
                Instant.parse("2026-11-23T10:00:00Z")));

        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
    }

    @Test
    @DisplayName("TC-CU-16-01 - Ocupación de un día con una cita confirmada")
    void ocupacionDeUnDia() {
        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, LUNES, LUNES);

        assertEquals(1, ocupacion.getFilas().size());
        List<String> fila = ocupacion.getFilas().get(0);
        assertEquals("4", fila.get(2));
        assertEquals("1", fila.get(3));
        assertEquals("3", fila.get(4));
        assertEquals("25 %", fila.get(5));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_OCUPACION")));
    }

    @Test
    @DisplayName("TC-CU-16-02 - Un día con horario y sin citas")
    void diaSinCitas() {
        LocalDate otroLunes = LocalDate.of(2026, 12, 7);

        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, otroLunes, otroLunes);

        assertEquals(1, ocupacion.getFilas().size());
        assertEquals("0", ocupacion.getFilas().get(0).get(3));
        assertEquals("0 %", ocupacion.getFilas().get(0).get(5));
    }

    @Test
    @DisplayName("TC-CU-16-03 - Un día sin horario no genera fila")
    void diaSinHorario() {
        LocalDate martes = LocalDate.of(2026, 12, 1);

        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, martes, martes);

        assertTrue(ocupacion.getFilas().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-16-04 - Tiempos de espera por prueba y prioridad")
    void tiemposDeEspera() {
        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(1, espera.getFilas().size());
        List<String> fila = espera.getFilas().get(0);
        assertEquals("TAC abdominal", fila.get(0));
        assertEquals("URGENTE", fila.get(1));
        assertEquals("1", fila.get(2));
        assertEquals("3.0", fila.get(3));
        assertEquals("3", fila.get(4));
    }

    @Test
    @DisplayName("TC-CU-16-05 - Una asignación fuera del periodo se excluye")
    void asignacionFueraDelPeriodo() {
        listas.save(listaAsignada(tipo, Instant.parse("2026-12-10T10:00:00Z"),
                Instant.parse("2026-12-15T10:00:00Z")));

        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(1, espera.getFilas().size());
    }

    @Test
    @DisplayName("TC-CU-16-06 - Una entrada no asignada se excluye")
    void entradaNoAsignada() {
        ListaEspera pendiente = new ListaEspera();
        pendiente.setEstado(EstadoListaEspera.EN_ESPERA);
        pendiente.setTipoPrueba(tipo);
        pendiente.setPrioridad(Prioridad.URGENTE);
        pendiente.setFechaEntrada(Instant.parse("2026-11-10T10:00:00Z"));
        listas.save(pendiente);

        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(1, espera.getFilas().size());
    }

    @Test
    @DisplayName("TC-CU-16-07 - Cancelaciones del periodo")
    void cancelacionesDelPeriodo() {
        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo, LUNES, LUNES);

        assertEquals(1, cancelaciones.getFilas().size());
        List<String> fila = cancelaciones.getFilas().get(0);
        assertEquals("2026-11-30", fila.get(0));
        assertEquals("08:30", fila.get(1));
        assertEquals("Doctor Prueba", fila.get(2));
        assertEquals("Paciente Prueba", fila.get(3));
    }

    @Test
    @DisplayName("TC-CU-16-08 - Una cita confirmada no es una cancelación")
    void confirmadaNoEsCancelacion() {
        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo, LUNES, LUNES);

        assertEquals(1, cancelaciones.getFilas().size());
        assertEquals("08:30", cancelaciones.getFilas().get(0).get(1));
    }

    @Test
    @DisplayName("TC-CU-16-09 - Una cancelación fuera del periodo se excluye")
    void cancelacionFueraDelPeriodo() {
        citas.save(new Cita(null, LocalDate.of(2026, 10, 5), LocalTime.of(9, 0), "CANCELADA",
                paciente, doctor));

        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo, LUNES, LUNES);

        assertEquals(1, cancelaciones.getFilas().size());
    }

    @Test
    @DisplayName("TC-CU-16-10 - Exportar un informe a CSV")
    void exportarCsv() {
        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, LUNES, LUNES);

        String csv = servicio.exportar(administrativo, ocupacion);

        assertTrue(csv.startsWith("Fecha;Doctor;Slots;Ocupados;Libres;Ocupacion %"));
        assertTrue(csv.contains("2026-11-30;Doctor Prueba;4;1;3;25 %"));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|EXPORTACION")));
    }

    @Test
    @DisplayName("TC-CU-16-11 - Exportar un informe vacío")
    void exportarInformeVacio() {
        assertEquals("\n", servicio.exportar(administrativo, new InformeOperativo()));
    }

    @Test
    @DisplayName("TC-CU-16-12 - Exportar un informe nulo")
    void exportarInformeNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.exportar(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-16-13 - El administrador del sistema genera informes")
    void administradorGenera() {
        assertEquals(1, servicio.generarOcupacion(administrador, LUNES, LUNES).getFilas().size());
    }

    @Test
    @DisplayName("TC-CU-16-14 - El médico no genera ocupación")
    void medicoNoGenera() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.generarOcupacion(medico, LUNES, LUNES));
    }

    @Test
    @DisplayName("TC-CU-16-15 - El médico no exporta informes")
    void medicoNoExporta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.exportar(medico, new InformeOperativo()));
    }

    @Test
    @DisplayName("TC-CU-16-16 - Periodo invertido en ocupación")
    void periodoInvertido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarOcupacion(administrativo, LUNES.plusDays(1), LUNES));
    }

    @Test
    @DisplayName("TC-CU-16-17 - Fecha desde nula en tiempos de espera")
    void desdeNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarTiemposEspera(administrativo, null, LUNES));
    }

    @Test
    @DisplayName("TC-CU-16-18 - Fecha hasta nula en cancelaciones")
    void hastaNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.generarCancelaciones(administrativo, LUNES, null));
    }

    @Test
    @DisplayName("TC-CU-16-19 - Un usuario nulo es rechazado")
    void usuarioNulo() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.generarOcupacion(null, LUNES, LUNES));
    }

    private ListaEspera listaAsignada(TipoPrueba tipoPrueba, Instant entrada, Instant asignacion) {
        ListaEspera lista = new ListaEspera();
        lista.setEstado(EstadoListaEspera.ASIGNADA);
        lista.setTipoPrueba(tipoPrueba);
        lista.setPrioridad(Prioridad.URGENTE);
        lista.setFechaEntrada(entrada);
        lista.setFechaAsignacion(asignacion);
        return lista;
    }
}
