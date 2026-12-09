package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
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

/**
 * Aceptación CU-03: consulta del historial de pruebas del paciente.
 */
class CU03HistorialPruebasAceptacionTest {

    private static final String DNI_PACIENTE = "00000001A";
    private static final String DNI_OTRO_PACIENTE = "00000009Z";

    private SolicitudPruebaRepositoryMemoria solicitudes;
    private RegistroRealizacionRepositoryMemoria registros;
    private InformeClinicoRepositoryMemoria informes;
    private PacienteRepositoryMemoria pacientes;
    private AuditoriaStub auditoria;
    private HistorialPruebasService servicio;
    private Paciente paciente;
    private Doctor doctor;
    private SolicitudPrueba solicitud;
    private Usuario usuarioPaciente;

    @BeforeEach
    void setUp() {
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        registros = new RegistroRealizacionRepositoryMemoria();
        informes = new InformeClinicoRepositoryMemoria();
        pacientes = new PacienteRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new HistorialPruebasServiceImpl(solicitudes, registros, informes, pacientes,
                auditoria);

        paciente = pacientes.save(new Paciente(null, "Ana", "Lopez", DNI_PACIENTE, null,
                "600000001", "paciente@example.invalid", "Calle Ficticia, 1", "HC-DEMO-0001"));
        doctor = SoporteAceptacion.doctor(1L, "00000002B");
        TipoPrueba tipo = new TipoPrueba(10L, "Radiografía de tórax", Modalidad.RX, "Sala RX-1",
                15, "No requiere preparación previa.", false, false, null,
                Prioridad.ORDINARIA, true);

        solicitud = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-10T09:00:00Z"), Prioridad.ORDINARIA,
                "Indicación clínica ficticia", "Justificación clínica ficticia",
                EstadoSolicitud.INFORMADA, paciente, doctor, tipo, false, null, false, false,
                "v1", "medico-demo"));
        registros.save(new RegistroRealizacion(null, 20L, solicitud.getId(), paciente.getId(),
                "REALIZADA", Instant.parse("2026-11-15T10:30:00Z"), null));
        informes.save(new InformeClinico(null, Instant.parse("2026-11-16T09:00:00Z"),
                "Conclusión del informe ficticio", "Sin hallazgos", EstadoInforme.FIRMADO,
                solicitud, paciente, doctor));

        usuarioPaciente = SoporteAceptacion.usuarioConDni("u-pac-1", DNI_PACIENTE,
                Rol.PACIENTE);
    }

    @Test
    void elPacienteConsultaSuHistorialYElDetalleDelInforme() {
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
        assertEquals(solicitud.getId(), detalle.getSolicitudId());

        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_DETALLE")));
    }

    @Test
    void deniegaAccesosAjenosYValidaLosIdentificadores() {
        Paciente otroPaciente = pacientes.save(new Paciente(null, "Luis", "Gomez",
                DNI_OTRO_PACIENTE, null, "600000009", "otro@example.invalid",
                "Calle Ficticia, 9", "HC-DEMO-0009"));
        Usuario usuarioAjeno = SoporteAceptacion.usuarioConDni("u-pac-2", DNI_OTRO_PACIENTE,
                Rol.PACIENTE);
        Usuario medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);

        assertTrue(servicio.listarMisPruebas(usuarioAjeno).isEmpty());

        SolicitudPrueba solicitudAjena = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-11T09:00:00Z"), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.INFORMADA, otroPaciente, doctor, null, false,
                null, false, false, "v1", "medico-demo"));

        List<EntradaHistorialPrueba> historialAjeno = servicio.listarMisPruebas(usuarioAjeno);
        assertEquals(1, historialAjeno.size());
        assertEquals(solicitudAjena.getId(), historialAjeno.get(0).getSolicitudId());
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, solicitudAjena.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(medico));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, 999L));
    }
}
