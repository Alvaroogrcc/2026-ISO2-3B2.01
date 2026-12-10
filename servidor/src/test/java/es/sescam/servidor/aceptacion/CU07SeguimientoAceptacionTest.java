package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoReglaSeguimiento;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Periodicidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.ReglaSeguimiento;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.ReglaSeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.SeguimientoServiceImpl;

/**
 * Aceptación CU-07: programación de pruebas de seguimiento periódico.
 */
class CU07SeguimientoAceptacionTest {

    private CitaRepositoryMemoria citas;
    private SeguimientoRepositoryMemoria seguimientos;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private SeguimientoServiceImpl servicio;
    private AuditoriaStub auditoria;
    private SolicitudPrueba solicitud;
    private Paciente modelo;
    private Doctor doctor;
    private TipoPrueba tipo;
    private Usuario medico;
    private Usuario paciente;

    @BeforeEach
    void setUp() {
        auditoria = new AuditoriaStub();
        citas = new CitaRepositoryMemoria();
        seguimientos = new SeguimientoRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        servicio = new SeguimientoServiceImpl(new ReglaSeguimientoRepositoryMemoria(), seguimientos,
                solicitudes, citas, auditoria);

        medico = SoporteAceptacion.usuario("u-medico", Rol.MEDICO);
        paciente = SoporteAceptacion.usuario("u-paciente", Rol.PACIENTE);

        modelo = SoporteAceptacion.paciente(1L, "00000001A");
        doctor = SoporteAceptacion.doctor(1L, "00000002B");
        tipo = new TipoPrueba(1L, "Radiografia de torax", Modalidad.RX, "Sala RX-1",
                10, "Sin preparacion", false, false, "Sin requisitos", Prioridad.ORDINARIA, true);
        solicitud = solicitudes.save(nuevaSolicitud(tipo, modelo, doctor));
    }

