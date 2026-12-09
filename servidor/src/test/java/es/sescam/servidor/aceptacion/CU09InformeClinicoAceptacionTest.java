package es.sescam.servidor.aceptacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.sescam.servidor.auditoria.AuditoriaStub;
import es.sescam.servidor.autorizacion.ServicioAutorizacionClinicaStub;
import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.hce.ServicioHCEStub;
import es.sescam.servidor.imagenes.ServicioImagenesStub;
import es.sescam.servidor.model.EstadoInforme;
import es.sescam.servidor.model.ImagenMedica;
import es.sescam.servidor.model.InformeClinico;
import es.sescam.servidor.model.Paciente;
import es.sescam.servidor.model.SolicitudPrueba;
import es.sescam.servidor.repository.InformeClinicoRepositoryMemoria;
import es.sescam.servidor.repository.SolicitudPruebaRepositoryMemoria;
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
    }

    @Test
    void elMedicoRedactaModificaYFirmaUnInforme() {
        InformeClinico guardado = servicio.crear(medico,
                datos(solicitud, "  Sin hallazgos  ", "  Normal  "));

        assertNotNull(guardado.getId());
        assertEquals(EstadoInforme.BORRADOR, guardado.getEstado());
        assertEquals("Sin hallazgos", guardado.getContenido());
        assertEquals("Normal", guardado.getConclusion());
        assertEquals(paciente, guardado.getPaciente());
        assertEquals(solicitud.getDoctor(), guardado.getDoctor());

        InformeClinico actualizado = servicio.actualizar(medico, guardado.getId(),
                datos(solicitud, "Control evolutivo favorable", "Sin cambios"));
        assertEquals("Control evolutivo favorable", actualizado.getContenido());
        assertEquals("Sin cambios", actualizado.getConclusion());

        InformeClinico firmado = servicio.firmar(medico, guardado.getId());
        assertEquals(EstadoInforme.FIRMADO, firmado.getEstado());
        assertEquals(1, hce.getInformesEnviados().size());
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizar(medico, guardado.getId(),
                datos(solicitud, "No permitido", null)));

        assertEquals(1, servicio.listarPorPaciente(medico, paciente.getId()).size());
        assertEquals(guardado.getId(),
                servicio.obtenerPorId(medico, guardado.getId()).orElseThrow().getId());
        assertTrue(auditoria.getEventos().stream().anyMatch(e -> e.contains("FIRMA")));
    }

    @Test
    void elMedicoConsultaLasImagenesDeLaPrueba() {
        List<ImagenMedica> imagenes = servicio.listarImagenes(medico, solicitud.getId());

        assertEquals(3, imagenes.size());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("LECTURA_IMAGENES")));
    }

    @Test
    void soloElMedicoConRelacionClinicaGestionaInformes() {
        Usuario administrativo = SoporteAceptacion.usuario("u-adm-1", Rol.ADMINISTRATIVO);
        Usuario pacienteSesion = SoporteAceptacion.usuario("u-pac-1", Rol.PACIENTE);

        assertThrows(AccesoDenegado.class, () -> servicio.crear(administrativo,
                datos(solicitud, "Contenido", null)));
        assertThrows(AccesoDenegado.class, () -> servicio.crear(pacienteSesion,
                datos(solicitud, "Contenido", null)));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.crear(medico,
                datos(solicitud, "  ", null)));

        InformeClinico ajeno = informes.save(informe(sinRelacion));
        assertThrows(AccesoDenegado.class, () -> servicio.obtenerPorId(medico, ajeno.getId()));
        assertEquals(ajeno.getId(),
                servicio.obtenerPorId(administrador, ajeno.getId()).orElseThrow().getId());
        assertThrows(AccesoDenegado.class,
                () -> servicio.listarPorPaciente(administrativo, paciente.getId()));
    }

    private InformeClinico datos(SolicitudPrueba solicitudInforme, String contenido, String conclusion) {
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
