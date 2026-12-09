package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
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

    @BeforeEach
    void setUp() {
        agendas = new AgendaMedicaRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new AgendaMedicaServiceImpl(agendas, doctores, citas, auditoria);

        doctor = doctores.save(SoporteAceptacion.doctor(1L, "00000002B"));
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    void admisionConfiguraAgendasExcepcionesYConsultaLaDisponibilidad() {
        AgendaMedica creada = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 4));

        assertNotNull(creada.getId());
        assertEquals(1, servicio.listarAgendas(administrativo, doctor.getId()).size());
        assertTrue(servicio.obtenerAgenda(administrativo, creada.getId()).isPresent());

        AgendaMedica editada = servicio.actualizarAgenda(administrativo, creada.getId(),
                agenda(LocalTime.of(8, 0), LocalTime.of(12, 0), 4));
        assertEquals(LocalTime.of(12, 0), editada.getHoraFin());

        ExcepcionAgenda bloqueo = servicio.bloquearExcepcion(administrativo,
                excepcion(FECHA, "Formación"));
        assertNotNull(bloqueo.getId());
        assertEquals(1, servicio.listarExcepciones(administrativo, doctor.getId()).size());
        assertTrue(servicio.consultarDisponibilidad(administrativo, doctor.getId(), FECHA, FECHA)
                .isEmpty());

        servicio.eliminarExcepcion(administrativo, bloqueo.getId());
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

        servicio.eliminarAgenda(administrativo, creada.getId());
        assertTrue(servicio.listarAgendas(administrativo, doctor.getId()).isEmpty());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("CREACION_AGENDA")));
    }

    @Test
    void soloAdmisionConfiguraYSeValidanAgendasYExcepciones() {
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.crearAgenda(medico, agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 1)));
        assertThrows(AccesoDenegado.class, () -> servicio.listarAgendas(medico, doctor.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.consultarDisponibilidad(medico,
                doctor.getId(), FECHA, FECHA));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(10, 0), LocalTime.of(9, 0), 2)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 0)));

        AgendaMedica sinDoctor = agenda(LocalTime.of(8, 0), LocalTime.of(9, 0), 2);
        sinDoctor.setDoctorId(99L);
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.crearAgenda(administrativo, sinDoctor));

        AgendaMedica primera = servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(8, 0), LocalTime.of(10, 0), 2));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crearAgenda(administrativo,
                agenda(LocalTime.of(9, 0), LocalTime.of(11, 0), 2)));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.bloquearExcepcion(administrativo,
                null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.bloquearExcepcion(administrativo,
                excepcion(FECHA, " ")));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.consultarDisponibilidad(
                administrativo, null, FECHA, FECHA));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.consultarDisponibilidad(
                administrativo, doctor.getId(), FECHA, FECHA.minusDays(1)));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.eliminarAgenda(administrativo, 99L));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.eliminarExcepcion(administrativo, 99L));

        servicio.eliminarAgenda(administrativo, primera.getId());
        assertTrue(servicio.listarAgendas(administrativo, doctor.getId()).isEmpty());
    }

    private AgendaMedica agenda(LocalTime inicio, LocalTime fin, int capacidad) {
        return new AgendaMedica(null, doctor.getId(), FECHA, inicio, fin, capacidad, true);
    }

    private ExcepcionAgenda excepcion(LocalDate fecha, String motivo) {
        return new ExcepcionAgenda(null, doctor.getId(), fecha, fecha, motivo);
    }
}
