package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.EnumSet;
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

class HistorialPruebasServiceImplTest {

    private HistorialPruebasService servicio;
    private AuditoriaStub auditoria;
    private SolicitudPruebaRepositoryMemoria solicitudRepository;
    private InformeClinicoRepositoryMemoria informeRepository;
    private Paciente pacienteUno;
    private Paciente pacienteDos;
    private Doctor doctor;
    private TipoPrueba tipoPrueba;
    private SolicitudPrueba informada;
    private SolicitudPrueba realizada;
    private SolicitudPrueba pendiente;
    private SolicitudPrueba ajena;
    private SolicitudPrueba sinRegistro;
    private SolicitudPrueba resumenLargo;
    private Usuario pacienteUser;
    private Usuario otroPacienteUser;
    private Usuario medicoUser;
    private Usuario pacienteSinDni;

    @BeforeEach
    void setUp() {
        PacienteRepositoryMemoria pacienteRepository = new PacienteRepositoryMemoria();
        solicitudRepository = new SolicitudPruebaRepositoryMemoria();
        RegistroRealizacionRepositoryMemoria registroRepository =
                new RegistroRealizacionRepositoryMemoria();
        informeRepository = new InformeClinicoRepositoryMemoria();
        auditoria = new AuditoriaStub();
        servicio = new HistorialPruebasServiceImpl(solicitudRepository, registroRepository,
                informeRepository, pacienteRepository, auditoria);

        pacienteUno = paciente(pacienteRepository, "00000001A");
        pacienteDos = paciente(pacienteRepository, "00000002B");
        doctor = doctor();
        tipoPrueba = tipoPrueba();

        informada = solicitud(solicitudRepository, pacienteUno, EstadoSolicitud.INFORMADA,
                "2026-11-10T09:00:00Z");
        realizada = solicitud(solicitudRepository, pacienteUno, EstadoSolicitud.REALIZADA,
                "2026-10-01T08:00:00Z");
        pendiente = solicitud(solicitudRepository, pacienteUno, EstadoSolicitud.PENDIENTE,
                "2026-12-01T08:00:00Z");
        ajena = solicitud(solicitudRepository, pacienteDos, EstadoSolicitud.INFORMADA,
                "2026-11-20T08:00:00Z");
        sinRegistro = solicitud(solicitudRepository, pacienteUno, EstadoSolicitud.REALIZADA,
                "2026-09-01T08:00:00Z");
        resumenLargo = solicitud(solicitudRepository, pacienteUno, EstadoSolicitud.INFORMADA,
                "2026-08-01T08:00:00Z");

        registro(registroRepository, informada, pacienteUno, "2026-11-15T10:30:00Z");
        registro(registroRepository, realizada, pacienteUno, "2026-10-03T11:00:00Z");
        registro(registroRepository, ajena, pacienteDos, "2026-11-25T10:00:00Z");

        informe(informeRepository, informada, pacienteUno, "Contenido completo del informe",
                "Sin hallazgos");
        informe(informeRepository, resumenLargo, pacienteUno, textoLargo(), "");

        pacienteUser = new Usuario("u1", "paciente", "Paciente",
                "00000001A", EnumSet.of(Rol.PACIENTE));
        otroPacienteUser = new Usuario("u2", "otro", "Otro",
                "00000002B", EnumSet.of(Rol.PACIENTE));
        medicoUser = new Usuario("u3", "medico", "Médico", EnumSet.of(Rol.MEDICO));
        pacienteSinDni = new Usuario("u4", "sin-dni", "Sin DNI", EnumSet.of(Rol.PACIENTE));
    }

