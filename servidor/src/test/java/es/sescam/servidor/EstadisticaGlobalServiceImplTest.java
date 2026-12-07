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
import es.sescam.servidor.catalogo.CatalogoPruebasStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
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
import es.sescam.servidor.model.Modalidad;
import es.sescam.servidor.model.Notificacion;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.Prioridad;
import es.sescam.servidor.model.Seguimiento;
import es.sescam.servidor.model.SolicitudPrueba;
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

class EstadisticaGlobalServiceImplTest {

    private EstadisticaGlobalService servicio;
    private AuditoriaStub auditoria;
    private PacienteRepositoryMemoria pacientes;
    private DoctorRepositoryMemoria doctores;
    private UsuarioRepositoryMemoria usuarios;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private CitaRepositoryMemoria citas;
    private InformeClinicoRepositoryMemoria informes;
    private NotificacionRepositoryMemoria notificaciones;
    private ListaEsperaRepositoryMemoria listas;
    private SeguimientoRepositoryMemoria seguimientos;
    private CatalogoPruebasStub catalogo;
    private LocalDate desde;
    private LocalDate hasta;
    private Usuario administrador;
    private Paciente paciente;
    private Doctor doctor;
    private TipoPrueba rx;
    private TipoPrueba tac;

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
        catalogo = new CatalogoPruebasStub();
        auditoria = new AuditoriaStub();
        servicio = new EstadisticaGlobalServiceImpl(pacientes, doctores, usuarios,
                solicitudes, citas, informes, notificaciones, listas, seguimientos, catalogo,
                auditoria);
        desde = LocalDate.of(2026, 11, 1);
        hasta = LocalDate.of(2026, 11, 30);

        paciente = paciente(1L, "00000001A");
        pacientes.save(paciente);
        pacientes.save(paciente(2L, "00000002B"));
        doctor = doctor(1L);
        doctores.save(doctor);
        administrador = usuario("u-admin", "Administrador", Rol.ADMINISTRADOR_SISTEMA);
        usuarios.save(administrador);
        usuarios.save(usuario("u-med", "Médico", Rol.MEDICO));
        usuarios.save(new Usuario("u-mixto", "mixto", "Mixto",
                EnumSet.of(Rol.ADMINISTRADOR_SISTEMA, Rol.MEDICO)));

        rx = catalogo.obtenerPorId(1L).orElseThrow();
        tac = catalogo.obtenerPorId(2L).orElseThrow();
        solicitud(rx, EstadoSolicitud.INFORMADA, "2026-11-12T09:00:00Z");
        solicitud(tac, EstadoSolicitud.PENDIENTE, "2026-11-10T09:00:00Z");
        solicitud(tac, EstadoSolicitud.PENDIENTE, "2026-10-01T09:00:00Z");

        citas.save(new Cita(null, LocalDate.of(2026, 11, 15), LocalTime.of(8, 0),
                "CONFIRMADA", paciente, doctor));
        citas.save(new Cita(null, LocalDate.of(2026, 11, 16), LocalTime.of(9, 0),
                "CANCELADA", paciente, doctor));
        citas.save(new Cita(null, LocalDate.of(2026, 12, 15), LocalTime.of(10, 0),
                "CONFIRMADA", paciente, doctor));

        solicitudInformada().ifPresent(solicitud -> informes.save(new InformeClinico(null,
                Instant.parse("2026-11-18T09:00:00Z"), "Contenido", "Conclusión",
                EstadoInforme.FIRMADO, solicitud, paciente, doctor)));

        notificaciones.save(notificacion(EstadoNotificacion.ENVIADA,
                "2026-11-19T09:00:00Z"));
        notificaciones.save(notificacion(EstadoNotificacion.FALLIDA,
                "2026-11-20T09:00:00Z"));
        notificaciones.save(notificacion(EstadoNotificacion.ENVIADA,
                "2026-10-01T09:00:00Z"));

        listas.save(lista(tac, EstadoListaEspera.ASIGNADA, "2026-11-21T09:00:00Z"));
        listas.save(lista(rx, EstadoListaEspera.ASIGNADA, "2026-10-01T09:00:00Z"));

