package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.IntegracionHospitalariaController;
import es.sescam.cliente.controller.IntegracionHospitalariaControllerImpl;
import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.EstadoIntegracion;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;
import es.sescam.cliente.model.InformeClinicoDTO;
import es.sescam.cliente.model.MensajeIntegracionDTO;
import es.sescam.cliente.model.OperacionAdmision;
import es.sescam.cliente.model.PacienteDTO;
import es.sescam.cliente.model.SistemaHospitalario;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.model.TipoMensajeIntegracion;
import es.sescam.cliente.service.IntegracionHospitalariaApiClient;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.IntegracionHospitalariaView;

/**
 * Pruebas del controlador de presentación de la integración hospitalaria (CU-20).
 */
class IntegracionHospitalariaControllerTest {

    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);

    @Test
    void obtenerAntecedentesDelegaYEntregaLaListaALaVista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.obtenerAntecedentes(administrador, 5L);

        assertEquals(5L, api.ultimoPacienteId);
        assertEquals(1, vista.ultimosAntecedentes.size());
        assertSame(api.antecedente, vista.ultimosAntecedentes.get(0));
        assertEquals("Antecedentes recuperados de la HCE", vista.ultimaConfirmacion);
        assertNull(vista.ultimoError);
    }

    @Test
    void listarImagenesDelegaYEntregaLaListaALaVista() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.listarImagenes(administrador, api.mensaje);

        assertSame(api.mensaje, api.ultimoMensaje);
        assertEquals(1, vista.ultimasImagenes.size());
        assertEquals("Imágenes recuperadas del RIS/PACS", vista.ultimaConfirmacion);
    }

    @Test
    void enviarSolicitudYEnviarInformeDeleganYConfirman() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.enviarSolicitud(administrador, api.solicitud);
        assertSame(api.solicitud, api.ultimaSolicitud);
        assertEquals("Solicitud enviada a la HCE como mensaje HL7", vista.ultimaConfirmacion);

        controlador.enviarInforme(administrador, api.informe);
        assertSame(api.informe, api.ultimoInforme);
        assertEquals("Informe enviado a la HCE como recurso FHIR", vista.ultimaConfirmacion);
    }

    @Test
    void sincronizarPacienteDelegaConLaOperacionIndicada() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.sincronizarPaciente(administrador, api.paciente, OperacionAdmision.BAJA);

        assertSame(api.paciente, api.ultimoPaciente);
        assertEquals(OperacionAdmision.BAJA, api.ultimaOperacion);
        assertEquals("Paciente sincronizado con Admisión", vista.ultimaConfirmacion);
    }

    @Test
    void consultarFallosYReintentarMuestranElResultado() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.consultarFallos(administrador);
        assertEquals(1, vista.ultimosFallos.size());
        assertEquals("Fallos de integración registrados: 1", vista.ultimoMensaje);

        controlador.reintentar(administrador, 9L);
        assertEquals(9L, api.ultimoFalloId);
        assertSame(api.fallo, vista.ultimoFallo);
        assertEquals("Reintento de integración completado", vista.ultimaConfirmacion);
    }

    @Test
    void reintentarPendientesMuestraElNumeroResuelto() {
        ApiEspia api = new ApiEspia();
        api.resueltos = 3;
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.reintentarPendientes(administrador);

        assertEquals("Fallos resueltos: 3", vista.ultimoMensaje);
        assertEquals("Reintento de fallos pendientes completado", vista.ultimaConfirmacion);
    }

    @Test
    void capturaLosErroresDeTodasLasOperaciones() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN",
                "Solo el personal administrativo puede gestionar fallos", 403));
        VistaEspia vista = new VistaEspia();
        IntegracionHospitalariaController controlador =
                new IntegracionHospitalariaControllerImpl(api, vista);

        controlador.obtenerAntecedentes(administrador, 1L);
        assertEquals("Solo el personal administrativo puede gestionar fallos", vista.ultimoError);
        assertTrue(vista.ultimosAntecedentes.isEmpty());

        controlador.listarImagenes(administrador, api.mensaje);
        assertTrue(vista.ultimasImagenes.isEmpty());

        controlador.enviarSolicitud(administrador, api.solicitud);
        assertNull(vista.ultimaConfirmacion);

        controlador.enviarInforme(administrador, api.informe);
        assertNull(vista.ultimaConfirmacion);

        controlador.sincronizarPaciente(administrador, api.paciente, OperacionAdmision.ALTA);
        assertNull(vista.ultimaConfirmacion);

        controlador.consultarFallos(administrador);
        assertTrue(vista.ultimosFallos.isEmpty());

        controlador.reintentar(administrador, 1L);
        assertNull(vista.ultimoFallo);

        controlador.reintentarPendientes(administrador);
        assertEquals("Solo el personal administrativo puede gestionar fallos", vista.ultimoError);
    }

    @Test
    void elConstructorRechazaDependenciasNulas() {
        VistaEspia vista = new VistaEspia();

        assertThrows(NullPointerException.class,
                () -> new IntegracionHospitalariaControllerImpl(null, vista));
        assertThrows(NullPointerException.class,
                () -> new IntegracionHospitalariaControllerImpl(new ApiEspia(), null));
    }

    /**
     * Doble de la API que registra las llamadas y permite inyectar un error.
     */
    private static final class ApiEspia implements IntegracionHospitalariaApiClient {

        private final MensajeIntegracionDTO mensaje = new MensajeIntegracionDTO(
                TipoMensajeIntegracion.DICOM, "DICOM PS3.3", "1.2.3");
        private final AntecedenteClinicoDTO antecedente = new AntecedenteClinicoDTO(1L, 5L,
                "Antecedente ficticio", Instant.now());
        private final ImagenMedicaDTO imagen = new ImagenMedicaDTO(1L, "1.2.3", "1", "DICOM",
                "pacs://1.2.3/1", "Imagen ficticia", Instant.now());
        private final SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        private final InformeClinicoDTO informe = new InformeClinicoDTO();
        private final PacienteDTO paciente = new PacienteDTO();
        private final FalloIntegracionDTO fallo = new FalloIntegracionDTO(9L,
                SistemaHospitalario.HCE, "enviarSolicitud", TipoMensajeIntegracion.HL7,
                "Detalle ficticio", Instant.now(), "medico.demo", 1, EstadoIntegracion.RESUELTA);

        private Long ultimoPacienteId;
        private MensajeIntegracionDTO ultimoMensaje;
        private SolicitudPruebaDTO ultimaSolicitud;
        private InformeClinicoDTO ultimoInforme;
        private PacienteDTO ultimoPaciente;
        private OperacionAdmision ultimaOperacion;
        private Long ultimoFalloId;
        private int resueltos = 1;
        private ApiException error;

        @Override
        public String getBaseUrl() {
            return "http://localhost";
        }

        @Override
        public List<AntecedenteClinicoDTO> obtenerAntecedentes(Solicitante solicitante,
                                                               Long pacienteId) {
            comprobarError();
            ultimoPacienteId = pacienteId;
            return new ArrayList<>(List.of(antecedente));
        }

        @Override
        public List<ImagenMedicaDTO> listarImagenes(Solicitante solicitante,
                                                    MensajeIntegracionDTO mensajeDicom) {
            comprobarError();
            ultimoMensaje = mensajeDicom;
            return new ArrayList<>(List.of(imagen));
        }

        @Override
        public void enviarSolicitud(Solicitante solicitante, SolicitudPruebaDTO solicitudEnviada) {
            comprobarError();
            ultimaSolicitud = solicitudEnviada;
        }

        @Override
        public void enviarInforme(Solicitante solicitante, InformeClinicoDTO informeEnviado) {
            comprobarError();
            ultimoInforme = informeEnviado;
        }

        @Override
        public void sincronizarPaciente(Solicitante solicitante, PacienteDTO pacienteEnviado,
                                        OperacionAdmision operacion) {
            comprobarError();
            ultimoPaciente = pacienteEnviado;
            ultimaOperacion = operacion;
        }

        @Override
        public List<FalloIntegracionDTO> consultarFallos(Solicitante solicitante) {
            comprobarError();
            return new ArrayList<>(List.of(fallo));
        }

        @Override
        public FalloIntegracionDTO reintentar(Solicitante solicitante, Long falloId) {
            comprobarError();
            ultimoFalloId = falloId;
            return fallo;
        }

        @Override
        public int reintentarPendientes(Solicitante solicitante) {
            comprobarError();
            return resueltos;
        }

        private void comprobarError() {
            if (error != null) {
                throw error;
            }
        }
    }

    /**
     * Doble de la vista que captura lo que el controlador le comunica.
     */
    private static final class VistaEspia implements IntegracionHospitalariaView {

        private List<AntecedenteClinicoDTO> ultimosAntecedentes = new ArrayList<>();
        private List<ImagenMedicaDTO> ultimasImagenes = new ArrayList<>();
        private FalloIntegracionDTO ultimoFallo;
        private List<FalloIntegracionDTO> ultimosFallos = new ArrayList<>();
        private String ultimoMensaje;
        private String ultimaConfirmacion;
        private String ultimoError;

        @Override
        public void mostrarAntecedentes(List<AntecedenteClinicoDTO> antecedentes) {
            ultimosAntecedentes = new ArrayList<>(antecedentes);
        }

        @Override
        public void mostrarImagenes(List<ImagenMedicaDTO> imagenes) {
            ultimasImagenes = new ArrayList<>(imagenes);
        }

        @Override
        public void mostrarFallo(FalloIntegracionDTO fallo) {
            ultimoFallo = fallo;
        }

        @Override
        public void mostrarFallos(List<FalloIntegracionDTO> fallos) {
            ultimosFallos = new ArrayList<>(fallos);
        }

        @Override
        public void mostrarMensaje(String mensaje) {
            ultimoMensaje = mensaje;
        }

        @Override
        public void mostrarConfirmacion(String mensaje) {
            ultimaConfirmacion = mensaje;
        }

        @Override
        public void mostrarError(String mensaje) {
            ultimoError = mensaje;
        }
    }
}