    @Test
    void listaElHistorialPropioOrdenadoYExcluyePendientesYOtrosPacientes() {
        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(pacienteUser);

        assertEquals(4, historial.size());
        assertEquals(informada.getId(), historial.get(0).getSolicitudId());
        assertEquals(realizada.getId(), historial.get(1).getSolicitudId());
        assertEquals(sinRegistro.getId(), historial.get(2).getSolicitudId());
        assertEquals(resumenLargo.getId(), historial.get(3).getSolicitudId());
        assertEquals(201L, historial.get(0).getCitaId());
        assertNotNull(historial.get(0).getInformeId());
        assertEquals("Sin hallazgos", historial.get(0).getInformeResumen());
        assertNull(historial.get(1).getInformeId());
        assertNull(historial.get(2).getFechaRealizacion());
        assertTrue(historial.get(3).getInformeResumen().endsWith("..."));
        assertTrue(historial.get(3).getInformeResumen().length() <= 183);
        assertFalse(historial.stream().anyMatch(e -> pendiente.getId().equals(e.getSolicitudId())));
        assertFalse(historial.stream().anyMatch(e -> ajena.getId().equals(e.getSolicitudId())));
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    void rechazaUsuariosQueNoSonPaciente() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(medicoUser));
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(null));
    }

    @Test
    void rechazaPacienteSinDni() {
        assertThrows(AccesoDenegado.class, () -> servicio.listarMisPruebas(pacienteSinDni));
    }

    @Test
    void devuelveDetalleConInformeCompletoYAudita() {
        EntradaHistorialPrueba entrada = servicio.obtenerDetalle(pacienteUser, informada.getId());

        assertEquals(informada.getId(), entrada.getSolicitudId());
        assertEquals("Contenido completo del informe", entrada.getInformeContenido());
        assertEquals("Sin hallazgos", entrada.getInformeResumen());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_DETALLE")));
    }

    @Test
    void rechazaDetalleDeOtroPaciente() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(pacienteUser, ajena.getId()));
        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(otroPacienteUser, informada.getId()));
    }

    @Test
    void rechazaDetalleNuloInexistenteONoRealizado() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.obtenerDetalle(pacienteUser, null));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(pacienteUser, 999L));
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.obtenerDetalle(pacienteUser, pendiente.getId()));
    }

    @Test
    void detalleSinInformeNoDevuelveContenido() {
        EntradaHistorialPrueba entrada = servicio.obtenerDetalle(pacienteUser, realizada.getId());

        assertNull(entrada.getInformeId());
        assertNull(entrada.getInformeContenido());
        assertNull(entrada.getInformeResumen());
    }

    @Test
    void cubreRamasDefensivasDeConversionYAcceso() {
        TipoPrueba sinModalidad = new TipoPrueba();
        sinModalidad.setId(2L);
        sinModalidad.setNombre("Prueba sin modalidad");
        sinModalidad.setModalidad(null);

        SolicitudPrueba sinTipo = solicitud(solicitudRepository, pacienteUno,
                EstadoSolicitud.INFORMADA, "2026-07-01T08:00:00Z");
        sinTipo.setTipoPrueba(null);
        solicitudRepository.save(sinTipo);

        SolicitudPrueba tipoSinModalidad = solicitud(solicitudRepository, pacienteUno,
                EstadoSolicitud.INFORMADA, "2026-07-02T08:00:00Z");
        tipoSinModalidad.setTipoPrueba(sinModalidad);
        solicitudRepository.save(tipoSinModalidad);

        SolicitudPrueba informeCorto = solicitud(solicitudRepository, pacienteUno,
                EstadoSolicitud.INFORMADA, "2026-07-03T08:00:00Z");
        informeRepository.save(new InformeClinico(null, Instant.now(), "Corto", null,
                EstadoInforme.FIRMADO, informeCorto, pacienteUno, doctor));

        SolicitudPrueba informeSinContenido = solicitud(solicitudRepository, pacienteUno,
                EstadoSolicitud.INFORMADA, "2026-07-04T08:00:00Z");
        informeRepository.save(new InformeClinico(null, Instant.now(), null, "",
                EstadoInforme.FIRMADO, informeSinContenido, pacienteUno, doctor));

        SolicitudPrueba sinPaciente = solicitud(solicitudRepository, pacienteUno,
                EstadoSolicitud.INFORMADA, "2026-07-05T08:00:00Z");
        sinPaciente.setPaciente(null);
        solicitudRepository.save(sinPaciente);

        List<EntradaHistorialPrueba> historial = servicio.listarMisPruebas(pacienteUser);

        EntradaHistorialPrueba entradaSinTipo = buscar(historial, sinTipo.getId());
        assertNull(entradaSinTipo.getTipoPruebaId());
        assertNull(entradaSinTipo.getTipoPruebaNombre());
        assertNull(entradaSinTipo.getModalidad());

        EntradaHistorialPrueba entradaSinModalidad = buscar(historial, tipoSinModalidad.getId());
        assertNull(entradaSinModalidad.getModalidad());
        assertEquals("Prueba sin modalidad", entradaSinModalidad.getTipoPruebaNombre());

        assertEquals("Corto", buscar(historial, informeCorto.getId()).getInformeResumen());
        assertNull(buscar(historial, informeSinContenido.getId()).getInformeResumen());

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerDetalle(pacienteUser, sinPaciente.getId()));
    }

    private EntradaHistorialPrueba buscar(List<EntradaHistorialPrueba> historial, Long id) {
        return historial.stream()
                .filter(entrada -> id.equals(entrada.getSolicitudId()))
                .findFirst()
                .orElseThrow();
    }

    private Paciente paciente(PacienteRepositoryMemoria repositorio, String dni) {
        Paciente paciente = new Paciente();
        paciente.setDni(dni);
        paciente.setNombre("Paciente");
        paciente.setApellidos("Demo");
        return repositorio.save(paciente);
    }

    private Doctor doctor() {
        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setDni("00000002B");
        doctor.setNombre("Médico");
        doctor.setApellidos("Demo");
        return doctor;
    }

    private TipoPrueba tipoPrueba() {
        TipoPrueba tipo = new TipoPrueba();
        tipo.setId(1L);
        tipo.setNombre("TAC abdominal");
        tipo.setModalidad(Modalidad.TAC);
        return tipo;
    }

    private SolicitudPrueba solicitud(SolicitudPruebaRepositoryMemoria repositorio,
                                      Paciente paciente, EstadoSolicitud estado,
                                      String fecha) {
        SolicitudPrueba solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitud.setTipoPrueba(tipoPrueba);
        solicitud.setPrioridad(Prioridad.ORDINARIA);
        solicitud.setIndicacionClinica("Indicación ficticia");
        solicitud.setJustificacion("Justificación ficticia");
        solicitud.setEstado(estado);
        solicitud.setFechaSolicitud(Instant.parse(fecha));
        return repositorio.save(solicitud);
    }

    private void registro(RegistroRealizacionRepositoryMemoria repositorio,
                          SolicitudPrueba solicitud, Paciente paciente, String fecha) {
        repositorio.save(new RegistroRealizacion(null, 200L + solicitud.getId(),
                solicitud.getId(), paciente.getId(), "REALIZADA", Instant.parse(fecha), null));
    }

    private void informe(InformeClinicoRepositoryMemoria repositorio, SolicitudPrueba solicitud,
                         Paciente paciente, String contenido, String conclusion) {
        repositorio.save(new InformeClinico(null, Instant.parse("2026-11-16T09:00:00Z"),
                contenido, conclusion, EstadoInforme.FIRMADO, solicitud, paciente, doctor));
    }

    private String textoLargo() {
        return "Contenido de informe clínico ficticio muy extenso para comprobar que el resumen "
                + "se recorta cuando no existe una conclusión. "
                + "Este texto se repite para superar la longitud máxima del resumen. "
                + "No contiene datos clínicos reales.";
    }
}
