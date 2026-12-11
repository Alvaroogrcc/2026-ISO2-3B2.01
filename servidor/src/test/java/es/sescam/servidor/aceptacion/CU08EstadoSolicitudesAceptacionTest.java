package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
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
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.HuecoAgenda;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.SolicitudEstado;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadoSolicitudesService;
import es.sescam.servidor.service.EstadoSolicitudesServiceImpl;

/**
 * Aceptación CU-08: consulta del estado de solicitudes y agendas.
 */
class CU08EstadoSolicitudesAceptacionTest {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 30);

    private SolicitudPruebaRepositoryMemoria solicitudes;
    private DoctorRepositoryMemoria doctores;
    private CitaRepositoryMemoria citas;
    private ParametrosMaestrosRepositoryMemoria parametros;
    private AuditoriaStub auditoria;
    private EstadoSolicitudesService servicio;
    private Doctor doctor;
    private Paciente paciente;
    private TipoPrueba tipo;
    private SolicitudPrueba solicitud;
    private Usuario medico;
    private Usuario administrativo;
    private Usuario administrador;

    @BeforeEach
    void setUp() {
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        parametros = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadoSolicitudesServiceImpl(solicitudes, doctores, citas,
                new RegistroRealizacionRepositoryMemoria(), parametros, auditoria);

        doctor = SoporteAceptacion.doctor(1L, "00000002B");
        doctores.save(doctor);
        paciente = SoporteAceptacion.paciente(1L, "00000001A");
        tipo = new TipoPrueba(10L, "Radiografía de tórax", null, "Sala RX-1", 30,
                null, false, false, null, Prioridad.ORDINARIA, true);

        solicitud = solicitudes.save(nuevaSolicitud(doctor, paciente,
                Instant.parse("2026-11-20T09:00:00Z"), EstadoSolicitud.PENDIENTE));
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 0), "CONFIRMADA", paciente, doctor));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 30, true));

        medico = SoporteAceptacion.usuarioConDni("u-med-1", "00000002B", Rol.MEDICO);
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
    }

    @Test
    @DisplayName("TC-CU-08-01 - El médico lista sus solicitudes de más reciente a más antigua")
    void listaSolicitudesOrdenadas() {
        SolicitudPrueba reciente = solicitudes.save(nuevaSolicitud(doctor, paciente,
                Instant.parse("2026-11-22T09:00:00Z"), EstadoSolicitud.CITADA));

        List<SolicitudEstado> lista = servicio.listarMisSolicitudes(medico);

        assertEquals(2, lista.size());
        assertEquals(reciente.getId(), lista.get(0).getSolicitudId());
        assertEquals(solicitud.getId(), lista.get(1).getSolicitudId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-08-02 - Un médico sin solicitudes obtiene una lista vacía")
    void listaVaciaSinSolicitudes() {
        Doctor otro = doctores.save(SoporteAceptacion.doctor(2L, "00000003C"));
        Usuario otroMedico = SoporteAceptacion.usuarioConDni("u-med-2", "00000003C", Rol.MEDICO);

        assertTrue(servicio.listarMisSolicitudes(otroMedico).isEmpty());
        assertEquals(2L, otro.getId());
    }

    @Test
    @DisplayName("TC-CU-08-03 - El médico consulta el detalle de su solicitud")
    void detallePropio() {
        SolicitudEstado detalle = servicio.obtenerDetalle(medico, solicitud.getId());

        assertEquals(EstadoSolicitud.PENDIENTE, detalle.getEstado());
        assertEquals(solicitud.getId(), detalle.getSolicitudId());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_DETALLE")));
    }

    @Test
    @DisplayName("TC-CU-08-04 - La agenda excluye las citas canceladas y calcula huecos")
    void agendaExcluyeCanceladas() {
        citas.save(new Cita(null, LUNES, LocalTime.of(8, 30), "CANCELADA", paciente, doctor));

        List<HuecoAgenda> agenda = servicio.listarDisponibilidadAgenda(medico, LUNES, LUNES);

        assertEquals(1, agenda.size());
        HuecoAgenda hueco = agenda.get(0);
        assertEquals(4, hueco.getSlotsTotales());
        assertEquals(1, hueco.getSlotsOcupados());
        assertEquals(3, hueco.getHorasLibres().size());
        assertFalse(hueco.getHorasLibres().isEmpty());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_AGENDA")));
    }

    @Test
    @DisplayName("TC-CU-08-05 - Admisión asigna cita y el médico ve el nuevo estado")
    void administrativoAsignaCita() {
        SolicitudEstado actualizado = servicio.actualizarEstado(administrativo,
                solicitud.getId(), EstadoSolicitud.CITADA);

        assertEquals(EstadoSolicitud.CITADA, actualizado.getEstado());
        assertEquals(EstadoSolicitud.CITADA,
                servicio.obtenerDetalle(medico, solicitud.getId()).getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|CAMBIO_ESTADO")));
    }

    @Test
    @DisplayName("TC-CU-08-06 - El administrador cancela una solicitud citada")
    void administradorCancela() {
        servicio.actualizarEstado(administrativo, solicitud.getId(), EstadoSolicitud.CITADA);

        SolicitudEstado cancelada = servicio.actualizarEstado(administrador,
                solicitud.getId(), EstadoSolicitud.CANCELADA);

        assertEquals(EstadoSolicitud.CANCELADA, cancelada.getEstado());
    }

    @Test
    @DisplayName("TC-CU-08-07 - Admisión marca una cita citada como realizada")
    void administrativoMarcaRealizada() {
        servicio.actualizarEstado(administrativo, solicitud.getId(), EstadoSolicitud.CITADA);

        SolicitudEstado realizada = servicio.actualizarEstado(administrativo,
                solicitud.getId(), EstadoSolicitud.REALIZADA);

        assertEquals(EstadoSolicitud.REALIZADA, realizada.getEstado());
    }

    @Test
    @DisplayName("TC-CU-08-08 - Una transición de estado no permitida se rechaza")
    void transicionNoPermitida() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(
                administrativo, solicitud.getId(), EstadoSolicitud.REALIZADA));
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());
    }

    @Test
    @DisplayName("TC-CU-08-09 - Admisión no consulta las solicitudes del médico")
    void administrativoNoLista() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(administrativo));
    }

    @Test
    @DisplayName("TC-CU-08-10 - El médico no puede cambiar el estado de una solicitud")
    void medicoNoCambiaEstado() {
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(medico,
                solicitud.getId(), EstadoSolicitud.CITADA));
    }

    @Test
    @DisplayName("TC-CU-08-11 - No se consulta el detalle de otro médico")
    void detalleDeOtroMedico() {
        Doctor otro = doctores.save(SoporteAceptacion.doctor(2L, "00000003C"));
        SolicitudPrueba ajena = solicitudes.save(nuevaSolicitud(otro, paciente,
                Instant.parse("2026-11-21T09:00:00Z"), EstadoSolicitud.PENDIENTE));

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(medico, ajena.getId()));
    }

    @Test
    @DisplayName("TC-CU-08-12 - Identificador nulo en el detalle")
    void detalleIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerDetalle(medico, null));
    }

    @Test
    @DisplayName("TC-CU-08-13 - Detalle de una solicitud inexistente")
    void detalleInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.obtenerDetalle(medico, 999L));
    }

    @Test
    @DisplayName("TC-CU-08-14 - Identificador nulo al actualizar el estado")
    void actualizarIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(administrativo,
                null, EstadoSolicitud.CITADA));
    }

    @Test
    @DisplayName("TC-CU-08-15 - Estado nulo al actualizar")
    void actualizarEstadoNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, solicitud.getId(), null));
    }

    @Test
    @DisplayName("TC-CU-08-16 - El periodo de agenda invertido se rechaza")
    void periodoInvertido() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, LUNES, LUNES.minusDays(1)));
    }

    @Test
    @DisplayName("TC-CU-08-17 - Fecha de inicio de agenda nula")
    void fechaInicioAgendaNula() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, null, LUNES));
    }

    @Test
    @DisplayName("TC-CU-08-18 - Un usuario nulo no lista solicitudes")
    void usuarioNuloNoLista() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(null));
    }

    @Test
    @DisplayName("TC-CU-08-19 - Un médico con DNI no registrado no puede consultar")
    void medicoNoRegistrado() {
        Usuario desconocido = SoporteAceptacion.usuarioConDni("u-med-x", "00000077X", Rol.MEDICO);

        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(desconocido));
    }

    private SolicitudPrueba nuevaSolicitud(Doctor doctorSolicitud, Paciente pacienteSolicitud,
            Instant fecha, EstadoSolicitud estado) {
        return new SolicitudPrueba(null, fecha, Prioridad.ORDINARIA,
                "Indicación clínica ficticia", "Justificación clínica ficticia", estado,
                pacienteSolicitud, doctorSolicitud, tipo, false, null, false, false,
                "v1", "medico-demo");
    }
}
