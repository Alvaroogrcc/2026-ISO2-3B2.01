package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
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
    private SeguimientoServiceImpl servicio;
    private AuditoriaStub auditoria;
    private SolicitudPrueba solicitud;
    private Usuario medico;
    private Usuario paciente;

    @BeforeEach
    void setUp() {
        AuditoriaStub audit = new AuditoriaStub();
        auditoria = audit;
        citas = new CitaRepositoryMemoria();
        seguimientos = new SeguimientoRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        servicio = new SeguimientoServiceImpl(new ReglaSeguimientoRepositoryMemoria(), seguimientos,
                solicitudes, citas, audit);

        medico = SoporteAceptacion.usuario("u-medico", Rol.MEDICO);
        paciente = SoporteAceptacion.usuario("u-paciente", Rol.PACIENTE);

        Paciente modelo = SoporteAceptacion.paciente(1L, "00000001A");
        Doctor doctor = SoporteAceptacion.doctor(1L, "00000002B");
        TipoPrueba tipo = new TipoPrueba(1L, "Radiografia de torax", Modalidad.RX, "Sala RX-1",
                10, "Sin preparacion", false, false, "Sin requisitos", Prioridad.ORDINARIA, true);
        solicitud = new SolicitudPrueba();
        solicitud.setPaciente(modelo);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud = solicitudes.save(solicitud);
    }

    @Test
    void programarGeneraCitasYSeguimientosConsultables() {
        LocalDate inicio = LocalDate.now().plusDays(7);

        ReglaSeguimiento regla = servicio.programar(medico, solicitud.getId(),
                Periodicidad.SEMANAL, 2, inicio);

        assertNotNull(regla.getId());
        assertEquals(EstadoReglaSeguimiento.ACTIVA, regla.getEstado());
        assertEquals(2, citas.findAll().size());
        assertEquals(2, seguimientos.findAll().size());

        List<Seguimiento> visibles = servicio.listarPorPaciente(paciente, 1L);
        assertEquals(2, visibles.size());
        assertEquals(inicio, visibles.get(0).getFechaPrevista());
        assertEquals(inicio.plusDays(7), visibles.get(1).getFechaPrevista());
        for (Seguimiento seguimiento : visibles) {
            assertEquals(EstadoSeguimiento.PENDIENTE, seguimiento.getEstado());
            Cita cita = citas.findById(seguimiento.getCitaId()).orElseThrow();
            assertEquals("PENDIENTE", cita.getEstado());
        }
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("REGLA_SEGUIMIENTO")));
    }

    @Test
    void soloElMedicoProgramaYSeValidanLosParametros() {
        assertThrows(AccesoDenegado.class, () -> servicio.programar(paciente, solicitud.getId(),
                Periodicidad.SEMANAL, 1, LocalDate.now()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico, solicitud.getId(),
                Periodicidad.SEMANAL, 0, LocalDate.now()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.programar(medico, solicitud.getId(),
                null, 1, LocalDate.now()));
    }
}
