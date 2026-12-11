package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.CanalNotificacion;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.EstadoListaEspera;
import es.sescam.servidor.model.EstadoNotificacion;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.model.FilaEstadistica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.ListaEspera;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoNotificacion;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.ListaEsperaRepositoryMemoria;
import es.sescam.servidor.repository.NotificacionRepositoryMemoria;
import es.sescam.servidor.repository.PacienteRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.repository.UsuarioRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaGlobalService;
import es.sescam.servidor.service.EstadisticaGlobalServiceImpl;

/**
 * Aceptación CU-21: estadísticas globales y reporte consolidado.
 */
class CU21EstadisticaGlobalAceptacionTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 11, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    private PacienteRepositoryMemoria pacientes;
    private DoctorRepositoryMemoria doctores;
    private UsuarioRepositoryMemoria usuarios;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private CitaRepositoryMemoria citas;
    private InformeClinicoRepositoryMemoria informes;
    private NotificacionRepositoryMemoria notificaciones;
    private ListaEsperaRepositoryMemoria listas;
    private SeguimientoRepositoryMemoria seguimientos;
    private AuditoriaStub auditoria;
    private EstadisticaGlobalService servicio;
    private Usuario administrador;
    private Usuario medico;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        pacientes = new PacienteRepositoryMemoria();
        doctores = new DoctorRepositoryMemoria();
        usuarios = new UsuarioRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        informes = new InformeClinicoRepositoryMemoria();
        notificaciones = new NotificacionRepositoryMemoria();
        listas = new ListaEsperaRepositoryMemoria();
        seguimientos = new SeguimientoRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadisticaGlobalServiceImpl(pacientes, doctores, usuarios, solicitudes,
                citas, informes, notificaciones, listas, seguimientos, new CatalogoPruebasStub(),
                auditoria);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-21-01 - Agregar pacientes y médicos")
    void agregarPacientesYMedicos() {
        pacientes.save(paciente(1L));
        doctores.save(doctor(2L));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals(1, fila(estadisticas, "PACIENTES").orElseThrow().getCantidad());
        assertEquals(1, fila(estadisticas, "MEDICOS").orElseThrow().getCantidad());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ESTADISTICAS")));
    }

    @Test
    @DisplayName("TC-CU-21-02 - Agregar usuarios por rol")
    void agregarUsuariosPorRol() {
        usuarios.save(new Usuario("u1", "u1", "Usuario Uno",
                EnumSet.of(Rol.MEDICO, Rol.ADMINISTRATIVO), true));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        List<FilaEstadistica> filas = filasDe(estadisticas, "USUARIOS");
        assertEquals(2, filas.size());
    }

    @Test
    @DisplayName("TC-CU-21-03 - Agregar solicitudes del periodo")
    void agregarSolicitudesPeriodo() {
        solicitudes.save(solicitud(1L, "Radiografía de tórax",
                Instant.parse("2026-11-10T10:00:00Z")));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        FilaEstadistica fila = fila(estadisticas, "SOLICITUDES").orElseThrow();
        assertEquals("Radiografía de tórax", fila.getTipoPrueba());
        assertEquals("PENDIENTE", fila.getEstado());
        assertEquals(1, fila.getCantidad());
    }

    @Test
    @DisplayName("TC-CU-21-04 - Excluir solicitudes fuera del periodo")
    void excluirSolicitudesFuera() {
        solicitudes.save(solicitud(1L, "Radiografía de tórax",
                Instant.parse("2026-12-10T10:00:00Z")));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertTrue(filasDe(estadisticas, "SOLICITUDES").isEmpty());
    }

    @Test
    @DisplayName("TC-CU-21-05 - Agregar citas del periodo")
    void agregarCitasPeriodo() {
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));
        citas.save(new Cita(null, LocalDate.of(2026, 10, 1), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals(1, fila(estadisticas, "CITAS").orElseThrow().getCantidad());
    }

    @Test
    @DisplayName("TC-CU-21-06 - Agregar informes del periodo por estado")
    void agregarInformesPeriodo() {
        informes.save(new InformeClinico(null, Instant.parse("2026-11-15T10:00:00Z"),
                "contenido", "conclusión", EstadoInforme.FIRMADO, null, paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals("FIRMADO", fila(estadisticas, "INFORMES").orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-21-07 - Agregar notificaciones del periodo")
    void agregarNotificacionesPeriodo() {
        notificaciones.save(new Notificacion(null, paciente(1L), TipoNotificacion.RECORDATORIO_CITA,
                CanalNotificacion.EMAIL, "paciente@example.invalid", "Asunto", "Mensaje",
                Instant.parse("2026-11-20T10:00:00Z"), null, EstadoNotificacion.ENVIADA, 1, null,
                null));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals("ENVIADA", fila(estadisticas, "NOTIFICACIONES").orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-21-08 - Agregar listas de espera del periodo")
    void agregarListasEsperaPeriodo() {
        listas.save(new ListaEspera(null, paciente(1L), null, tipo("Radiografía de tórax"),
                Prioridad.ORDINARIA, Instant.parse("2026-11-12T10:00:00Z"),
                EstadoListaEspera.EN_ESPERA, null, null));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        FilaEstadistica fila = fila(estadisticas, "LISTAS_ESPERA").orElseThrow();
        assertEquals("Radiografía de tórax", fila.getTipoPrueba());
        assertEquals("EN_ESPERA", fila.getEstado());
    }

    @Test
    @DisplayName("TC-CU-21-09 - Agregar seguimientos del periodo")
    void agregarSeguimientosPeriodo() {
        seguimientos.save(new Seguimiento(null, 1L, 1L, 1L, 1, LocalDate.of(2026, 11, 25),
                EstadoSeguimiento.PENDIENTE));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals("PENDIENTE", fila(estadisticas, "SEGUIMIENTOS").orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-21-10 - Filtrar por módulo exacto")
    void filtrarPorModuloExacto() {
        pacientes.save(paciente(1L));
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, "PACIENTES", null, null);

        assertFalse(estadisticas.getFilas().isEmpty());
        assertTrue(estadisticas.getFilas().stream()
                .allMatch(f -> "PACIENTES".equals(f.getModulo())));
    }

    @Test
    @DisplayName("TC-CU-21-11 - Filtrar por módulo sin distinguir mayúsculas")
    void filtrarPorModuloOtraCaja() {
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, "citas", null, null);

        assertTrue(estadisticas.getFilas().stream()
                .allMatch(f -> "CITAS".equals(f.getModulo())));
    }

    @Test
    @DisplayName("TC-CU-21-12 - Un módulo en blanco no filtra")
    void moduloEnBlanco() {
        pacientes.save(paciente(1L));
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, " ", null, null);

        assertTrue(estadisticas.getFilas().stream().anyMatch(f -> "PACIENTES".equals(f.getModulo())));
        assertTrue(estadisticas.getFilas().stream().anyMatch(f -> "CITAS".equals(f.getModulo())));
    }

    @Test
    @DisplayName("TC-CU-21-13 - Filtrar por rol")
    void filtrarPorRol() {
        usuarios.save(new Usuario("u1", "u1", "Usuario Uno", EnumSet.of(Rol.MEDICO), true));
        pacientes.save(paciente(1L));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, Rol.MEDICO, null);

        assertFalse(estadisticas.getFilas().isEmpty());
        assertTrue(estadisticas.getFilas().stream()
                .allMatch(f -> "MEDICO".equals(f.getRol())));
    }

    @Test
    @DisplayName("TC-CU-21-14 - Filtrar por tipo de prueba existente")
    void filtrarPorTipoExistente() {
        solicitudes.save(solicitud(1L, "Radiografía de tórax",
                Instant.parse("2026-11-10T10:00:00Z")));
        solicitudes.save(solicitud(2L, "TAC abdominal con contraste",
                Instant.parse("2026-11-11T10:00:00Z")));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, 1L);

        assertFalse(estadisticas.getFilas().isEmpty());
        assertTrue(estadisticas.getFilas().stream()
                .allMatch(f -> "Radiografía de tórax".equals(f.getTipoPrueba())));
    }

    @Test
    @DisplayName("TC-CU-21-15 - Filtrar por tipo inexistente")
    void filtrarPorTipoInexistente() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(administrador,
                DESDE, HASTA, null, null, 999L));
    }

    @Test
    @DisplayName("TC-CU-21-16 - Periodo invertido")
    void periodoInvertido() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(administrador,
                HASTA, DESDE, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-17 - Fecha desde nula")
    void desdeNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(administrador,
                null, HASTA, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-18 - Fecha hasta nula")
    void hastaNula() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(administrador,
                DESDE, null, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-19 - El médico no consulta estadísticas")
    void medicoNoConsulta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(medico, DESDE, HASTA, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-20 - El administrativo no consulta estadísticas")
    void administrativoNoConsulta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(administrativo, DESDE, HASTA, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-21 - Una sesión nula es rechazada")
    void sesionNula() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(null, DESDE, HASTA, null, null, null));
    }

    @Test
    @DisplayName("TC-CU-21-22 - Las filas se ordenan por módulo, rol, tipo y estado")
    void filasOrdenadas() {
        pacientes.save(paciente(1L));
        doctores.save(doctor(2L));
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, "CONFIRMADA",
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        List<FilaEstadistica> esperadas = new ArrayList<>(estadisticas.getFilas());
        esperadas.sort(Comparator.comparing(FilaEstadistica::getModulo)
                .thenComparing(FilaEstadistica::getRol)
                .thenComparing(FilaEstadistica::getTipoPrueba)
                .thenComparing(FilaEstadistica::getEstado));
        assertEquals(esperadas, estadisticas.getFilas());
    }

    @Test
    @DisplayName("TC-CU-21-23 - Agregar varias filas del mismo módulo")
    void agregarVariosPacientes() {
        pacientes.save(paciente(1L));
        pacientes.save(paciente(2L));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals(2, fila(estadisticas, "PACIENTES").orElseThrow().getCantidad());
    }

    @Test
    @DisplayName("TC-CU-21-24 - Los datos sin tipo o estado usan marcadores")
    void datosSinTipoNiEstado() {
        solicitudes.save(new SolicitudPrueba(null, Instant.parse("2026-11-10T10:00:00Z"),
                Prioridad.ORDINARIA, "indicación", "justificación", EstadoSolicitud.PENDIENTE,
                paciente(1L), doctor(2L), null, false, null, false, false, "v1", "validador"));
        citas.save(new Cita(null, LocalDate.of(2026, 11, 30), null, null,
                paciente(1L), doctor(2L)));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        assertEquals("SIN_TIPO", fila(estadisticas, "SOLICITUDES").orElseThrow().getTipoPrueba());
        assertEquals("SIN_ESTADO", fila(estadisticas, "CITAS").orElseThrow().getEstado());
    }

    @Test
    @DisplayName("TC-CU-21-25 - Exportar el reporte a CSV")
    void exportarCsv() {
        pacientes.save(paciente(1L));
        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, DESDE,
                HASTA, null, null, null);

        String csv = servicio.exportar(administrador, estadisticas);

        assertTrue(csv.startsWith("Modulo;Rol;TipoPrueba;Estado;Cantidad"));
        assertTrue(csv.contains("PACIENTES;TODOS;TODOS;TODOS;1"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|EXPORTACION_ESTADISTICAS")));
    }

    @Test
    @DisplayName("TC-CU-21-26 - Exportar un reporte vacío")
    void exportarVacio() {
        assertEquals("Modulo;Rol;TipoPrueba;Estado;Cantidad\n",
                servicio.exportar(administrador, new EstadisticasGlobales()));
    }

    @Test
    @DisplayName("TC-CU-21-27 - Exportar estadísticas nulas")
    void exportarNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.exportar(administrador, null));
    }

    @Test
    @DisplayName("TC-CU-21-28 - El médico no exporta estadísticas")
    void medicoNoExporta() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.exportar(medico, new EstadisticasGlobales()));
    }

    private Optional<FilaEstadistica> fila(EstadisticasGlobales estadisticas, String modulo) {
        return estadisticas.getFilas().stream()
                .filter(f -> modulo.equals(f.getModulo()))
                .findFirst();
    }

    private List<FilaEstadistica> filasDe(EstadisticasGlobales estadisticas, String modulo) {
        return estadisticas.getFilas().stream()
                .filter(f -> modulo.equals(f.getModulo()))
                .toList();
    }

    private Paciente paciente(Long id) {
        return SoporteAceptacion.paciente(id, "0000000" + id + "A");
    }

    private Doctor doctor(Long id) {
        return SoporteAceptacion.doctor(id, "0000000" + id + "B");
    }

    private TipoPrueba tipo(String nombre) {
        return new TipoPrueba(1L, nombre, null, "Sala", 30, null, false, false, null,
                Prioridad.ORDINARIA, true);
    }

    private SolicitudPrueba solicitud(Long id, String tipoNombre, Instant fecha) {
        return new SolicitudPrueba(id, fecha, Prioridad.ORDINARIA, "indicación", "justificación",
                EstadoSolicitud.PENDIENTE, paciente(1L), doctor(2L), tipo(tipoNombre), false,
                null, false, false, "v1", "validador");
    }
}
