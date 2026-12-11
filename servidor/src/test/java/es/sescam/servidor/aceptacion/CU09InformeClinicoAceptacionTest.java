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
import es.sescam.servidor.integracion.stubs.hce.ServicioHCEStub;
import es.sescam.servidor.integracion.stubs.imagenes.ServicioImagenesStub;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
import es.sescam.servidor.seguridad.autorizacion.ServicioAutorizacionClinicaStub;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.InformeClinicoServiceImpl;

/**
 * Aceptación CU-09: informes clínicos e imágenes médicas.
 */
class CU09InformeClinicoAceptacionTest {

    private InformeClinicoRepositoryMemoria informes;
    private SolicitudPruebaRepositoryMemoria solicitudes;
    private ServicioHCEStub hce;
    private AuditoriaStub auditoria;
    private InformeClinicoServiceImpl servicio;
    private Paciente paciente;
    private Paciente sinRelacion;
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

        paciente = SoporteAceptacion.paciente(1L, "00000001A");
        sinRelacion = SoporteAceptacion.paciente(9L, "00000009Z");
        solicitud = new SolicitudPrueba();
        solicitud.setPaciente(paciente);
        solicitud.setDoctor(SoporteAceptacion.doctor(2L, "00000002B"));
        solicitud = solicitudes.save(solicitud);

