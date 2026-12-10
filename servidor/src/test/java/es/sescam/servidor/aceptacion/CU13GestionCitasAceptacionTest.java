package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.CitaService;
import es.sescam.servidor.service.CitaServiceImpl;

/**
 * Diseño/aceptación CU-13: gestión de citas (asignar, reprogramar, cancelar, listar).
 * Casos trazados a docs/testing/CU-13-diseno-pruebas.md (TC-CU-13-01..18).
 */
class CU13GestionCitasAceptacionTest {

    private static final LocalDate FECHA = LocalDate.of(2026, 11, 23);
    private static final LocalTime HORA = LocalTime.of(10, 0);

    private CitaRepositoryMemoria repositorio;
    private AuditoriaStub auditoria;
    private CitaService servicio;
    private Doctor doctor;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        repositorio = new CitaRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new CitaServiceImpl(repositorio, auditoria);
        doctor = SoporteAceptacion.doctor(2L, "00000004D");
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-13-01 - Asignar cita pendiente la confirma y audita")
    void asignaCitaPendienteYAudita() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        Cita asignada = servicio.asignarCita(pendiente.getId(), FECHA, HORA, administrativo);

        assertEquals("CONFIRMADA", asignada.getEstado());
        assertEquals(FECHA, asignada.getFecha());
        assertEquals(HORA, asignada.getHora());
        assertEquals(1, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("ASIGNAR"));
        assertTrue(auditoria.getEventos().get(0).contains("u-adm-1"));
    }

    @Test
    @DisplayName("TC-CU-13-02 - Reprogramar cita confirmada actualiza fecha/hora y audita")
    void reprogramaCitaConfirmadaYAudita() {
        Cita confirmada = repositorio.save(cita("CONFIRMADA", doctor));

        Cita reprogramada = servicio.reprogramarCita(confirmada.getId(), FECHA.plusDays(1), HORA.plusHours(1),
                administrativo);

        assertEquals("CONFIRMADA", reprogramada.getEstado());
        assertEquals(FECHA.plusDays(1), reprogramada.getFecha());
        assertEquals(HORA.plusHours(1), reprogramada.getHora());
        assertEquals(1, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("REPROGRAMAR"));
    }

    @Test
    @DisplayName("TC-CU-13-03 - Cancelar cita pendiente la marca cancelada y audita")
    void cancelaCitaPendienteYAudita() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        Cita cancelada = servicio.cancelarCita(pendiente.getId(), administrativo);

        assertEquals("CANCELADA", cancelada.getEstado());
        assertEquals(1, auditoria.getEventos().size());
        assertTrue(auditoria.getEventos().get(0).contains("CANCELAR"));
    }

    @Test
    @DisplayName("TC-CU-13-04 - Cancelar cita confirmada la marca cancelada y audita")
    void cancelaCitaConfirmadaYAudita() {
        Cita confirmada = repositorio.save(cita("CONFIRMADA", doctor));

        Cita cancelada = servicio.cancelarCita(confirmada.getId(), administrativo);

        assertEquals("CANCELADA", cancelada.getEstado());
        assertTrue(auditoria.getEventos().get(0).contains("CANCELAR"));
    }

    @Test
    @DisplayName("TC-CU-13-05 - Rechaza rol no administrativo al asignar")
    void rechazaRolNoAdministrativoAlAsignar() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));
        Usuario medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.asignarCita(pendiente.getId(), FECHA, HORA, medico));

        assertEquals("PENDIENTE", repositorio.findById(pendiente.getId()).orElseThrow().getEstado());
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-13-06 - Rechaza usuario nulo al cancelar")
    void rechazaUsuarioNuloAlCancelar() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        assertThrows(AccesoDenegado.class, () -> servicio.cancelarCita(pendiente.getId(), null));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-13-07 - Rechaza citaId nulo al asignar")
    void rechazaCitaIdNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(null, FECHA, HORA, administrativo));
    }

    @Test
    @DisplayName("TC-CU-13-08 - Rechaza fecha nula al asignar")
    void rechazaFechaNula() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(pendiente.getId(), null, HORA, administrativo));
    }

    @Test
    @DisplayName("TC-CU-13-09 - Rechaza hora nula al reprogramar")
    void rechazaHoraNulaEnReprogramacion() {
        Cita confirmada = repositorio.save(cita("CONFIRMADA", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reprogramarCita(confirmada.getId(), FECHA, null, administrativo));
    }

    @Test
    @DisplayName("TC-CU-13-10 - Rechaza cita inexistente al cancelar")
    void rechazaCitaInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.cancelarCita(999L, administrativo));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-13-11 - Rechaza asignar cita no pendiente")
    void rechazaAsignarCitaNoPendiente() {
        Cita confirmada = repositorio.save(cita("CONFIRMADA", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(confirmada.getId(), FECHA, HORA, administrativo));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    @DisplayName("TC-CU-13-12 - Rechaza reprogramar cita no confirmada")
    void rechazaReprogramarCitaNoConfirmada() {
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reprogramarCita(pendiente.getId(), FECHA, HORA, administrativo));
    }

    @Test
    @DisplayName("TC-CU-13-13 - Rechaza cancelar cita ya cancelada")
    void rechazaCancelarCitaYaCancelada() {
        Cita cancelada = repositorio.save(cita("CANCELADA", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.cancelarCita(cancelada.getId(), administrativo));
    }

    @Test
    @DisplayName("TC-CU-13-14 - Rechaza solape con otra cita confirmada del mismo doctor")
    void rechazaSolapeConCitaConfirmada() {
        Cita existente = repositorio.save(cita("PENDIENTE", doctor));
        servicio.asignarCita(existente.getId(), FECHA, HORA, administrativo);
        Cita otra = repositorio.save(cita("PENDIENTE", doctor));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.asignarCita(otra.getId(), FECHA, HORA, administrativo));
        assertEquals("PENDIENTE", repositorio.findById(otra.getId()).orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-13-15 - Permite asignar cuando la cita del slot está cancelada")
    void permiteAsignarCuandoSlotEstaCancelado() {
        Cita canceladaEnSlot = repositorio.save(cita("CANCELADA", doctor));
        canceladaEnSlot.setFecha(FECHA);
        canceladaEnSlot.setHora(HORA);
        repositorio.save(canceladaEnSlot);
        Cita pendiente = repositorio.save(cita("PENDIENTE", doctor));

        Cita asignada = servicio.asignarCita(pendiente.getId(), FECHA, HORA, administrativo);

        assertEquals("CONFIRMADA", asignada.getEstado());
        assertEquals("CANCELADA", repositorio.findById(canceladaEnSlot.getId()).orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-13-16 - Asigna cita sin doctor sin comprobar agenda")
    void asignaCitaSinDoctorSinComprobarAgenda() {
        Cita sinDoctor = repositorio.save(cita("PENDIENTE", null));

        Cita asignada = servicio.asignarCita(sinDoctor.getId(), FECHA, HORA, administrativo);

        assertEquals("CONFIRMADA", asignada.getEstado());
    }

    @Test
    @DisplayName("TC-CU-13-17 - Lista citas por paciente válido")
    void listaCitasPorPacienteValido() {
        repositorio.save(cita("PENDIENTE", doctor));

        assertEquals(1, servicio.listarPorPaciente(1L).size());
    }

    @Test
    @DisplayName("TC-CU-13-18 - Rechaza listar por paciente nulo")
    void rechazaListarPorPacienteNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarPorPaciente(null));
    }

    private Cita cita(String estado, Doctor doctorAsignado) {
        return new Cita(null, null, null, estado,
                SoporteAceptacion.paciente(1L, "00000001A"), doctorAsignado);
    }
}
