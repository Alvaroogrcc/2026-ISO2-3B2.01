package es.sescam.servidor;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.model.Cita;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.HorarioAtencion;
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.RegistroRealizacion;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.model.TipoPrueba;
import es.sescam.servidor.repository.CitaRepositoryMemoria;
import es.sescam.servidor.repository.DoctorRepositoryMemoria;
import es.sescam.servidor.repository.ParametrosMaestrosRepositoryMemoria;
import es.sescam.servidor.repository.RegistroRealizacionRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadoSolicitudesServiceImpl;

/**
 * Clase base para las pruebas de {@link EstadoSolicitudesServiceImpl} con el setup
 * común y los helpers de construcción de datos de prueba (CU-08).
 */
abstract class EstadoSolicitudesServiceTestBase {

    EstadoSolicitudesServiceImpl servicio;
    AuditoriaStub auditoria;
    SolicitudPruebaRepositoryMemoria solicitudes;
    CitaRepositoryMemoria citas;
    RegistroRealizacionRepositoryMemoria registros;
    ParametrosMaestrosRepositoryMemoria parametros;
    Doctor doctor;
    Paciente pacienteUno;
    TipoPrueba tipoPrueba;
    Cita citaOcupada;
    SolicitudPrueba pendiente;
    SolicitudPrueba citada;
    SolicitudPrueba otraRealizada;
    SolicitudPrueba informada;
    SolicitudPrueba sinPaciente;
    SolicitudPrueba paraCancelar;
    Usuario medico;
    Usuario otroMedico;
    Usuario medicoTercero;
    Usuario medicoSinDni;
    Usuario administrativo;
    Usuario administrador;
    Usuario pacienteUser;
    LocalDate lunes;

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

    Doctor doctor2() {
        Doctor otro = new Doctor();
        otro.setId(2L);
        otro.setDni("00000003C");
        otro.setNombre("Otro");
        otro.setApellidos("Médico");
        return otro;
    }

    Doctor doctor(DoctorRepositoryMemoria repositorio, Long id, String dni) {
        Doctor doctor = new Doctor();
        doctor.setId(id);
        doctor.setDni(dni);
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        return repositorio.save(doctor);
    }

    Paciente paciente(Long id, String dni) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setDni(dni);
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        return paciente;
    }

    TipoPrueba tipoPrueba() {
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("TAC abdominal");
        tipo.setModalidad(Modalidad.TAC);
        return tipo;
    }

    SolicitudPrueba solicitud(Doctor doctor, Paciente paciente, EstadoSolicitud estado,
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

    Usuario usuario(String id, String dni, Rol rol) {
        return dni == null
                ? new Usuario(id, id, id, EnumSet.of(rol))
                : new Usuario(id, id, id, dni, EnumSet.of(rol));
    }
}