        medico = SoporteAceptacion.usuario("u-med-1", Rol.MEDICO);
        administrador = SoporteAceptacion.usuario("u-admin-1", Rol.ADMINISTRADOR_SISTEMA);
        administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
    }

    @Test
    @DisplayName("TC-CU-09-01 - El médico crea un informe en borrador normalizando textos")
    void creaInformeNormalizado() {
        InformeClinico guardado = servicio.crear(medico,
                datos(solicitud, "  Sin hallazgos  ", "  Normal  "));

        assertNotNull(guardado.getId());
        assertEquals(EstadoInforme.BORRADOR, guardado.getEstado());
        assertEquals("Sin hallazgos", guardado.getContenido());
        assertEquals("Normal", guardado.getConclusion());
        assertEquals(paciente, guardado.getPaciente());
        assertEquals(solicitud.getDoctor(), guardado.getDoctor());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|ALTA")));
    }

    @Test
    @DisplayName("TC-CU-09-02 - Contenido en blanco rechazado")
    void contenidoBlancoRechazado() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.crear(medico, datos(solicitud, "   ", null)));
    }

    @Test
    @DisplayName("TC-CU-09-03 - El administrativo no crea informes")
    void administrativoNoCrea() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.crear(administrativo, datos(solicitud, "Contenido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-04 - El paciente no crea informes")
    void pacienteNoCrea() {
        Usuario pacienteSesion = SoporteAceptacion.usuario("u-pac-1", Rol.PACIENTE);

        assertThrows(AccesoDenegado.class,
                () -> servicio.crear(pacienteSesion, datos(solicitud, "Contenido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-05 - Crear un informe sin solicitud")
    void crearSinSolicitud() {
        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.crear(medico, datos(null, "Contenido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-06 - Crear un informe con solicitud inexistente")
    void crearSolicitudInexistente() {
        SolicitudPrueba inexistente = new SolicitudPrueba();
        inexistente.setId(999L);

        assertThrows(EntidadNoEncontrada.class,
                () -> servicio.crear(medico, datos(inexistente, "Contenido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-07 - El médico sin relación clínica no consulta un informe ajeno")
    void medicoSinRelacionNoConsulta() {
        InformeClinico ajeno = informes.save(informe(sinRelacion));

        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(medico, ajeno.getId()));
    }

    @Test
    @DisplayName("TC-CU-09-08 - El médico actualiza el contenido y la conclusión de un borrador")
    void actualizaBorrador() {
        InformeClinico guardado = servicio.crear(medico,
                datos(solicitud, "Inicial", "Inicial"));

        InformeClinico actualizado = servicio.actualizar(medico, guardado.getId(),
                datos(solicitud, "Control evolutivo favorable", "Sin cambios"));

        assertEquals("Control evolutivo favorable", actualizado.getContenido());
        assertEquals("Sin cambios", actualizado.getConclusion());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|MODIFICACION")));
    }

    @Test
    @DisplayName("TC-CU-09-09 - Un informe firmado no se modifica")
    void firmadoNoSeModifica() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));
        servicio.firmar(medico, guardado.getId());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico,
                guardado.getId(), datos(solicitud, "No permitido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-10 - Actualizar con contenido en blanco")
    void actualizarContenidoBlanco() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));

        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico,
                guardado.getId(), datos(solicitud, "   ", null)));
    }

    @Test
    @DisplayName("TC-CU-09-11 - Actualizar un informe inexistente")
    void actualizarInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizar(medico, 999L,
                datos(solicitud, "Contenido", null)));
    }

    @Test
    @DisplayName("TC-CU-09-12 - Firmar un borrador y enviarlo a la HCE")
    void firmaEnviaHce() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));

        InformeClinico firmado = servicio.firmar(medico, guardado.getId());

        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertEquals(1, hce.getInformesEnviados().size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|FIRMA")));
    }

    @Test
    @DisplayName("TC-CU-09-13 - Un informe no se firma dos veces")
    void noFirmaDosVeces() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));
        servicio.firmar(medico, guardado.getId());

        assertThrows(ValidacionIncorrecta.class, () -> servicio.firmar(medico,
                guardado.getId()));
    }

    @Test
    @DisplayName("TC-CU-09-14 - Firmar un informe inexistente")
    void firmarInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.firmar(medico, 999L));
    }

    @Test
    @DisplayName("TC-CU-09-15 - El médico con relación consulta un informe")
    void medicoConsultaInforme() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));

        InformeClinico encontrado = servicio.obtenerPorId(medico, guardado.getId()).orElseThrow();

        assertEquals(guardado.getId(), encontrado.getId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-09-16 - El administrador consulta cualquier informe")
    void administradorConsultaInforme() {
        InformeClinico ajeno = informes.save(informe(sinRelacion));

        InformeClinico encontrado = servicio.obtenerPorId(administrador, ajeno.getId())
                .orElseThrow();

        assertEquals(ajeno.getId(), encontrado.getId());
    }

    @Test
    @DisplayName("TC-CU-09-17 - El administrativo no consulta informes")
    void administrativoNoConsulta() {
        InformeClinico guardado = servicio.crear(medico, datos(solicitud, "Inicial", null));

        assertThrows(AccesoDenegado.class,
                () -> servicio.obtenerPorId(administrativo, guardado.getId()));
    }

    @Test
    @DisplayName("TC-CU-09-18 - Identificador nulo al consultar un informe")
    void consultaIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.obtenerPorId(medico, null));
    }

    @Test
    @DisplayName("TC-CU-09-19 - El médico lista los informes del paciente")
    void medicoListaPorPaciente() {
        servicio.crear(medico, datos(solicitud, "Inicial", null));

        List<InformeClinico> listado = servicio.listarPorPaciente(medico, paciente.getId());

        assertEquals(1, listado.size());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("|LECTURA")));
    }

    @Test
    @DisplayName("TC-CU-09-20 - El administrativo no lista informes")
    void administrativoNoLista() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(administrativo, paciente.getId()));
    }

    @Test
    @DisplayName("TC-CU-09-21 - Identificador de paciente nulo en el listado")
    void listadoPacienteNulo() {
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.listarPorPaciente(medico, null));
    }

    @Test
    @DisplayName("TC-CU-09-22 - El médico consulta las imágenes de la prueba")
    void consultaImagenes() {
        List<ImagenMedica> imagenes = servicio.listarImagenes(medico, solicitud.getId());

        assertEquals(3, imagenes.size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|LECTURA_IMAGENES")));
    }

    @Test
    @DisplayName("TC-CU-09-23 - Identificador de solicitud nulo en imágenes")
    void imagenesIdNulo() {
        assertThrows(ValidacionIncorrecta.class, () -> servicio.listarImagenes(medico, null));
    }

    @Test
    @DisplayName("TC-CU-09-24 - Solicitud inexistente al consultar imágenes")
    void imagenesSolicitudInexistente() {
        assertThrows(EntidadNoEncontrada.class, () -> servicio.listarImagenes(medico, 999L));
    }

    @Test
    @DisplayName("TC-CU-09-25 - El administrativo no consulta imágenes")
    void administrativoNoConsultaImagenes() {
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarImagenes(administrativo, solicitud.getId()));
    }

    private InformeClinico datos(SolicitudPrueba solicitudInforme, String contenido,
            String conclusion) {
        InformeClinico informe = new InformeClinico();
        informe.setSolicitud(solicitudInforme);
        informe.setContenido(contenido);
        informe.setConclusion(conclusion);
        return informe;
    }

    private InformeClinico informe(Paciente pacienteInforme) {
        return new InformeClinico(null, Instant.now(), "Contenido", null, EstadoInforme.BORRADOR,
                solicitud, pacienteInforme, solicitud.getDoctor());
    }
}