    @Test
    @DisplayName("TC-CU-07-01 - Programar genera citas y seguimientos consultables")
    void programarGeneraCitasYSeguimientos() {
        LocalDate inicio = LocalDate.now().plusDays(7);

        ReglaSeguimiento regla = servicio.programar(medico, solicitud.getId(),
                Periodicidad.SEMANAL, 2, inicio);

        assertNotNull(regla.getId());
        assertEquals(EstadoReglaSeguimiento.ACTIVA, regla.getEstado());
        assertEquals(2, citas.findAll().size());
        assertEquals(2, seguimientos.findAll().size());

        List<Seguimiento> visibles = servicio.listarPorPaciente(paciente, modelo.getId());
        assertEquals(2, visibles.size());
        assertEquals(inicio, visibles.get(0).getFechaPrevista());
        assertEquals(inicio.plusDays(7), visibles.get(1).getFechaPrevista());
        for (Seguimiento seguimiento : visibles) {
            assertEquals(EstadoSeguimiento.PENDIENTE, seguimiento.getEstado());
            Cita cita = citas.findById(seguimiento.getCitaId()).orElseThrow();
            assertEquals("PENDIENTE", cita.getEstado());
        }
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("REGLA_SEGUIMIENTO")));
    }

    @Test
    @DisplayName("TC-CU-07-02 - Solo el médico programa seguimientos")
    void soloMedicoPrograma() {
        assertThrows(AccesoDenegado.class, () -> servicio.programar(paciente, solicitud.getId(),
                Periodicidad.SEMANAL, 1, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-03 - Número de seguimientos no positivo")
    void numeroNoPositivo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico,
                solicitud.getId(), Periodicidad.SEMANAL, 0, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-04 - Periodicidad nula")
    void periodicidadNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico,
                solicitud.getId(), null, 1, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-05 - Fecha de inicio nula")
    void fechaInicioNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico,
                solicitud.getId(), Periodicidad.SEMANAL, 1, null));
    }

    @Test
    @DisplayName("TC-CU-07-06 - Identificador de solicitud nulo")
    void solicitudIdNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico, null,
                Periodicidad.SEMANAL, 1, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-07 - Solicitud inexistente")
    void solicitudInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.programar(medico, 999L,
                Periodicidad.SEMANAL, 1, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-08 - Solicitud sin tipo de prueba")
    void solicitudSinTipo() {
        SolicitudPrueba sinTipo = solicitudes.save(nuevaSolicitud(null, modelo, doctor));

        assertThrows(EntidadNoEncontrada.class, () -> servicio.programar(medico, sinTipo.getId(),
                Periodicidad.SEMANAL, 1, LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-09 - Solicitud sin paciente")
    void solicitudSinPaciente() {
        SolicitudPrueba sinPaciente = solicitudes.save(nuevaSolicitud(tipo, null, doctor));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.programar(medico, sinPaciente.getId(), Periodicidad.SEMANAL, 1,
                        LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-10 - Solicitud sin médico")
    void solicitudSinMedico() {
        SolicitudPrueba sinMedico = solicitudes.save(nuevaSolicitud(tipo, modelo, null));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.programar(medico, sinMedico.getId(), Periodicidad.SEMANAL, 1,
                        LocalDate.now()));
    }

    @Test
    @DisplayName("TC-CU-07-11 - Listar seguimientos con identificador nulo")
    void listarConPacienteNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(medico, null));
    }

    @Test
    @DisplayName("TC-CU-07-12 - Listar las reglas de seguimiento del paciente")
    void listarReglas() {
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1, LocalDate.now());

        assertEquals(1, servicio.listarReglasPorPaciente(paciente, modelo.getId()).size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("listarReglasPorPaciente")));
    }

    @Test
    @DisplayName("TC-CU-07-13 - Cancelar un seguimiento libera su cita")
    void cancelarSeguimiento() {
        LocalDate inicio = LocalDate.now().plusDays(7);
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1, inicio);
        Seguimiento seguimiento = servicio.listarPorPaciente(paciente, modelo.getId()).get(0);

        Seguimiento cancelado = servicio.cancelar(medico, seguimiento.getId());

        assertEquals(EstadoSeguimiento.CANCELADO, cancelado.getEstado());
        assertEquals("CANCELADA", citas.findById(cancelado.getCitaId()).orElseThrow().getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("SEGUIMIENTO_CANCELADO")));
    }

    @Test
    @DisplayName("TC-CU-07-14 - Un seguimiento no se cancela dos veces")
    void noCancelaDosVeces() {
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1,
                LocalDate.now().plusDays(7));
        Long id = servicio.listarPorPaciente(paciente, modelo.getId()).get(0).getId();
        servicio.cancelar(medico, id);

        assertThrows(ValidacionIncorrecta.class, () -> servicio.cancelar(medico, id));
    }

    @Test
    @DisplayName("TC-CU-07-15 - Reprogramar un seguimiento actualiza fecha y estado")
    void reprogramarSeguimiento() {
        LocalDate inicio = LocalDate.now().plusDays(7);
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1, inicio);
        Long id = servicio.listarPorPaciente(paciente, modelo.getId()).get(0).getId();
        LocalDate nuevaFecha = inicio.plusDays(3);

        Seguimiento reprogramado = servicio.reprogramar(medico, id, nuevaFecha);

        assertEquals(nuevaFecha, reprogramado.getFechaPrevista());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, reprogramado.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("SEGUIMIENTO_REPROGRAMADO")));
    }

    @Test
    @DisplayName("TC-CU-07-16 - Un seguimiento no se reprograma dos veces")
    void noReprogramaDosVeces() {
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1,
                LocalDate.now().plusDays(7));
        Long id = servicio.listarPorPaciente(paciente, modelo.getId()).get(0).getId();
        servicio.reprogramar(medico, id, LocalDate.now().plusDays(10));

        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.reprogramar(medico, id, LocalDate.now().plusDays(12)));
    }

    @Test
    @DisplayName("TC-CU-07-17 - Fecha de reprogramación nula")
    void fechaReprogramacionNula() {
        servicio.programar(medico, solicitud.getId(), Periodicidad.SEMANAL, 1,
                LocalDate.now().plusDays(7));
        Long id = servicio.listarPorPaciente(paciente, modelo.getId()).get(0).getId();

        assertThrows(ValidacionIncorrecta.class, () -> servicio.reprogramar(medico, id, null));
    }

    @Test
    @DisplayName("TC-CU-07-18 - Un usuario nulo no lista seguimientos")
    void usuarioNuloNoLista() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(null, modelo.getId()));
    }

    private SolicitudPrueba nuevaSolicitud(TipoPrueba tipoPrueba, Paciente pacienteSolicitud,
            Doctor doctorSolicitud) {
        SolicitudPrueba nueva = new SolicitudPrueba();
        nueva.setPaciente(pacienteSolicitud);
        nueva.setDoctor(doctorSolicitud);
        nueva.setTipoPrueba(tipoPrueba);
        return nueva;
    }
}
