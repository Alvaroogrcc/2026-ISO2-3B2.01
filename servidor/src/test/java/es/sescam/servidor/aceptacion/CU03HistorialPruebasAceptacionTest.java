package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
    @DisplayName("TC-CU-03-01 - El paciente lista sus pruebas completadas y se audita")
    void listaPruebasCompletadas() {
        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(usuarioPaciente);

        assertEquals(1, historial.size());
        EntradaHistorialPrueba entrada = historial.get(0);
        assertEquals(solicitud.getId(), entrada.getSolicitudId());
        assertEquals("Radiografía de tórax", entrada.getTipoPruebaNombre());
        assertEquals("RX", entrada.getModalidad());
        assertNotNull(entrada.getInformeId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-03-02 - El detalle incluye el contenido del informe y audita")
    void detalleIncluyeContenido() {
        EntradaHistorialPrueba detalle = servicio.obtenerDetalle(usuarioPaciente,
                solicitud.getId());

        assertEquals("Conclusión del informe ficticio", detalle.getInformeContenido());
        assertEquals(solicitud.getId(), detalle.getSolicitudId());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_DETALLE")));
    }

    @Test
    @DisplayName("TC-CU-03-03 - Un paciente sin pruebas completadas obtiene lista vacía")
    void pacienteSinPruebasListaVacia() {
        Paciente otro = pacientes.save(new Paciente(null, "Luis", "Gomez", DNI_OTRO_PACIENTE,
                null, "600000009", "otro@example.invalid", "Calle Ficticia, 9",
                "HC-DEMO-0009"));
        Usuario sesionOtro = SoporteAceptacion.usuarioConDni("u-pac-2", otro.getDni(),
                Rol.PACIENTE);

        assertTrue(servicio.listarMisPruebas(sesionOtro).isEmpty());
    }

    @Test
    @DisplayName("TC-CU-03-04 - El historial se ordena de más reciente a más antigua")
    void ordenDescendente() {
        SolicitudPrueba segunda = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-18T09:00:00Z"), Prioridad.ORDINARIA,
                "Indicación clínica ficticia", "Justificación clínica ficticia",
                EstadoSolicitud.REALIZADA, paciente, doctor, null, false, null, false, false,
                "v1", "medico-demo"));
        registros.save(new RegistroRealizacion(null, 21L, segunda.getId(), paciente.getId(),
                "REALIZADA", Instant.parse("2026-11-20T10:00:00Z"), null));

        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(usuarioPaciente);

        assertEquals(2, historial.size());
        assertEquals(segunda.getId(), historial.get(0).getSolicitudId());
        assertEquals(solicitud.getId(), historial.get(1).getSolicitudId());
    }

    @Test
    @DisplayName("TC-CU-03-05 - El resumen se trunca y el detalle conserva el contenido completo")
    void resumenTruncado() {
        String contenido = "Hallazgo ".repeat(30);
        SolicitudPrueba larga = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-17T09:00:00Z"), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.INFORMADA, paciente, doctor, null, false,
                null, false, false, "v1", "medico-demo"));
        informes.save(new InformeClinico(null, Instant.parse("2026-11-18T09:00:00Z"),
                contenido, null, EstadoInforme.FIRMADO, larga, paciente, doctor));

        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(usuarioPaciente);
        EntradaHistorialPrueba resumen = historial.stream()
                .filter(e -> larga.getId().equals(e.getSolicitudId()))
                .findFirst()
                .orElseThrow();

        assertEquals(183, resumen.getInformeResumen().length());
        assertTrue(resumen.getInformeResumen().endsWith("..."));

        EntradaHistorialPrueba detalle = servicio.obtenerDetalle(usuarioPaciente,
                larga.getId());
        assertEquals(contenido, detalle.getInformeContenido());
    }

    @Test
    @DisplayName("TC-CU-03-06 - El médico no accede al historial")
    void medicoNoAccede() {
        Usuario medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);

        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(medico));
    }

    @Test
    @DisplayName("TC-CU-03-07 - Un usuario nulo es rechazado")
    void usuarioNuloRechazado() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(null));
    }

    @Test
    @DisplayName("TC-CU-03-08 - Un paciente sin registro asociado es rechazado")
    void pacienteNoIdentificable() {
        Paciente otro = pacientes.save(new Paciente(null, "Luis", "Gomez", DNI_OTRO_PACIENTE,
                null, "600000009", "otro@example.invalid", "Calle Ficticia, 9",
                "HC-DEMO-0009"));
        Usuario pacienteSinRegistro = SoporteAceptacion.usuarioConDni("u-pac-3",
                "00000077X", Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.listarMisPruebas(pacienteSinRegistro));
        assertNotNull(otro);
    }

    @Test
    @DisplayName("TC-CU-03-09 - No se consulta el detalle de otro paciente")
    void detalleAjenoDenegado() {
        Paciente otro = pacientes.save(new Paciente(null, "Luis", "Gomez", DNI_OTRO_PACIENTE,
                null, "600000009", "otro@example.invalid", "Calle Ficticia, 9",
                "HC-DEMO-0009"));
        SolicitudPrueba ajena = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-11T09:00:00Z"), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.INFORMADA, otro, doctor, null, false, null,
                false, false, "v1", "medico-demo"));

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, ajena.getId()));
    }

    @Test
    @DisplayName("TC-CU-03-10 - Identificador nulo en el detalle")
    void idNuloEnDetalle() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, null));
    }

    @Test
    @DisplayName("TC-CU-03-11 - Detalle de una prueba inexistente")
    void detalleInexistente() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, 999L));
    }

    @Test
    @DisplayName("TC-CU-03-12 - Detalle de una prueba no completada")
    void detalleNoCompletado() {
        SolicitudPrueba pendiente = solicitudes.save(new SolicitudPrueba(null,
                Instant.parse("2026-11-12T09:00:00Z"), Prioridad.ORDINARIA, "Indicación",
                "Justificación", EstadoSolicitud.PENDIENTE, paciente, doctor, null, false,
                null, false, false, "v1", "medico-demo"));

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(usuarioPaciente, pendiente.getId()));
    }
}
