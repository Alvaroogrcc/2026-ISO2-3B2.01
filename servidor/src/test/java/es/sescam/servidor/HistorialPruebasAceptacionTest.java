package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.HistorialPruebasService;
import es.sescam.servidor.service.HistorialPruebasServiceImpl;

class HistorialPruebasAceptacionTest {

    @Test
    void elPacienteConsultaSuHistorialYElDetalleDelInforme() {
        PacienteRepositoryMemoria pacientes = new PacienteRepositoryMemoria();
        SolicitudPruebaRepositoryMemoria solicitudes = new SolicitudPruebaRepositoryMemoria();
        RegistroRealizacionRepositoryMemoria registros =
                new RegistroRealizacionRepositoryMemoria();
        InformeClinicoRepositoryMemoria informes = new InformeClinicoRepositoryMemoria();
        AuditoriaStub auditoria = new AuditoriaStub();
        HistorialPruebasService servicio = new HistorialPruebasServiceImpl(solicitudes,
                registros, informes, pacientes, auditoria);

        Paciente paciente = new Paciente();
        paciente.setDni("00000001A");
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        paciente = pacientes.save(paciente);

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setDni("00000002B");
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");

        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("Radiografía de tórax");
        tipo.setModalidad(Modalidad.RX);

        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Indicación ficticia");
        solicitud.setJustificacion("Justificación ficticia");
        solicitud.setEstado(EstadoSolicitud.INFORMADA);
        solicitud.setFechaSolicitud(Instant.parse("2026-11-10T09:00:00Z"));
        solicitud = solicitudes.save(solicitud);

        registros.save(new RegistroRealizacion(null, 20L, solicitud.getId(), paciente.getId(),
                "REALIZADA", Instant.parse("2026-11-15T10:30:00Z"), null));
        informes.save(new InformeClinico(null, Instant.parse("2026-11-16T09:00:00Z"),
                "Conclusión del informe ficticio", "Sin hallazgos", EstadoInforme.FIRMADO,
                solicitud, paciente, doctor));

        Usuario usuarioPaciente = new Usuario("u1", "paciente", "Paciente",
                "00000001A", EnumSet.of(Rol.PACIENTE));

        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(usuarioPaciente);
        assertEquals(1, historial.size());
        EntradaHistorialPrueba entrada = historial.get(0);
        assertEquals(solicitud.getId(), entrada.getSolicitudId());
        assertEquals("Radiografía de tórax", entrada.getTipoPruebaNombre());
        assertEquals("RX", entrada.getModalidad());
        assertNotNull(entrada.getInformeId());

        EntradaHistorialPrueba detalle = servicio.obtenerDetalle(usuarioPaciente,
                solicitud.getId());
        assertEquals("Conclusión del informe ficticio", detalle.getInformeContenido());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_DETALLE")));
    }
}
