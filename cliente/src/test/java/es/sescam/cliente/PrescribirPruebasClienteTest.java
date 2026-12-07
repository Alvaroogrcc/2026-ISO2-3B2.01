package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.controller.SolicitudPruebaController;
import es.sescam.cliente.controller.SolicitudPruebaControllerImpl;
import es.sescam.cliente.model.PrioridadSolicitud;
import es.sescam.cliente.model.SolicitudPruebaDTO;
import es.sescam.cliente.model.TipoPruebaDTO;
import es.sescam.cliente.service.api.SolicitudPruebaApiClient;
import es.sescam.cliente.soporte.SolicitudPruebaApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiError;
import es.sescam.cliente.service.error.ApiException;
import es.sescam.cliente.view.contratos.SolicitudPruebaView;

class PrescribirPruebasClienteTest {

    private final Solicitante doctor = new Solicitante("12345678A", RolSolicitante.DOCTOR);
    private final Solicitante administrativo = new Solicitante("12345678B", RolSolicitante.ADMINISTRADOR);
    private final Solicitante paciente = new Solicitante("12345678C", RolSolicitante.PACIENTE);

    @Test
    void apiListaCatalogoSegunRol() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");

        assertEquals("http://localhost", api.getBaseUrl());
        assertEquals(3, api.listarTiposPrueba(doctor).size());
        assertEquals(3, api.listarTiposPrueba(administrativo).size());
        assertEquals(403, error(() -> api.listarTiposPrueba(paciente)));
        assertEquals(401, error(() -> api.listarTiposPrueba(null)));
    }

    @Test
    void apiPrescribeNormalmenteYAplicaCatalogo() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");
        SolicitudPruebaDTO solicitud = solicitud(1L);

        SolicitudPruebaDTO guardada = api.prescribir(doctor, solicitud);

        assertEquals("PENDIENTE", guardada.getEstado());
        assertEquals("Dolor torácico", guardada.getIndicacionClinica());
        assertEquals("Descartar neumonía", guardada.getJustificacion());
        assertEquals(SolicitudPruebaApiClientDemo.VERSION_CATALOGO, guardada.getVersionCatalogo());
        assertEquals(doctor.getDni(), guardada.getUsuarioValidador());
        assertEquals(false, guardada.getRequiereConsentimientoInformado());
        assertTrue(guardada.getFechaSolicitud() != null);

        SolicitudPruebaDTO conConsentimiento = solicitud(2L);
        conConsentimiento.setConsentimientoInformadoAceptado(true);
        assertEquals(true, api.prescribir(doctor, conConsentimiento).getUsoContraste());
    }

    @Test
    void apiRechazaSolicitudSinConsentimiento() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");

        assertEquals(400, error(() -> api.prescribir(doctor, solicitud(2L))));
    }

    @Test
    void apiValidaSolicitanteYRolDePrescripcion() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");

        assertEquals(401, error(() -> api.prescribir(null, solicitud(1L))));
        assertEquals(403, error(() -> api.prescribir(administrativo, solicitud(1L))));
        assertEquals(403, error(() -> api.prescribir(paciente, solicitud(1L))));
    }

    @Test
    void apiValidaTodosLosCamposDeLaSolicitud() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");

        assertEquals(400, error(() -> api.prescribir(doctor, null)));
        assertEquals(400, error(() -> api.prescribir(doctor, conPaciente(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conDoctor(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conTipo(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conTipo(new TipoPruebaDTO()))));
        assertEquals(400, error(() -> api.prescribir(doctor, conTipoId(99L))));
        assertEquals(400, error(() -> api.prescribir(doctor, conPrioridad(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conIndicacion(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conIndicacion("  "))));
        assertEquals(400, error(() -> api.prescribir(doctor, conJustificacion(null))));
        assertEquals(400, error(() -> api.prescribir(doctor, conJustificacion("  "))));
    }

    @Test
    void apiListaPendientesSegunRol() {
        SolicitudPruebaApiClient api = new SolicitudPruebaApiClientDemo("http://localhost");

        assertTrue(api.listarPendientes(doctor).isEmpty());
        assertTrue(api.listarPendientes(administrativo).isEmpty());
        assertEquals(403, error(() -> api.listarPendientes(paciente)));
        assertEquals(401, error(() -> api.listarPendientes(null)));
    }

    @Test
    void controllerPrescribeListaYCargaCatalogo() {
        ApiEspia api = new ApiEspia();
        VistaEspia vista = new VistaEspia();
        SolicitudPruebaController controller = new SolicitudPruebaControllerImpl(api, vista);
        SolicitudPruebaDTO solicitud = solicitud(1L);

        controller.prescribir(doctor, solicitud);
        assertEquals("Solicitud de prueba registrada correctamente", vista.ultimaConfirmacion);
        controller.listarPendientes(doctor);
        assertEquals(1, vista.ultimasPendientes.size());
        controller.cargarTiposPrueba(doctor);
        assertEquals(1, vista.ultimosTipos.size());
        controller.cargarTiposPrueba(administrativo);
        assertEquals(1, vista.ultimosTipos.size());
    }

    @Test
    void controllerMuestraErroresDeApi() {
        ApiEspia api = new ApiEspia();
        api.error = new ApiException(new ApiError("FORBIDDEN", "Sin permiso", 403));
        VistaEspia vista = new VistaEspia();
        SolicitudPruebaController controller = new SolicitudPruebaControllerImpl(api, vista);

        controller.prescribir(doctor, solicitud(1L));
        controller.listarPendientes(doctor);
        controller.cargarTiposPrueba(doctor);

        assertEquals("Sin permiso", vista.ultimoError);
    }

    private int error(org.junit.jupiter.api.function.Executable llamada) {
        return assertThrows(ApiException.class, llamada).getError().getStatus();
    }

    private SolicitudPruebaDTO solicitud(Long tipoId) {
        TipoPruebaDTO tipo = new TipoPruebaDTO(tipoId, "Prueba", "RX", 10, "Preparación", false, false);
        return new SolicitudPruebaDTO(null, null, PrioridadSolicitud.URGENTE,
                "  Dolor torácico  ", "  Descartar neumonía  ", null, 1L, 2L, tipo, false,
                null, null, null, null, null);
    }

    private SolicitudPruebaDTO conPaciente(Long pacienteId) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setPacienteId(pacienteId);
        return solicitud;
    }

    private SolicitudPruebaDTO conDoctor(Long doctorId) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setDoctorId(doctorId);
        return solicitud;
    }

    private SolicitudPruebaDTO conTipo(TipoPruebaDTO tipo) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setTipoPrueba(tipo);
        return solicitud;
    }

    private SolicitudPruebaDTO conTipoId(Long tipoId) {
        return solicitud(tipoId);
    }

    private SolicitudPruebaDTO conPrioridad(PrioridadSolicitud prioridad) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setPrioridad(prioridad);
        return solicitud;
    }

    private SolicitudPruebaDTO conIndicacion(String indicacion) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setIndicacionClinica(indicacion);
        return solicitud;
    }

    private SolicitudPruebaDTO conJustificacion(String justificacion) {
        SolicitudPruebaDTO solicitud = solicitud(1L);
        solicitud.setJustificacion(justificacion);
        return solicitud;
    }

    static class ApiEspia implements SolicitudPruebaApiClient {
        final SolicitudPruebaDTO devuelta = new SolicitudPruebaDTO();
        ApiException error;

        @Override
        public String getBaseUrl() {
            return "http://local";
        }

        @Override
        public List<TipoPruebaDTO> listarTiposPrueba(Solicitante solicitante) {
            if (error != null) throw error;
            return List.of(new TipoPruebaDTO());
        }

        @Override
        public SolicitudPruebaDTO prescribir(Solicitante solicitante, SolicitudPruebaDTO solicitud) {
            if (error != null) throw error;
            return devuelta;
        }

        @Override
        public List<SolicitudPruebaDTO> listarPendientes(Solicitante solicitante) {
            if (error != null) throw error;
            return List.of(devuelta);
        }
    }

    static class VistaEspia implements SolicitudPruebaView {
        List<TipoPruebaDTO> ultimosTipos = new ArrayList<>();
        List<SolicitudPruebaDTO> ultimasPendientes = new ArrayList<>();
        String ultimaConfirmacion;
        String ultimoError;

        @Override
        public void mostrarTiposPrueba(List<TipoPruebaDTO> tiposPrueba) {
            this.ultimosTipos = new ArrayList<>(tiposPrueba);
        }

        @Override
        public void mostrarSolicitudesPendientes(List<SolicitudPruebaDTO> solicitudes) {
            this.ultimasPendientes = new ArrayList<>(solicitudes);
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
