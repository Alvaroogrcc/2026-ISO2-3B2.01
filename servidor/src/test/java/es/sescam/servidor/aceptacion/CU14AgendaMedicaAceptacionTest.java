package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.AgendaMedica;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.ExcepcionAgenda;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.repository.AgendaMedicaRepositoryMemoria;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.AgendaMedicaServiceImpl;

/**
 * Aceptación CU-14: configuración de agendas médicas y disponibilidad.
 */
class CU14AgendaMedicaAceptacionTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 16);

    private AgendaMedicaRepositoryMemoria agendas;
    private CitaRepositoryMemoria citas;
    private AgendaMedicaServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Doctor doctor;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario medico;

    @BeforeEach
    void setUp() {
        agendas = new AgendaMedicaRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new AgendaMedicaServiceImpl(agendas, doctores, citas, auditoria);

        doctor = doctores.save(SoporteAceptacion.doctor(1L, "00000002B"));
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
    }

    @Test
    @DisplayName("TC-CU-14-01 - Crear una agenda y auditarla")
    void crearAgenda() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        assertNotNull(creada.getId());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("CREACION_AGENDA")));
    }

    @Test
    @DisplayName("TC-CU-14-02 - Una agenda inactiva puede solapar con una activa")
    void agendaInactivaSolapa() {
        servicio.crearAgenda(administrativo, agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));
        AgendaMedica inactiva = agenda(LocalTime.of(9, 0), LocalTime.of(11, 0), 2);
        inactiva.setActiva(false);

        assertNotNull(servicio.crearAgenda(administrativo, inactiva).getId());
    }

    @Test
    @DisplayName("TC-CU-14-03 - Listar las agendas de un médico")
    void listarAgendasDoctor() {
        servicio.crearAgenda(administrativo, agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        assertEquals(1, servicio.listarAgendas(administrativo, doctor.getId()).size());
    }

    @Test
    @DisplayName("TC-CU-14-04 - Listar todas las agendas")
    void listarTodasLasAgendas() {
        servicio.crearAgenda(administrativo, agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        assertEquals(1, servicio.listarAgendas(administrativo, null).size());
    }

    @Test
    @DisplayName("TC-CU-14-05 - Obtener una agenda existente")
    void obtenerAgenda() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        assertTrue(servicio.obtenerAgenda(administrativo, creada.getId()).isPresent());
    }

    @Test
    @DisplayName("TC-CU-14-06 - Actualizar una agenda")
    void actualizarAgenda() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        AgendaMedica editada = servicio.actualizarAgenda(administrativo, creada.getId(),
                agenda(LocalTime.of(8, 0), LocalTime.of(12, 0), 4));

        assertEquals(LocalTime.of(12, 0), editada.getHoraFin());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("EDICION_AGENDA")));
    }

    @Test
    @DisplayName("TC-CU-14-07 - Eliminar una agenda")
    void eliminarAgenda() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        servicio.eliminarAgenda(administrativo, creada.getId());

        assertTrue(servicio.listarAgendas(administrativo, doctor.getId()).isEmpty());
    }

    @Test
    @DisplayName("TC-CU-14-08 - Bloquear una excepción y listarla")
    void bloquearExcepcion() {
        ExcepcionAgenda bloqueo = servicio.bloquearExcepcion(administrativo,
                excepcion(FECHA, "Formación"));

        assertNotNull(bloqueo.getId());
        assertEquals(1, servicio.listarExcepciones(administrativo, doctor.getId()).size());
    }

    @Test
    @DisplayName("TC-CU-14-09 - Eliminar una excepción")
    void eliminarExcepcion() {
        ExcepcionAgenda bloqueo = servicio.bloquearExcepcion(administrativo,
                excepcion(FECHA, "Formación"));

        servicio.eliminarExcepcion(administrativo, bloqueo.getId());

        assertTrue(servicio.listarExcepciones(administrativo, doctor.getId()).isEmpty());
    }

    @Test
    @DisplayName("TC-CU-14-10 - La disponibilidad descuenta las citas no canceladas")
    void disponibilidadConCitas() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));
        servicio.actualizarAgenda(administrativo, creada.getId(),
                agenda(LocalTime.of(8, 0), LocalTime.of(12, 0), 4));
        citas.save(new Cita(null, FECHA, LocalTime.of(8, 0), "CONFIRMADA", null, doctor));
        citas.save(new Cita(null, FECHA, LocalTime.of(9, 0), "CONFIRMADA", null, doctor));

        List<HuecoAgenda> disponibilidad = servicio.consultarDisponibilidad(administrativo,
                doctor.getId(), FECHA, FECHA);

        assertEquals(1, disponibilidad.size());
        HuecoAgenda hueco = disponibilidad.get(0);
        assertEquals(4, hueco.getSlotsTotales());
        assertEquals(2, hueco.getSlotsOcupados());
        assertEquals(2, hueco.getSlotsLibres());
        assertEquals(List.of(LocalTime.of(10, 0), LocalTime.of(11, 0)), hueco.getHorasLibres());
    }

    @Test
    @DisplayName("TC-CU-14-11 - Un día bloqueado no tiene disponibilidad")
    void diaBloqueadoSinDisponibilidad() {
        servicio.crearAgenda(administrativo, agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));
        servicio.bloquearExcepcion(administrativo, excepcion(FECHA, "Formación"));

        assertTrue(servicio.consultarDisponibilidad(administrativo, doctor.getId(), FECHA, FECHA)
                .isEmpty());
    }

    @Test
    @DisplayName("TC-CU-14-12 - El médico no crea agendas")
    void medicoNoCrea() {
        assertThrows(AccesoDenegado.class, () -> servicio.crearAgenda(medico,
                agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 1)));
    }

    @Test
    @DisplayName("TC-CU-14-13 - El médico no lista agendas")
    void medicoNoLista() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarAgendas(medico, doctor.getId()));
    }

    @Test
    @DisplayName("TC-CU-14-14 - El médico no consulta disponibilidad")
    void medicoNoConsultaDisponibilidad() {
        assertThrows(AccesoDenegado.class, () -> servicio.consultarDisponibilidad(medico,
                doctor.getId(), FECHA, FECHA));
    }

    @Test
    @DisplayName("TC-CU-14-15 - Agenda nula")
    void agendaNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crearAgenda(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-14-16 - Hora de inicio no anterior al fin")
    void horasInvertidas() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(10, 0), LocalTime.of(9, 0), 2)));
    }

    @Test
    @DisplayName("TC-CU-14-17 - Capacidad no positiva")
    void capacidadNoPositiva() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 0)));
    }

    @Test
    @DisplayName("TC-CU-14-18 - Médico nulo en la agenda")
    void medicoNuloEnAgenda() {
        AgendaMedica sinDoctor = agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 2);
        sinDoctor.setDoctorId(null);

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crearAgenda(administrativo, sinDoctor));
    }

    @Test
    @DisplayName("TC-CU-14-19 - Médico inexistente")
    void medicoInexistente() {
        AgendaMedica sinDoctor = agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 2);
        sinDoctor.setDoctorId(99L);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.crearAgenda(administrativo, sinDoctor));
    }

    @Test
    @DisplayName("TC-CU-14-20 - Agenda solapada rechazada")
    void agendaSolapada() {
        servicio.crearAgenda(administrativo, agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 2));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(9, 0), LocalTime.of(11, 0), 2)));
    }

    @Test
    @DisplayName("TC-CU-14-21 - Actualizar una agenda inexistente")
    void actualizarInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizarAgenda(administrativo,
                99L, agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 2)));
    }

    @Test
    @DisplayName("TC-CU-14-22 - Excepción nula")
    void excepcionNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.bloquearExcepcion(administrativo, null));
    }

    @Test
    @DisplayName("TC-CU-14-23 - Motivo de excepción en blanco")
    void excepcionMotivoBlanco() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.bloquearExcepcion(administrativo, excepcion(FECHA, " ")));
    }

    @Test
    @DisplayName("TC-CU-14-24 - Periodo de excepción invertido")
    void excepcionPeriodoInvertido() {
        ExcepcionAgenda invertida = new ExcepcionAgenda(null, doctor.getId(), FECHA,
                FECHA.minusDays(1), "Formación");

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.bloquearExcepcion(administrativo, invertida));
    }

    @Test
    @DisplayName("TC-CU-14-25 - Disponibilidad sin médico")
    void disponibilidadSinMedico() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.consultarDisponibilidad(administrativo, null, FECHA, FECHA));
    }

    @Test
    @DisplayName("TC-CU-14-26 - Periodo de disponibilidad invertido")
    void disponibilidadPeriodoInvertido() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.consultarDisponibilidad(
                administrativo, doctor.getId(), FECHA, FECHA.minusDays(1)));
    }

    @Test
    @DisplayName("TC-CU-14-27 - Eliminar una agenda inexistente")
    void eliminarAgendaInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.eliminarAgenda(administrativo, 99L));
    }

    @Test
    @DisplayName("TC-CU-14-28 - Eliminar una excepción inexistente")
    void eliminarExcepcionInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.eliminarExcepcion(administrativo, 99L));
    }

    @Test
    @DisplayName("TC-CU-14-29 - El administrador del sistema también configura agendas")
    void administradorConfigura() {
        assertNotNull(servicio.crearAgenda(administrador,
                agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 2)).getId());
    }

    private AgendaMedica agenda(LocalTime inicio, LocalTime fin, int capacidad) {
        return new AgendaMedica(null, doctor.getId(), FECHA, inicio, fin, capacidad, true);
    }

    private ExcepcionAgenda excepcion(LocalDate fecha, String motivo) {
        return new ExcepcionAgenda(null, doctor.getId(), fecha, fecha, motivo);
    }
}
