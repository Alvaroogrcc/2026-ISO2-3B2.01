package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.InformeClinicoController;
import es.sescam.cliente.controller.InformeClinicoControllerImpl;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.service.api.InformeClinicoApiClient;
import es.sescam.cliente.soporte.InformeClinicoApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.InformeClinicoView;

class InformesClinicosClienteTest {

    private final Solicitante doctor = new Solicitante("12345678A", RolSolicitante.DOCTOR);
    private final Solicitante administrativo = new Solicitante("12345678B", RolSolicitante.ADMINISTRADOR);
    private final Solicitante paciente = new Solicitante("12345678C", RolSolicitante.PACIENTE);

    @Test
    void apiCreaInformeYAplicaValores() {
        InformeClinicoApiClient api = new InformeClinicoApiClientDemo("http://localhost");
        InformeClinicoDTO datos = informe("  Sin hallazgos  ", "  Normal  ");

        InformeClinicoDTO creado = api.crear(doctor, datos);

        assertEquals("BORRADOR", creado.getEstado());
        assertEquals("Sin hallazgos", creado.getContenido());
        assertEquals("Normal", creado.getConclusion());
        assertTrue(creado.getFecha() != null);
        assertEquals("http://localhost", api.getBaseUrl());

        InformeClinicoDTO sinConclusion = informe("Contenido", null);
        assertEquals(null, api.crear(doctor, sinConclusion).getConclusion());
    }

    @Test
    void apiValidaCreacionYRoles() {
        InformeClinicoApiClient api = new InformeClinicoApiClientDemo("http://localhost");

        assertEquals(401, error(() -> api.crear(null, informe("Contenido", null))));
        assertEquals(403, error(() -> api.crear(administrativo, informe("Contenido", null))));
        assertEquals(403, error(() -> api.crear(paciente, informe("Contenido", null))));
        assertEquals(400, error(() -> api.crear(doctor, null)));
        assertEquals(400, error(() -> api.crear(doctor, conSolicitud(null))));
        assertEquals(400, error(() -> api.crear(doctor, informe(null, null))));
        assertEquals(400, error(() -> api.crear(doctor, informe("  ", null))));
    }

    @Test
    void apiActualizarYFirmarValidanRolEIdentificador() {
        InformeClinicoApiClient api = new InformeClinicoApiClientDemo("http://localhost");
        InformeClinicoDTO datos = informe("Contenido", null);

        assertEquals(401, error(() -> api.actualizar(null, 1L, datos)));
        assertEquals(403, error(() -> api.actualizar(administrativo, 1L, datos)));
        assertEquals(400, error(() -> api.actualizar(doctor, null, datos)));
        assertEquals(404, error(() -> api.actualizar(doctor, 1L, datos)));
        assertEquals(401, error(() -> api.firmar(null, 1L)));
        assertEquals(403, error(() -> api.firmar(administrativo, 1L)));
        assertEquals(400, error(() -> api.firmar(doctor, null)));
        assertEquals(404, error(() -> api.firmar(doctor, 1L)));
    }

    @Test
    void apiConsultasValidadRolEIdentificador() {
        InformeClinicoApiClient api = new InformeClinicoApiClientDemo("http://localhost");

        assertEquals(401, error(() -> api.obtenerPorId(null, 1L)));
        assertEquals(403, error(() -> api.obtenerPorId(paciente, 1L)));
        assertEquals(400, error(() -> api.obtenerPorId(doctor, null)));
        assertEquals(404, error(() -> api.obtenerPorId(administrativo, 1L)));
        assertEquals(401, error(() -> api.listarPorPaciente(null, 1L)));
        assertEquals(403, error(() -> api.listarPorPaciente(paciente, 1L)));
        assertEquals(400, error(() -> api.listarPorPaciente(doctor, null)));
        assertTrue(api.listarPorPaciente(administrativo, 1L).isEmpty());
    }

    @Test
    void apiListaImagenesDelEstudio() {
        InformeClinicoApiClient api = new InformeClinicoApiClientDemo("http://localhost");

        List<ImagenMedicaDTO> imagenes = api.listarImagenes(doctor, 7L);
        assertEquals(3, imagenes.size());
        assertEquals("EST-7", imagenes.get(0).getEstudioId());
        assertEquals(401, error(() -> api.listarImagenes(null, 7L)));
        assertEquals(403, error(() -> api.listarImagenes(administrativo, 7L)));
        assertEquals(400, error(() -> api.listarImagenes(doctor, null)));
    }

