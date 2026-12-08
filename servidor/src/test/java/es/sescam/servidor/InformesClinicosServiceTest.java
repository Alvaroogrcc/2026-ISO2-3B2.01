package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.EnumSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.seguridad.autorizacion.ServicioAutorizacionClinicaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.integracion.stubs.hce.ServicioHCEStub;
import es.sescam.servidor.integracion.stubs.imagenes.ServicioImagenesStub;
import es.sescam.servidor.model.Doctor;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeClinicoService;
import es.sescam.servidor.service.InformeClinicoServiceImpl;

class InformesClinicosServiceTest {

    private InformeClinicoRepositoryMemoria informes;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private ServicioHCEStub hce;
    private AuditoriaStub auditoria;
    private InformeClinicoService servicio;
    private Paciente paciente;
    private Paciente sinRelacion;
    private Doctor doctor;
    private SolicitudPrueba solicitud;
    private Usuario medico;
    private Usuario administrador;
    private Usuario administrativo;

    @BeforeEach
    void setUp() {
        informes = new InformeClinicoRepositoryMemoria();
        solicitudes = new SolicitudPruebaRepositoryMemoria();
        hce = new ServicioHCEStub();
        auditoria = new AuditoriaStub();
        servicio = new InformeClinicoServiceImpl(informes, solicitudes, new ServicioImagenesStub(),
                hce, new ServicioAutorizacionClinicaStub(solicitudes), auditoria);

        paciente = new Paciente(1L, "Ana", "Lopez", "123", null, null, null, null, null);
        sinRelacion = new Paciente(99L, "Luis", "Perez", "456", null, null, null, null, null);
        doctor = new Doctor(2L, "Marta", "Sanchez", "789", "C-1", "Radio", null, null);
        solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(doctor);
        solicitudes.save(solicitud);
        medico = new Usuario("med-1", "med", "Med", EnumSet.of(Rol.MEDICO));
        administrador = new Usuario("sys-1", "sys", "Sys", EnumSet.of(Rol.ADMINISTRADOR_SISTEMA));
        administrativo = new Usuario("adm-1", "adm", "Adm", EnumSet.of(Rol.ADMINISTRATIVO));
    }

    @Test
    void crearNormalAsociaTodoYAudita() {
        InformeClinico datos = new InformeClinico();
        datos.setSolicitud(solicitud);
        datos.setContenido("  Sin hallazgos  ");
        datos.setConclusion("  Normal  ");

        InformeClinico guardado = servicio.crear(medico, datos);

        assertNotNull(guardado.getId());
        assertEquals(EstadoInforme.BORRADOR, guardado.getEstado());
        assertNotNull(guardado.getFecha());
        assertEquals("Sin hallazgos", guardado.getContenido());
        assertEquals("Normal", guardado.getConclusion());
        assertEquals(paciente, guardado.getPaciente());
        assertEquals(doctor, guardado.getDoctor());
        assertEquals(solicitud, guardado.getSolicitud());
        assertTrue(auditoria.getEventos().get(0).contains("ALTA"));
    }

    @Test
    void crearValidaRolDatosSolicitudYContenido() {
        InformeClinico datos = datos(solicitud, "Contenido");

        assertThrows(AccesoDenegado.class, () -> servicio.crear(null, datos));
        assertThrows(AccesoDenegado.class, () -> servicio.crear(administrativo, datos));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(medico, null));

        InformeClinico sinSolicitud = new InformeClinico();
        sinSolicitud.setContenido("Contenido");
        assertThrows(EntidadNoEncontrada.class, () -> servicio.crear(medico, sinSolicitud));

        InformeClinico solicitudSinId = datos(new SolicitudPrueba(), "Contenido");
        assertThrows(EntidadNoEncontrada.class, () -> servicio.crear(medico, solicitudSinId));

        InformeClinico solicitudInexistente = datos(solicitud(99L, paciente), "Contenido");
        assertThrows(EntidadNoEncontrada.class, () -> servicio.crear(medico, solicitudInexistente));

