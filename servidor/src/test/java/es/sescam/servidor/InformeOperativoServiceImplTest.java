package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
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

class InformeOperativoServiceImplTest {

    private InformeOperativoService servicio;
    private AuditoriaStub auditoria;
    private CitaRepositoryMemoria citas;
    private ListaEsperaRepositoryMemoria listas;
    private ParametrosMaestrosRepositoryMemoria parametros;
    private Doctor doctorUno;
    private Doctor doctorDos;
    private Paciente paciente;
    private LocalDate lunes;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario medico;
    private Usuario pacienteUser;

    @BeforeEach
    void setUp() {
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        parametros = new ParametrosMaestrosRepositoryMemoria();
        listas = new ListaEsperaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new InformeOperativoServiceImpl(doctores, citas, parametros, listas,
                auditoria);

        lunes = LocalDate.of(2026, 11, 30);
        doctorUno = doctor(doctores, 1L, "Médico", "Uno");
        doctorDos = doctor(doctores, 2L, "Médico", "Dos");
        paciente = paciente(1L, "Paciente", "Demo");

        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 0, true));

        citas.save(new Cita(null, lunes, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctorUno));
        citas.save(new Cita(null, lunes, LocalTime.of(8, 30), "CANCELADA", paciente, doctorUno));
        citas.save(new Cita(null, lunes, LocalTime.of(9, 0), "CONFIRMADA", paciente, doctorUno));
        citas.save(new Cita(null, lunes, LocalTime.of(10, 0), "CONFIRMADA", paciente, doctorUno));
        citas.save(new Cita(null, lunes, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctorDos));
        citas.save(new Cita(null, LocalDate.of(2026, 12, 5), LocalTime.of(8, 0),
                "CANCELADA", paciente, doctorUno));

        TipoPrueba tac = tipoPrueba(1L, "TAC abdominal");
        TipoPrueba rx = tipoPrueba(2L, "Radiografía de tórax");
        listas.save(lista(EstadoListaEspera.ASIGNADA, tac, Prioridad.URGENTE,
                "2026-11-20T10:00:00Z", "2026-11-23T10:00:00Z"));
        listas.save(lista(EstadoListaEspera.ASIGNADA, tac, Prioridad.URGENTE,
                "2026-11-21T10:00:00Z", "2026-11-24T10:00:00Z"));
        listas.save(lista(EstadoListaEspera.ASIGNADA, rx, Prioridad.ORDINARIA,
                "2026-11-20T10:00:00Z", "2026-11-25T10:00:00Z"));
        listas.save(lista(EstadoListaEspera.RETIRADA, rx, Prioridad.ORDINARIA,
                "2026-11-20T10:00:00Z", "2026-11-21T10:00:00Z"));
        listas.save(lista(EstadoListaEspera.ASIGNADA, rx, Prioridad.ORDINARIA,
                "2026-11-20T10:00:00Z", "2026-12-10T10:00:00Z"));

        administrativo = usuario("u-adm", Rol.ADMINISTRATIVO);
        administrador = usuario("u-admin", Rol.ADMINISTRADOR_SISTEMA);
        medico = usuario("u-med", Rol.MEDICO);
        pacienteUser = usuario("u-pac", Rol.PACIENTE);
    }

    @Test
    void generaLaOcupacionPorDoctorYDia() {
        InformeOperativo informe = servicio.generarOcupacion(administrativo, lunes, lunes);

        assertEquals(2, informe.getFilas().size());
        List<String> uno = fila(informe, "Médico Uno");
        assertEquals(List.of("2026-11-30", "Médico Uno", "4", "2", "2", "50 %"), uno);
        List<String> dos = fila(informe, "Médico Dos");
        assertEquals(List.of("2026-11-30", "Médico Dos", "4", "1", "3", "25 %"), dos);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_OCUPACION")));
    }

    @Test
    void ignoraHorariosInvalidosYSinHorario() {
        assertTrue(servicio.generarOcupacion(administrativo,
                lunes.plusDays(1), lunes.plusDays(1)).getFilas().isEmpty());
        assertTrue(servicio.generarOcupacion(administrativo,
                lunes.plusDays(2), lunes.plusDays(2)).getFilas().isEmpty());
    }

    @Test
    void cubreRamasDefensivasDeFiltrosYHorarios() {
        TipoPrueba tac = tipoPrueba(3L, "TAC");
        ListaEspera sinEntrada = lista(EstadoListaEspera.ASIGNADA, tac, Prioridad.URGENTE,
                "2026-11-20T10:00:00Z", "2026-11-23T10:00:00Z");
        sinEntrada.setFechaEntrada(null);
        listas.save(sinEntrada);
        ListaEspera sinAsignacion = lista(EstadoListaEspera.ASIGNADA, tac, Prioridad.URGENTE,
                "2026-11-20T10:00:00Z", "2026-11-23T10:00:00Z");
        sinAsignacion.setFechaAsignacion(null);
        listas.save(sinAsignacion);
        listas.save(lista(EstadoListaEspera.ASIGNADA, tac, Prioridad.URGENTE,
                "2026-09-20T10:00:00Z", "2026-10-01T10:00:00Z"));
        listas.save(lista(EstadoListaEspera.ASIGNADA, null, null,
                "2026-11-20T10:00:00Z", "2026-11-21T10:00:00Z"));

        citas.save(new Cita(null, null, LocalTime.of(8, 0), "CANCELADA", paciente, doctorUno));
        citas.save(new Cita(null, LocalDate.of(2026, 10, 1), LocalTime.of(8, 0),
                "CANCELADA", paciente, doctorUno));
        citas.save(new Cita(null, lunes, null, "CANCELADA", null, null));
        citas.save(new Cita(null, lunes, null, "CONFIRMADA", paciente, doctorUno));
        Doctor sinNombre = doctor(new DoctorRepositoryMemoria(), 3L, null, null);
        citas.save(new Cita(null, lunes, LocalTime.of(9, 30), "CANCELADA", paciente, sinNombre));

        parametrosInvalidos();

        InformeOperativo ocupacion = servicio.generarOcupacion(administrativo, lunes,
                lunes.plusDays(5));
        assertEquals(2, ocupacion.getFilas().size());

        InformeOperativo espera = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        assertTrue(espera.getFilas().stream().anyMatch(fila -> fila.contains("Sin tipo")));
        assertTrue(espera.getFilas().stream()
                .anyMatch(fila -> fila.contains("SIN_PRIORIDAD")));

        InformeOperativo cancelaciones = servicio.generarCancelaciones(administrativo, lunes,
                lunes);
        assertTrue(cancelaciones.getFilas().stream()
                .anyMatch(fila -> fila.equals(List.of("2026-11-30", "", "", ""))));
        assertTrue(cancelaciones.getFilas().stream()
                .anyMatch(fila -> fila.equals(List.of("2026-11-30", "09:30", "", "Paciente Demo"))));
    }

    @Test
    void generaLosTiemposDeEsperaAgrupados() {
        InformeOperativo informe = servicio.generarTiemposEspera(administrativo,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(2, informe.getFilas().size());
        List<String> rx = fila(informe, "Radiografía de tórax");
        assertEquals(List.of("Radiografía de tórax", "ORDINARIA", "1", "5.0", "5"), rx);
        List<String> tac = fila(informe, "TAC abdominal");
        assertEquals(List.of("TAC abdominal", "URGENTE", "2", "3.0", "3"), tac);
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_ESPERA")));
    }

    @Test
    void generaLasCancelacionesDelPeriodo() {
        InformeOperativo informe = servicio.generarCancelaciones(administrativo, lunes,
                lunes.plusDays(1));

        assertEquals(1, informe.getFilas().size());
        assertEquals(List.of("2026-11-30", "08:30", "Médico Uno", "Paciente Demo"),
                informe.getFilas().get(0));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|INFORME_CANCELACIONES")));
    }

    @Test
    void exportaElInformeACsv() {
        InformeOperativo informe = servicio.generarOcupacion(administrativo, lunes, lunes);
        String csv = servicio.exportar(administrativo, informe);

        assertTrue(csv.startsWith("Fecha;Doctor;Slots;Ocupados;Libres;Ocupacion %"));
        assertTrue(csv.contains("2026-11-30;Médico Uno;4;2;2;50 %"));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|EXPORTACION")));
        assertEquals("A;B\n1;2\n3;\n", servicio.exportar(administrativo,
                new InformeOperativo(null, null, null, List.of("A", "B"),
                        List.of(List.of("1", "2"), java.util.Arrays.asList("3", null)))));
    }

    @Test
    void validaRolesYPeriodos() {
        assertThrows(AccesoDenegado.class, () -> servicio.generarOcupacion(medico, lunes, lunes));
        assertThrows(AccesoDenegado.class, () -> servicio.generarOcupacion(pacienteUser,
                lunes, lunes));
        assertThrows(AccesoDenegado.class, () -> servicio.generarOcupacion(null, lunes, lunes));
        assertThrows(AccesoDenegado.class, () -> servicio.exportar(medico,
                new InformeOperativo()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.generarOcupacion(
                administrativo, null, lunes));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.generarOcupacion(
                administrativo, lunes, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.generarTiemposEspera(
                administrativo, lunes.plusDays(1), lunes));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.generarCancelaciones(
                administrador, lunes.plusDays(1), lunes));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.exportar(administrativo,
                null));
    }

    private void parametrosInvalidos() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.WEDNESDAY,
                null, LocalTime.of(10, 0), 30, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.THURSDAY,
                LocalTime.of(9, 0), null, 30, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), null, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.SATURDAY,
                LocalTime.of(10, 0), LocalTime.of(9, 0), 30, true));
    }

    private List<String> fila(InformeOperativo informe, String valorBuscado) {
        return informe.getFilas().stream()
                .filter(fila -> fila.contains(valorBuscado))
                .findFirst()
                .orElseThrow();
    }

    private Doctor doctor(DoctorRepositoryMemoria repositorio, Long id, String nombre,
                          String apellidos) {
        Doctor doctor = new Doctor();
        doctor.setId(id);
        doctor.setNombre(nombre);
        doctor.setApellidos(apellidos);
        doctor.setDni("DNI-" + id);
        return repositorio.save(doctor);
    }

    private Paciente paciente(Long id, String nombre, String apellidos) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setNombre(nombre);
        paciente.setApellidos(apellidos);
        paciente.setDni("DNI-P" + id);
        return paciente;
    }

    private TipoPrueba tipoPrueba(Long id, String nombre) {
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(id);
        tipo.setNombre(nombre);
        return tipo;
    }

    private ListaEspera lista(EstadoListaEspera estado, TipoPrueba tipo, Prioridad prioridad,
                              String entrada, String asignacion) {
        ListaEspera lista = new ListaEspera();
        lista.setEstado(estado);
        lista.setTipoPrueba(tipo);
        lista.setPrioridad(prioridad);
        lista.setFechaEntrada(Instant.parse(entrada));
        lista.setFechaAsignacion(Instant.parse(asignacion));
        return lista;
    }

    private Usuario usuario(String id, Rol rol) {
        return new Usuario(id, id, id, EnumSet.of(rol));
    }
}
