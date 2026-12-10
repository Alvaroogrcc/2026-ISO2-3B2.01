package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.AdherenciaSeguimientoMedico;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadisticasMedico;
import es.sescam.servidor.model.EstadoSeguimiento;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.model.UsoRecursoMedico;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SeguimientoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaMedicoServiceImpl;

/**
 * Aceptación CU-11: estadísticas personales del médico.
 */
class CU11EstadisticaMedicoAceptacionTest {

    private static final LocalDate DESDE = LocalDate.of(2026, 11, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 11, 30);

    private DoctorRepositoryMemoria doctores;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private CitaRepositoryMemoria citas;
    private RegistroRealizacionRepositoryMemoria registros;
    private SeguimientoRepositoryMemoria seguimientos;
    private EstadisticaMedicoServiceImpl servicio;
    private AuditoriaStub auditoria;
    private Doctor doctor;
    private Usuario medico;
    private TipoPrueba tipo;

    @BeforeEach
    void setUp() {
        doctores = new DoctorRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        registros = new RegistroRealizacionRepositoryMemoria();
        seguimientos = new SeguimientoRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadisticaMedicoServiceImpl(doctores, solicitudes, citas, registros,
                seguimientos, auditoria);

        doctor = doctores.save(SoporteAceptacion.doctor(1L, "00000002B"));
        medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);
        tipo = new TipoPrueba(1L, "TAC", Modalidad.TAC, "Sala TAC", 20,
                "Ayunas", false, false, "Sin requisitos", Prioridad.ORDINARIA, false);
    }

    @Test
    @DisplayName("TC-CU-11-01 - El médico consulta tiempos de espera, recursos y adherencia")
    void consultaEstadisticasCompletas() {
        SolicitudPrueba primera = solicitudes.save(
                solicitud("2026-11-01T12:00:00Z", tipo, doctor));
        solicitudes.save(solicitud("2026-11-10T12:00:00Z", tipo, doctor));
        solicitudes.save(solicitud("2026-11-12T12:00:00Z", tipo,
                SoporteAceptacion.doctor(2L, "00000003C")));

        RegistroRealizacion registro = new RegistroRealizacion();
        registro.setSolicitudId(primera.getId());
        registro.setFechaHoraRealizacion(Instant.parse("2026-11-06T12:00:00Z"));
        registros.save(registro);

        Cita citaPendiente = citas.save(new Cita(null, LocalDate.of(2026, 11, 15),
                LocalTime.of(9, 0), "PENDIENTE", null, doctor));
        Cita citaCancelada = citas.save(new Cita(null, LocalDate.of(2026, 11, 20),
                LocalTime.of(9, 0), "CANCELADA", null, doctor));
        seguimientos.save(new Seguimiento(null, 1L, citaPendiente.getId(), 1L, 1,
                LocalDate.of(2026, 11, 15), EstadoSeguimiento.PENDIENTE));
        seguimientos.save(new Seguimiento(null, 1L, citaCancelada.getId(), 1L, 2,
                LocalDate.of(2026, 11, 20), EstadoSeguimiento.CANCELADO));

        EstadisticasMedico estadisticas = servicio.obtenerEstadisticas(medico, DESDE, HASTA);

        assertEquals(doctor.getId(), estadisticas.getDoctorId());
        assertEquals(DESDE, estadisticas.getDesde());
        assertEquals(HASTA, estadisticas.getHasta());
        assertEquals(2, estadisticas.getTotalSolicitudes());
        assertEquals(1, estadisticas.getSolicitudesConEspera());
        assertEquals(5.0, estadisticas.getTiempoEsperaMedioDias());

        assertEquals(1, estadisticas.getUsoRecursos().size());
        UsoRecursoMedico uso = estadisticas.getUsoRecursos().get(0);
        assertEquals("TAC", uso.getTipoPrueba());
        assertEquals("Sala TAC", uso.getRecurso());
        assertEquals(2, uso.getCantidadSolicitudes());
        assertEquals(40, uso.getDuracionTotalMinutos());

        assertEquals(2, estadisticas.getTotalSeguimientos());
        assertEquals(1, estadisticas.getSeguimientosAdheridos());
        assertEquals(50.0, estadisticas.getPorcentajeAdherencia());
        assertEquals(1, cantidadAdherencia(estadisticas, "PENDIENTE"));
        assertEquals(1, cantidadAdherencia(estadisticas, "CANCELADO"));

        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("estadisticas/medico/1")));
    }

    @Test
    @DisplayName("TC-CU-11-02 - Un periodo sin datos devuelve métricas a cero")
    void periodoSinDatos() {
        EstadisticasMedico estadisticas = servicio.obtenerEstadisticas(medico, DESDE, HASTA);

        assertEquals(0, estadisticas.getTotalSolicitudes());
        assertEquals(0.0, estadisticas.getTiempoEsperaMedioDias());
        assertEquals(0, estadisticas.getTotalSeguimientos());
        assertEquals(0.0, estadisticas.getPorcentajeAdherencia());
    }

    @Test
    @DisplayName("TC-CU-11-03 - Las solicitudes fuera del periodo se excluyen")
    void solicitudesFueraDelPeriodo() {
        solicitudes.save(solicitud("2026-10-26T12:00:00Z", tipo, doctor));

        assertEquals(0, servicio.obtenerEstadisticas(medico, DESDE, HASTA)
                .getTotalSolicitudes());
    }

    @Test
    @DisplayName("TC-CU-11-04 - Un periodo de un solo día incluye el límite")
    void periodoDeUnDia() {
        solicitudes.save(solicitud("2026-11-01T12:00:00Z", tipo, doctor));

        assertEquals(1, servicio.obtenerEstadisticas(medico, DESDE, DESDE)
                .getTotalSolicitudes());
    }

    @Test
    @DisplayName("TC-CU-11-05 - El administrativo no consulta estadísticas del médico")
    void administrativoNoConsulta() {
        Usuario administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(administrativo, DESDE, HASTA));
    }

    @Test
    @DisplayName("TC-CU-11-06 - Un médico no identificable no consulta estadísticas")
    void medicoNoIdentificable() {
        Usuario desconocido = SoporteAceptacion.usuarioConDni("u-med-2", "99999999X", Rol.MEDICO);

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(desconocido, DESDE, HASTA));
    }

    @Test
    @DisplayName("TC-CU-11-07 - Un usuario nulo es rechazado")
    void usuarioNulo() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerEstadisticas(null, DESDE, HASTA));
    }

    @Test
    @DisplayName("TC-CU-11-08 - Fecha desde nula")
    void desdeNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerEstadisticas(medico, null, HASTA));
    }

    @Test
    @DisplayName("TC-CU-11-09 - Fecha hasta nula")
    void hastaNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerEstadisticas(medico, DESDE, null));
    }

    @Test
    @DisplayName("TC-CU-11-10 - Periodo invertido")
    void periodoInvertido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerEstadisticas(medico, HASTA, DESDE));
    }

    @Test
    @DisplayName("TC-CU-11-11 - Una solicitud sin registro no cuenta en la espera")
    void solicitudSinRegistro() {
        solicitudes.save(solicitud("2026-11-05T12:00:00Z", tipo, doctor));

        EstadisticasMedico estadisticas = servicio.obtenerEstadisticas(medico, DESDE, HASTA);

        assertEquals(1, estadisticas.getTotalSolicitudes());
        assertEquals(0, estadisticas.getSolicitudesConEspera());
    }

    @Test
    @DisplayName("TC-CU-11-12 - Los seguimientos de otro médico se excluyen")
    void seguimientosDeOtroMedico() {
        Doctor otro = doctores.save(SoporteAceptacion.doctor(2L, "00000003C"));
        Cita citaAjena = citas.save(new Cita(null, LocalDate.of(2026, 11, 15),
                LocalTime.of(9, 0), "PENDIENTE", null, otro));
        seguimientos.save(new Seguimiento(null, 1L, citaAjena.getId(), 1L, 1,
                LocalDate.of(2026, 11, 15), EstadoSeguimiento.PENDIENTE));

        assertEquals(0, servicio.obtenerEstadisticas(medico, DESDE, HASTA)
                .getTotalSeguimientos());
    }

    private SolicitudPrueba solicitud(String fechaSolicitud, TipoPrueba tipoPrueba,
            Doctor doctorSolicitud) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setFechaSolicitud(Instant.parse(fechaSolicitud));
        solicitud.setTipoPrueba(tipoPrueba);
        solicitud.setDoctor(doctorSolicitud);
        return solicitud;
    }

    private long cantidadAdherencia(EstadisticasMedico estadisticas, String estado) {
        for (AdherenciaSeguimientoMedico fila : estadisticas.getAdherenciaPorEstado()) {
            if (estado.equals(fila.getEstadoSeguimiento())) {
                return fila.getCantidad();
            }
        }
        return 0;
    }
}