        InformeClinico solicitudSinPaciente = datos(solicitud(99L, null), "Contenido");
        solicitudes.save(solicitudSinPaciente.getSolicitud());
        assertThrows(EntidadNoEncontrada.class, () -> servicio.crear(medico, solicitudSinPaciente));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(medico, datos(solicitud, null)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(medico, datos(solicitud, "  ")));
        assertTrue(auditoria.getEventos().isEmpty());
    }

    @Test
    void actualizarNormalModificaContenidoYConclusion() {
        InformeClinico guardado = informes.save(informe(paciente, solicitud, EstadoInforme.BORRADOR));
        InformeClinico datos = new InformeClinico();
        datos.setContenido("  Nuevo contenido  ");
        datos.setConclusion("  Nueva conclusión  ");

        InformeClinico actualizado = servicio.actualizar(medico, guardado.getId(), datos);

        assertEquals("Nuevo contenido", actualizado.getContenido());
        assertEquals("Nueva conclusión", actualizado.getConclusion());
        assertTrue(auditoria.getEventos().get(0).contains("MODIFICACION"));
    }

    @Test
    void actualizarValidaEstadoDatosYRelacion() {
        InformeClinico borrador = informes.save(informe(paciente, solicitud, EstadoInforme.BORRADOR));
        InformeClinico firmado = informes.save(informe(paciente, solicitud, EstadoInforme.FIRMADO));
        InformeClinico ajeno = informes.save(informe(sinRelacion, solicitud, EstadoInforme.BORRADOR));

        assertThrows(AccesoDenegado.class, () -> servicio.actualizar(administrativo, borrador.getId(),
                datos(solicitud, "Contenido")));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizar(medico, null,
                datos(solicitud, "Contenido")));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizar(medico, 99L,
                datos(solicitud, "Contenido")));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico, firmado.getId(),
                datos(solicitud, "Contenido")));
        assertThrows(AccesoDenegado.class, () -> servicio.actualizar(medico, ajeno.getId(),
                datos(solicitud, "Contenido")));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico, borrador.getId(), null));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico, borrador.getId(),
                datos(solicitud, " ")));
    }

    @Test
    void firmarNormalEnviaHceYBloqueaEdicion() {
        InformeClinico borrador = informes.save(informe(paciente, solicitud, EstadoInforme.BORRADOR));

        InformeClinico firmado = servicio.firmar(medico, borrador.getId());

        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertEquals(1, hce.getInformesEnviados().size());
        assertTrue(auditoria.getEventos().get(0).contains("FIRMA"));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.firmar(medico, borrador.getId()));
    }

    @Test
    void firmarValidaRolExistenciaYRelacion() {
        InformeClinico ajeno = informes.save(informe(sinRelacion, solicitud, EstadoInforme.BORRADOR));

        assertThrows(AccesoDenegado.class, () -> servicio.firmar(administrativo, 1L));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.firmar(medico, null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.firmar(medico, 99L));
        assertThrows(AccesoDenegado.class, () -> servicio.firmar(medico, ajeno.getId()));
        assertTrue(hce.getInformesEnviados().isEmpty());
    }

    @Test
    void obtenerPorIdAplicaLecturaYRelacion() {
        InformeClinico propio = informes.save(informe(paciente, solicitud, EstadoInforme.BORRADOR));
        InformeClinico ajeno = informes.save(informe(sinRelacion, solicitud, EstadoInforme.BORRADOR));
        InformeClinico sinPaciente = informes.save(new InformeClinico());

        assertEquals(propio.getId(), servicio.obtenerPorId(medico, propio.getId()).orElseThrow().getId());
        assertEquals(ajeno.getId(), servicio.obtenerPorId(administrador,
                ajeno.getId()).orElseThrow().getId());
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(medico, ajeno.getId()));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.obtenerPorId(medico,
                sinPaciente.getId()));
        assertTrue(servicio.obtenerPorId(administrador, 99L).isEmpty());
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorId(medico, null));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(administrativo, propio.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(null, propio.getId()));
    }

    @Test
    void listarPorPacienteAplicaLecturaYRelacion() {
        informes.save(informe(paciente, solicitud, EstadoInforme.BORRADOR));
        informes.save(informe(sinRelacion, solicitud, EstadoInforme.BORRADOR));

        assertEquals(1, servicio.listarPorPaciente(medico, paciente.getId()).size());
        assertEquals(1, servicio.listarPorPaciente(administrador, sinRelacion.getId()).size());
        assertThrows(AccesoDenegado.class, () -> servicio.listarPorPaciente(medico, sinRelacion.getId()));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarPorPaciente(medico, null));
        assertThrows(AccesoDenegado.class, () -> servicio.listarPorPaciente(administrativo,
                paciente.getId()));
    }

    @Test
    void listarImagenesDevuelveEstudioYValidaDatos() {
        assertEquals(3, servicio.listarImagenes(medico, solicitud.getId()).size());
        assertTrue(auditoria.getEventos().get(0).contains("LECTURA_IMAGENES"));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarImagenes(medico, null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.listarImagenes(medico, 99L));
        assertThrows(AccesoDenegado.class, () -> servicio.listarImagenes(administrativo,
                solicitud.getId()));
        assertThrows(AccesoDenegado.class, () -> servicio.listarImagenes(null, solicitud.getId()));

        SolicitudPrueba sinPaciente = solicitud(99L, null);
        solicitudes.save(sinPaciente);
        assertThrows(EntidadNoEncontrada.class, () -> servicio.listarImagenes(medico, sinPaciente.getId()));
    }

    private InformeClinico datos(SolicitudPrueba solicitud, String contenido) {
        InformeClinico informe = new InformeClinico();
        informe.setSolicitud(solicitud);
        informe.setContenido(contenido);
        return informe;
    }

    private InformeClinico informe(Paciente paciente, SolicitudPrueba solicitud, EstadoInforme estado) {
        return new InformeClinico(null, Instant.now(), "Contenido", "Conclusión", estado,
                solicitud, paciente, doctor);
    }

    private SolicitudPrueba solicitud(Long id, Paciente paciente) {
        SolicitudPrueba nueva = new SolicitudPrueba();
        nueva.setId(id);
        nueva.setPaciente(paciente);
        nueva.setDoctor(doctor);
        return nueva;
    }
}