        seguimientos.save(seguimiento(EstadoSeguimiento.PENDIENTE,
                LocalDate.of(2026, 11, 22)));
        seguimientos.save(seguimiento(EstadoSeguimiento.PENDIENTE,
                LocalDate.of(2026, 12, 20)));
    }

    @Test
    void agregaTodosLosModulosDelPeriodo() {
        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, desde,
                hasta, null, null, null);

        assertEquals(13, estadisticas.getFilas().size());
        assertEquals(2, cantidad(estadisticas, "PACIENTES", "TODOS", "TODOS", "TODOS"));
        assertEquals(1, cantidad(estadisticas, "MEDICOS", "TODOS", "TODOS", "TODOS"));
        assertEquals(2, cantidad(estadisticas, "USUARIOS", "ADMINISTRADOR_SISTEMA",
                "TODOS", "TODOS"));
        assertEquals(2, cantidad(estadisticas, "USUARIOS", "MEDICO", "TODOS", "TODOS"));
        assertEquals(1, cantidad(estadisticas, "SOLICITUDES", "TODOS", "TAC abdominal con contraste",
                "PENDIENTE"));
        assertEquals(1, cantidad(estadisticas, "SOLICITUDES", "TODOS",
                "Radiografía de tórax", "INFORMADA"));
        assertEquals(1, cantidad(estadisticas, "CITAS", "TODOS", "TODOS", "CONFIRMADA"));
        assertEquals(1, cantidad(estadisticas, "CITAS", "TODOS", "TODOS", "CANCELADA"));
        assertEquals(1, cantidad(estadisticas, "INFORMES", "TODOS", "TODOS", "FIRMADO"));
        assertEquals(1, cantidad(estadisticas, "NOTIFICACIONES", "TODOS", "TODOS", "ENVIADA"));
        assertEquals(1, cantidad(estadisticas, "NOTIFICACIONES", "TODOS", "TODOS", "FALLIDA"));
        assertEquals(1, cantidad(estadisticas, "LISTAS_ESPERA", "TODOS", "TAC abdominal con contraste",
                "ASIGNADA"));
        assertEquals(1, cantidad(estadisticas, "SEGUIMIENTOS", "TODOS", "TODOS", "PENDIENTE"));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ESTADISTICAS")));
    }

    @Test
    void filtraPorModuloRolTipoYPeriodo() {
        EstadisticasGlobales porModulo = servicio.obtenerEstadisticas(administrador, desde,
                hasta, " citas ", null, null);
        assertEquals(2, porModulo.getFilas().size());
        assertTrue(porModulo.getFilas().stream()
                .allMatch(fila -> "CITAS".equals(fila.getModulo())));

        EstadisticasGlobales porRol = servicio.obtenerEstadisticas(administrador, desde, hasta,
                null, Rol.MEDICO, null);
        assertEquals(1, porRol.getFilas().size());
        assertEquals("USUARIOS", porRol.getFilas().get(0).getModulo());
        assertEquals("MEDICO", porRol.getFilas().get(0).getRol());

        EstadisticasGlobales porTipo = servicio.obtenerEstadisticas(administrador, desde, hasta,
                null, null, 2L);
        assertEquals(2, porTipo.getFilas().size());
        assertTrue(porTipo.getFilas().stream()
                .allMatch(fila -> "TAC abdominal con contraste".equals(fila.getTipoPrueba())));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(
                administrador, desde, hasta, null, null, 99L));
    }

    @Test
    void validaAdministradorYPeriodo() {
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerEstadisticas(
                usuario("u-adm", "Adm", Rol.ADMINISTRATIVO), desde, hasta, null, null, null));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerEstadisticas(
                usuario("u-med", "Med", Rol.MEDICO), desde, hasta, null, null, null));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerEstadisticas(null, desde,
                hasta, null, null, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(
                administrador, null, hasta, null, null, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(
                administrador, desde, null, null, null, null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerEstadisticas(
                administrador, hasta, desde, null, null, null));
        assertThrows(AccesoDenegado.class, () -> servicio.exportar(
                usuario("u-med", "Med", Rol.MEDICO), new EstadisticasGlobales()));
    }

    @Test
    void exportaElReporteConsolidado() {
        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, desde,
                hasta, "CITAS", null, null);
        String csv = servicio.exportar(administrador, estadisticas);

        assertTrue(csv.startsWith("Modulo;Rol;TipoPrueba;Estado;Cantidad"));
        assertTrue(csv.contains("CITAS;TODOS;TODOS;CONFIRMADA;1"));
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|EXPORTACION_ESTADISTICAS")));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.exportar(administrador, null));
    }

    @Test
    void cubreDatosSinTipoEstadoOFecha() {
        SolicitudPrueba sinTipo = new SolicitudPrueba();
        sinTipo.setPaciente(paciente);
        sinTipo.setDoctor(doctor);
        sinTipo.setFechaSolicitud(Instant.parse("2026-11-23T09:00:00Z"));
        sinTipo.setPrioridad(Prioridad.ORDINARIA);
        sinTipo.setIndicacionClinica("Indicación");
        sinTipo.setJustificacion("Justificación");
        solicitudes.save(sinTipo);

        citas.save(new Cita(null, LocalDate.of(2026, 11, 24), LocalTime.of(9, 0),
                null, paciente, doctor));
        Notificacion sinEstado = new Notificacion();
        sinEstado.setPaciente(paciente);
        sinEstado.setFechaCreacion(Instant.parse("2026-11-25T09:00:00Z"));
        notificaciones.save(sinEstado);
        ListaEspera listaSinTipo = new ListaEspera();
        listaSinTipo.setFechaEntrada(Instant.parse("2026-11-26T09:00:00Z"));
        listas.save(listaSinTipo);
        seguimientos.save(new Seguimiento(null, null, null, 1L, 1,
                LocalDate.of(2026, 11, 27), null));

        EstadisticasGlobales estadisticas = servicio.obtenerEstadisticas(administrador, desde,
                hasta, null, null, null);
        assertEquals(1, cantidad(estadisticas, "SOLICITUDES", "TODOS", "SIN_TIPO",
                "SIN_ESTADO"));
        assertEquals(1, cantidad(estadisticas, "CITAS", "TODOS", "TODOS", "SIN_ESTADO"));
        assertEquals(1, cantidad(estadisticas, "NOTIFICACIONES", "TODOS", "TODOS",
                "SIN_ESTADO"));
        assertEquals(1, cantidad(estadisticas, "LISTAS_ESPERA", "TODOS", "SIN_TIPO",
                "SIN_ESTADO"));
        assertEquals(1, cantidad(estadisticas, "SEGUIMIENTOS", "TODOS", "TODOS",
                "SIN_ESTADO"));
        assertNull(estadisticas.getFilas().stream()
                .filter(fila -> "INFORMES".equals(fila.getModulo())
                        && "SIN_ESTADO".equals(fila.getEstado()))
                .findFirst().orElse(null));
    }

    private long cantidad(EstadisticasGlobales estadisticas, String modulo, String rol,
                          String tipo, String estado) {
        return estadisticas.getFilas().stream()
                .filter(fila -> modulo.equals(fila.getModulo())
                        && rol.equals(fila.getRol())
                        && tipo.equals(fila.getTipoPrueba())
                        && estado.equals(fila.getEstado()))
                .mapToLong(FilaEstadistica::getCantidad)
                .findFirst()
                .orElse(0);
    }

    private java.util.Optional<SolicitudPrueba> solicitudInformada() {
        return solicitudes.findAll().stream()
                .filter(solicitud -> solicitud.getEstado() == EstadoSolicitud.INFORMADA)
                .findFirst();
    }

    private Paciente paciente(Long id, String dni) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setDni(dni);
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        return paciente;
    }

    private Doctor doctor(Long id) {
        Doctor doctor = new Doctor();
        doctor.setId(id);
        doctor.setDni("DNI-MED");
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        return doctor;
    }

    private Usuario usuario(String id, String nombre, Rol rol) {
        return new Usuario(id, id, nombre, EnumSet.of(rol));
    }

    private void solicitud(TipoPrueba tipo, EstadoSolicitud estado, String fecha) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipo);
        solicitud.setEstado(estado);
        solicitud.setFechaSolicitud(Instant.parse(fecha));
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Indicación");
        solicitud.setJustificacion("Justificación");
        solicitudes.save(solicitud);
    }

    private Notificacion notificacion(EstadoNotificacion estado, String fecha) {
        Notificacion notificacion = new Notificacion();
        notificacion.setPaciente(paciente);
        notificacion.setEstado(estado);
        notificacion.setFechaCreacion(Instant.parse(fecha));
        return notificacion;
    }

    private ListaEspera lista(TipoPrueba tipo, EstadoListaEspera estado, String fecha) {
        ListaEspera lista = new ListaEspera();
        lista.setPaciente(paciente);
        lista.setTipoPrueba(tipo);
        lista.setEstado(estado);
        lista.setPrioridad(Prioridad.ORDINARIA);
        lista.setFechaEntrada(Instant.parse(fecha));
        return lista;
    }

    private Seguimiento seguimiento(EstadoSeguimiento estado, LocalDate fecha) {
        Seguimiento seguimiento = new Seguimiento();
        seguimiento.setPacienteId(paciente.getId());
        seguimiento.setEstado(estado);
        seguimiento.setFechaPrevista(fecha);
        return seguimiento;
    }
}
