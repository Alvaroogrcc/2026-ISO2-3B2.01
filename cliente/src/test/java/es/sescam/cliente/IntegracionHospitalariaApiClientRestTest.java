package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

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
import es.sescam.cliente.model.TipoPruebaDTO;
import es.sescam.cliente.service.IntegracionHospitalariaApiClient;
import es.sescam.cliente.service.IntegracionHospitalariaApiClientRest;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Pruebas del contrato API de integración hospitalaria (CU-20).
 */
class IntegracionHospitalariaApiClientRestTest {

    private final Solicitante administrador =
            new Solicitante("12345678A", RolSolicitante.ADMINISTRADOR);
    private final Solicitante doctor = new Solicitante("12345678B", RolSolicitante.DOCTOR);
    private final Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);

    @Test
    void devuelveLaUrlBaseConLaQueSeConstruyo() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost:8080");

        assertEquals("http://localhost:8080", api.getBaseUrl());
    }

    @Test
    void exigeSolicitanteConDni() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.obtenerAntecedentes(null, 1L)).getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.obtenerAntecedentes(new SolicitanteSinDni(null), 1L))
                .getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.obtenerAntecedentes(new SolicitanteSinDni("   "), 1L))
                .getError().getStatus());
    }

    @Test
    void exigeElRolAdecuadoEnCadaOperacion() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        assertEquals(403, assertThrows(ApiException.class,
                () -> api.obtenerAntecedentes(paciente, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarImagenes(paciente, mensajeDicom())).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.enviarSolicitud(administrador, solicitud())).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.enviarInforme(administrador, informe())).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.sincronizarPaciente(doctor, paciente(),
                        OperacionAdmision.MODIFICACION)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.consultarFallos(doctor)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.reintentar(doctor, 1L)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.reintentarPendientes(paciente)).getError().getStatus());
    }

    @Test
    void validaLosParametrosObligatorios() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        assertEquals(400, assertThrows(ApiException.class,
                () -> api.obtenerAntecedentes(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarImagenes(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarImagenes(doctor,
                        new MensajeIntegracionDTO(TipoMensajeIntegracion.HL7, "2.5.1", "MSH|^~")))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.enviarSolicitud(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.enviarInforme(doctor, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.sincronizarPaciente(administrador, null,
                        OperacionAdmision.ALTA)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.sincronizarPaciente(administrador, paciente(), null))
                .getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, null)).getError().getStatus());
    }

    @Test
    void obtenerAntecedentesDevuelveLosAntecedentesDelPaciente() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        List<AntecedenteClinicoDTO> antecedentes = api.obtenerAntecedentes(doctor, 42L);

        assertEquals(2, antecedentes.size());
        assertTrue(antecedentes.stream()
                .allMatch(antecedente -> antecedente.getPacienteId().equals(42L)));
        assertTrue(antecedentes.stream()
                .allMatch(antecedente -> !antecedente.getDescripcion().isBlank()));
        assertNotNull(antecedentes.get(0).getFecha());
        assertEquals(2, api.obtenerAntecedentes(administrador, 42L).size());
    }

    @Test
    void listarImagenesDevuelveLasImagenesDelEstudioDicom() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        List<ImagenMedicaDTO> imagenes = api.listarImagenes(doctor, mensajeDicom());

        assertEquals(2, imagenes.size());
        assertTrue(imagenes.stream()
                .allMatch(imagen -> "1.2.840.113619.2.55.3.604688.1".equals(imagen.getEstudioId())));
        assertTrue(imagenes.stream().allMatch(imagen -> "DICOM".equals(imagen.getFormato())));
    }

    @Test
    void lasOperacionesDeEnvioAceptanDatosValidos() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        api.enviarSolicitud(doctor, solicitud());
        api.enviarInforme(doctor, informe());
        api.sincronizarPaciente(administrador, paciente(), OperacionAdmision.ALTA);
        api.sincronizarPaciente(administrador, paciente(), OperacionAdmision.MODIFICACION);
        api.sincronizarPaciente(administrador, paciente(), OperacionAdmision.BAJA);
    }

    @Test
    void consultarFallosDevuelveLosFallosDeDemostracion() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        List<FalloIntegracionDTO> fallos = api.consultarFallos(administrador);

        assertEquals(3, fallos.size());
        assertEquals(SistemaHospitalario.HCE, fallos.get(0).getSistema());
        assertEquals(TipoMensajeIntegracion.HL7, fallos.get(0).getTipoMensaje());
        assertEquals(EstadoIntegracion.PENDIENTE, fallos.get(0).getEstado());
        assertEquals(EstadoIntegracion.FALLIDA, fallos.get(1).getEstado());
        assertEquals(3, fallos.get(1).getIntentos());
        assertTrue(fallos.stream().allMatch(fallo -> !fallo.getDetalle().isBlank()));
    }

    @Test
    void reintentarResuelveElFalloPendienteYRechazaLosNoReintentables() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        FalloIntegracionDTO resuelto = api.reintentar(administrador, 1L);

        assertEquals(EstadoIntegracion.RESUELTA, resuelto.getEstado());
        assertEquals(2, resuelto.getIntentos());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 1L)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 2L)).getError().getStatus());
        assertEquals(404, assertThrows(ApiException.class,
                () -> api.reintentar(administrador, 999L)).getError().getStatus());
    }

    @Test
    void reintentarPendientesResuelveSoloLosQuePuedenYDevuelveElNumero() {
        IntegracionHospitalariaApiClient api =
                new IntegracionHospitalariaApiClientRest("http://localhost");

        assertEquals(2, api.reintentarPendientes(administrador));
        assertEquals(0, api.reintentarPendientes(administrador));
        assertTrue(api.consultarFallos(administrador).stream()
                .noneMatch(fallo -> fallo.getEstado() == EstadoIntegracion.PENDIENTE));
    }

    private static MensajeIntegracionDTO mensajeDicom() {
        return new MensajeIntegracionDTO(TipoMensajeIntegracion.DICOM, "DICOM PS3.3",
                "1.2.840.113619.2.55.3.604688.1");
    }

    private static SolicitudPruebaDTO solicitud() {
        TipoPruebaDTO tipo = new TipoPruebaDTO();
        tipo.setId(1L);
        SolicitudPruebaDTO solicitud = new SolicitudPruebaDTO();
        solicitud.setPacienteId(1L);
        solicitud.setTipoPrueba(tipo);
        return solicitud;
    }

    private static InformeClinicoDTO informe() {
        InformeClinicoDTO informe = new InformeClinicoDTO();
        informe.setId(1L);
        informe.setSolicitudId(1L);
        informe.setPacienteId(1L);
        informe.setFecha(Instant.now());
        return informe;
    }

    private static PacienteDTO paciente() {
        PacienteDTO paciente = new PacienteDTO();
        paciente.setId(1L);
        paciente.setDni("00000001A");
        paciente.setNombre("Paciente");
        return paciente;
    }

    /**
     * Doble de {@link Solicitante} que permite simular un DNI nulo o en blanco.
     */
    private static final class SolicitanteSinDni extends Solicitante {

        private final String dni;

        private SolicitanteSinDni(String dni) {
            super("00000000T", RolSolicitante.ADMINISTRADOR);
            this.dni = dni;
        }

        @Override
        public String getDni() {
            return dni;
        }
    }
}
