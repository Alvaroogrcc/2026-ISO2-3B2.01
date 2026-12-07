package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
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
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.RegistroRealizacion;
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

class EstadoSolicitudesServiceImplTest {

    private EstadoSolicitudesService servicio;
    private AuditoriaStub auditoria;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private CitaRepositoryMemoria citas;
    private RegistroRealizacionRepositoryMemoria registros;
    private ParametrosMaestrosRepositoryMemoria parametros;
    private Doctor doctor;
    private Paciente pacienteUno;
    private TipoPrueba tipoPrueba;
    private Cita citaOcupada;
    private SolicitudPrueba pendiente;
    private SolicitudPrueba citada;
    private SolicitudPrueba otraRealizada;
    private SolicitudPrueba informada;
    private SolicitudPrueba sinPaciente;
    private SolicitudPrueba paraCancelar;
    private Usuario medico;
    private Usuario otroMedico;
    private Usuario medicoTercero;
    private Usuario medicoSinDni;
    private Usuario administrativo;
    private Usuario administrador;
    private Usuario pacienteUser;
    private LocalDate lunes;

    @BeforeEach
    void setUp() {
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        DoctorRepositoryMemoria doctores = new DoctorRepositoryMemoria();
        citas = new CitaRepositoryMemoria();
        registros = new RegistroRealizacionRepositoryMemoria();
        parametros = new ParametrosMaestrosRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new EstadoSolicitudesServiceImpl(solicitudes, doctores, citas, registros,
                parametros, auditoria);

        lunes = LocalDate.of(2026, 11, 30);
        doctor = doctor(doctores, 1L, "00000002B");
        doctor(doctores, 2L, "00000003C");
        doctor(doctores, 3L, "00000006F");
        pacienteUno = paciente(1L, "00000001A");
        paciente(2L, "00000002B");
        tipoPrueba = tipoPrueba();

        pendiente = solicitud(doctor, pacienteUno, EstadoSolicitud.PENDIENTE,
                "2026-11-20T09:00:00Z", Prioridad.ORDINARIA);
        citada = solicitud(doctor, pacienteUno, EstadoSolicitud.CITADA,
                "2026-11-22T09:00:00Z", Prioridad.PREFERENTE);
        otraRealizada = solicitud(doctor2(), paciente(2L, "00000002B"),
                EstadoSolicitud.REALIZADA, "2026-11-10T09:00:00Z", Prioridad.URGENTE);
        informada = solicitud(doctor, pacienteUno, EstadoSolicitud.INFORMADA,
                "2026-11-05T09:00:00Z", Prioridad.ORDINARIA);
        sinPaciente = solicitud(doctor, null, EstadoSolicitud.PENDIENTE,
                "2026-11-01T09:00:00Z", Prioridad.ORDINARIA);
        sinPaciente.setTipoPrueba(null);
        solicitudes.save(sinPaciente);
        paraCancelar = solicitud(doctor, pacienteUno, EstadoSolicitud.CITADA,
                "2026-11-29T09:00:00Z", Prioridad.ORDINARIA);

        citaOcupada = citas.save(new Cita(null, lunes, LocalTime.of(8, 0), "CONFIRMADA",
                pacienteUno, doctor));
        citas.save(new Cita(null, lunes, LocalTime.of(8, 30), "CONFIRMADA",
                pacienteUno, doctor));
        citas.save(new Cita(null, lunes, LocalTime.of(9, 0), "CANCELADA",
                pacienteUno, doctor));

        registros.save(new RegistroRealizacion(null, citaOcupada.getId(), pendiente.getId(),
                pacienteUno.getId(), "REALIZADA", Instant.now(), null));
        registros.save(new RegistroRealizacion(null, 999L, citada.getId(),
                pacienteUno.getId(), "REALIZADA", Instant.now(), null));

        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(8, 0), LocalTime.of(10, 0), 30, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.MONDAY,
                LocalTime.of(7, 0), LocalTime.of(8, 0), 30, false));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.WEDNESDAY,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 30, true));
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.WEDNESDAY,
                LocalTime.of(9, 0), LocalTime.of(11, 0), 30, true));
        medico = usuario("u-medico", "00000002B", Rol.MEDICO);
        otroMedico = usuario("u-otro", "00000003C", Rol.MEDICO);
        medicoTercero = usuario("u-tercero", "00000006F", Rol.MEDICO);
        medicoSinDni = usuario("u-sin", null, Rol.MEDICO);
        administrativo = usuario("u-adm", "00000004D", Rol.ADMINISTRATIVO);
        administrador = usuario("u-admin", "00000005E", Rol.ADMINISTRADOR_SISTEMA);
        pacienteUser = usuario("u-pac", "00000001A", Rol.PACIENTE);
    }

    @Test
    void listaSoloLasSolicitudesDelMedicoOrdenadas() {
        List<SolicitudEstado> resultado = servicio.listarMisSolicitudes(medico);

        assertEquals(5, resultado.size());
        assertEquals(paraCancelar.getId(), resultado.get(0).getSolicitudId());
        assertEquals(sinPaciente.getId(), resultado.get(resultado.size() - 1).getSolicitudId());
        assertTrue(resultado.stream().noneMatch(
                s -> otraRealizada.getId().equals(s.getSolicitudId())));
        SolicitudEstado primera = resultado.stream()
                .filter(s -> pendiente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals(citaOcupada.getId(), primera.getCitaId());
        assertEquals(lunes, primera.getFechaCita());
        assertEquals(LocalTime.of(8, 0), primera.getHoraCita());
        assertEquals("CONFIRMADA", primera.getEstadoCita());
        SolicitudEstado sinDatos = resultado.stream()
                .filter(s -> sinPaciente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertNull(sinDatos.getPacienteId());
        assertNull(sinDatos.getTipoPruebaId());
        assertNull(sinDatos.getTipoPruebaNombre());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    void devuelveVacioParaUnMedicoSinSolicitudes() {
        assertTrue(servicio.listarMisSolicitudes(medicoTercero).isEmpty());
    }

    @Test
    void rechazaUsuariosNoMedicosOSinDni() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(medicoSinDni));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(pacienteUser));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisSolicitudes(null));
    }

    @Test
    void obtieneDetallePropioYRechazaElAjeno() {
        SolicitudEstado detalle = servicio.obtenerDetalle(medico, pendiente.getId());
        assertEquals(pendiente.getId(), detalle.getSolicitudId());
        assertEquals("Paciente Demo", detalle.getPacienteNombre());

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(medico, otraRealizada.getId()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerDetalle(medico, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(medico, 999L));
    }

    @Test
    void calculaLaDisponibilidadDeLaAgenda() {
        List<HuecoAgenda> disponibilidad =
                servicio.listarDisponibilidadAgenda(medico, lunes, lunes.plusDays(2));

        assertEquals(2, disponibilidad.size());
        HuecoAgenda lunesAgenda = disponibilidad.get(0);
        assertEquals(lunes, lunesAgenda.getFecha());
        assertEquals(4, lunesAgenda.getSlotsTotales());
        assertEquals(2, lunesAgenda.getSlotsOcupados());
        assertEquals(2, lunesAgenda.getSlotsLibres());
        assertEquals(List.of(LocalTime.of(9, 0), LocalTime.of(9, 30)),
                lunesAgenda.getHorasLibres());
        HuecoAgenda miercolesAgenda = disponibilidad.get(1);
        assertEquals(LocalTime.of(9, 0), miercolesAgenda.getHoraInicio());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_AGENDA")));
    }

    @Test
    void agendaSinHorarioDevuelveVacioYPeriodoInvalidoFalla() {
        assertTrue(servicio.listarDisponibilidadAgenda(medico,
                LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3)).isEmpty());
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, null, lunes));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, lunes, null));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico, lunes.plusDays(1), lunes));
    }

    @Test
    void horarioInvalidoLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.TUESDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), 0, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void actualizaEstadoYElMedicoLoVe() {
        SolicitudEstado actualizada = servicio.actualizarEstado(administrativo,
                pendiente.getId(), EstadoSolicitud.CITADA);

        assertEquals(EstadoSolicitud.CITADA, actualizada.getEstado());
        SolicitudEstado desdeMedico = servicio.listarMisSolicitudes(medico).stream()
                .filter(s -> pendiente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals(EstadoSolicitud.CITADA, desdeMedico.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|CAMBIO_ESTADO")));

        assertEquals(EstadoSolicitud.CANCELADA, servicio.actualizarEstado(administrador,
                paraCancelar.getId(), EstadoSolicitud.CANCELADA).getEstado());
    }

    @Test
    void respetaLasTransicionesDeEstado() {
        assertEquals(EstadoSolicitud.INFORMADA, servicio.actualizarEstado(administrativo,
                otraRealizada.getId(), EstadoSolicitud.INFORMADA).getEstado());
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, pendiente.getId(),
                        EstadoSolicitud.REALIZADA));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, informada.getId(),
                        EstadoSolicitud.CANCELADA));
    }

    @Test
    void rechazaActualizacionesSinPermisoONulas() {
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(medico,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(pacienteUser,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(null,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(
                administrativo, null, EstadoSolicitud.CITADA));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(
                administrativo, pendiente.getId(), null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizarEstado(
                administrativo, 999L, EstadoSolicitud.CITADA));
    }

    @Test
    void cubreCitasSinHoraYRegistrosSinCita() {
        citas.save(new Cita(null, lunes, null, "CONFIRMADA", pacienteUno, doctor));
        registros.save(new RegistroRealizacion(null, null, informada.getId(),
                pacienteUno.getId(), "REALIZADA", Instant.now(), null));

        List<SolicitudEstado> resultado = servicio.listarMisSolicitudes(medico);
        SolicitudEstado informadaDto = resultado.stream()
                .filter(s -> informada.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertNull(informadaDto.getCitaId());

        HuecoAgenda agenda = servicio.listarDisponibilidadAgenda(medico, lunes, lunes).get(0);
        assertEquals(2, agenda.getSlotsOcupados());
    }

    @Test
    void cubreSolicitudSinDoctorYPacienteSinNombre() {
        Paciente sinNombre = new Paciente();
        sinNombre.setId(9L);
        sinNombre.setDni("00000009Z");
        SolicitudPrueba sinNombreSolicitud = solicitud(doctor, sinNombre,
                EstadoSolicitud.PENDIENTE, "2026-11-30T09:00:00Z", Prioridad.ORDINARIA);
        SolicitudPrueba sinDoctor = solicitud(null, pacienteUno, EstadoSolicitud.PENDIENTE,
                "2026-11-30T10:00:00Z", Prioridad.ORDINARIA);

        SolicitudEstado dto = servicio.listarMisSolicitudes(medico).stream()
                .filter(s -> sinNombreSolicitud.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals("", dto.getPacienteNombre());
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(medico, sinDoctor.getId()));
    }

    @Test
    void horarioSinHoraInicioLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.THURSDAY,
                null, LocalTime.of(10, 0), 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3)));
    }

    @Test
    void horarioSinHoraFinLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.FRIDAY,
                LocalTime.of(9, 0), null, 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 4)));
    }

    @Test
    void horarioSinDuracionLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.SATURDAY,
                LocalTime.of(9, 0), LocalTime.of(10, 0), null, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5)));
    }

    @Test
    void horarioConInicioPosteriorLanzaValidacion() {
        parametros.saveHorario(new HorarioAtencion(null, DayOfWeek.SUNDAY,
                LocalTime.of(10, 0), LocalTime.of(9, 0), 30, true));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarDisponibilidadAgenda(medico,
                        LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 6)));
    }

    private Doctor doctor2() {
        Doctor otro = new Doctor();
        otro.setId(2L);
        otro.setDni("00000003C");
        otro.setNombre("Otro");
        otro.setApellidos("Médico");
        return otro;
    }

    private Doctor doctor(DoctorRepositoryMemoria repositorio, Long id, String dni) {
        Doctor doctor = new Doctor();
        doctor.setId(id);
        doctor.setDni(dni);
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        return repositorio.save(doctor);
    }

    private Paciente paciente(Long id, String dni) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setDni(dni);
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        return paciente;
    }

    private TipoPrueba tipoPrueba() {
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("TAC abdominal");
        tipo.setModalidad(Modalidad.TAC);
        return tipo;
    }

    private SolicitudPrueba solicitud(Doctor doctor, Paciente paciente, EstadoSolicitud estado,
                                      String fecha, Prioridad prioridad) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setDoctor(doctor);
        solicitud.setPaciente(paciente);
        solicitud.setTipoPrueba(tipoPrueba);
        solicitud.setEstado(estado);
        solicitud.setFechaSolicitud(Instant.parse(fecha));
        solicitud.setPrioridad(prioridad);
        solicitud.setIndicacionClinica("Indicación ficticia");
        solicitud.setJustificacion("Justificación ficticia");
        return solicitudes.save(solicitud);
    }

    private Usuario usuario(String id, String dni, Rol rol) {
        return dni == null
                ? new Usuario(id, id, id, EnumSet.of(rol))
                : new Usuario(id, id, id, dni, EnumSet.of(rol));
    }
}