    @Test
    void controllerCrearGuardarYFirmar() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformeClinicoController controller = new InformeClinicoControllerImpl(api, vista);
        InformeClinicoDTO informe = informe("Contenido", null);

        controller.crear(doctor, informe);
        assertEquals("Informe clínico creado correctamente", vista.ultimaConfirmacion);
        assertEquals(api.informe, vista.ultimoInforme);
        controller.guardar(doctor, 1L, informe);
        assertEquals("Informe clínico modificado correctamente", vista.ultimaConfirmacion);
        controller.firmar(doctor, 1L);
        assertEquals("Informe clínico firmado correctamente", vista.ultimaConfirmacion);
    }

    @Test
    void controllerConsultarListarYCargarImagenes() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        InformeClinicoController controller = new InformeClinicoControllerImpl(api, vista);

        controller.consultar(doctor, 1L);
        assertEquals(api.informe, vista.ultimoInforme);
        controller.listarPorPaciente(doctor, 1L);
        assertEquals(1, vista.ultimosInformes.size());
        List<ImagenMedicaDTO> imagenes = controller.cargarImagenes(doctor, 1L);
        assertEquals(1, imagenes.size());
        assertEquals(1, vista.ultimasImagenes.size());
    }

    @Test
    void controllerMuestraErroresDeApi() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
        VistaEspia vista = new VistaEspia();
        InformeClinicoController controller = new InformeClinicoControllerImpl(api, vista);

        controller.crear(doctor, informe("Contenido", null));
        controller.guardar(doctor, 1L, informe("Contenido", null));
        controller.firmar(doctor, 1L);
        controller.consultar(doctor, 1L);
        controller.listarPorPaciente(doctor, 1L);
        assertTrue(controller.cargarImagenes(doctor, 1L).isEmpty());

        assertEquals("Sin permiso", vista.ultimoError);
    }

    private int error(org.junit.jupiter.api.function.Executable llamada) {
        return assertThrows(ApiException.class, llamada).getError().getStatus();
    }

    private InformeClinicoDTO informe(String contenido, String conclusion) {
        return new InformeClinicoDTO(null, null, contenido, conclusion, null, 10L, 20L, 30L);
    }

    private InformeClinicoDTO conSolicitud(Long solicitudId) {
        InformeClinicoDTO informe = informe("Contenido", null);
        informe.setSolicitudId(solicitudId);
        return informe;
    }

    static class ApiEspia implements InformeClinicoApiClient {
        final InformeClinicoDTO informe = new InformeClinicoDTO(1L, null, "Contenido", null,
                "BORRADOR", 10L, 20L, 30L);
        ApiException error;

        @Override
        public String getBaseUrl() {
            return "http://local";
        }

        @Override
        public InformeClinicoDTO crear(Solicitante solicitante, InformeClinicoDTO datos) {
            if (error != null) throw error;
            return informe;
        }

        @Override
        public InformeClinicoDTO actualizar(Solicitante solicitante, Long id, InformeClinicoDTO datos) {
            if (error != null) throw error;
            return informe;
        }

        @Override
        public void firmar(Solicitante solicitante, Long id) {
            if (error != null) throw error;
        }

        @Override
        public InformeClinicoDTO obtenerPorId(Solicitante solicitante, Long id) {
            if (error != null) throw error;
            return informe;
        }

        @Override
        public List<InformeClinicoDTO> listarPorPaciente(Solicitante solicitante, Long pacienteId) {
            if (error != null) throw error;
            return List.of(informe);
        }

        @Override
        public List<ImagenMedicaDTO> listarImagenes(Solicitante solicitante, Long solicitudId) {
            if (error != null) throw error;
            return List.of(new ImagenMedicaDTO());
        }
    }

    static class VistaEspia implements InformeClinicoView {
        InformeClinicoDTO ultimoInforme;
        List<InformeClinicoDTO> ultimosInformes = new ArrayList<>();
        List<ImagenMedicaDTO> ultimasImagenes = new ArrayList<>();
        String ultimaConfirmacion;
        String ultimoError;

        @Override
        public void mostrarInformes(List<InformeClinicoDTO> informes) {
            this.ultimosInformes = new ArrayList<>(informes);
        }

        @Override
        public void mostrarInforme(InformeClinicoDTO informe) {
            this.ultimoInforme = informe;
        }

        @Override
        public void mostrarImagenes(List<ImagenMedicaDTO> imagenes) {
            this.ultimasImagenes = new ArrayList<>(imagenes);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            this.ultimaConfirmacion = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            this.ultimoError = mensaje;
        }
    }
}
