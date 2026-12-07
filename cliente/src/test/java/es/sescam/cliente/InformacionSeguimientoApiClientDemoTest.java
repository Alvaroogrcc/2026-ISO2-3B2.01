package es.sescam.cliente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.sescam.cliente.model.EstadoSeguimiento;
import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.service.api.InformacionSeguimientoApiClient;
import es.sescam.cliente.soporte.InformacionSeguimientoApiClientDemo;
import es.sescam.cliente.service.auth.RolSolicitante;
import es.sescam.cliente.service.auth.Solicitante;
import es.sescam.cliente.service.error.ApiException;

/**
 * Pruebas del contrato API de información de seguimiento (CU-05).
 */
class InformacionSeguimientoApiClientDemoTest {

    private final Solicitante paciente = new Solicitante("00000001A", RolSolicitante.PACIENTE);
    private final Solicitante doctor = new Solicitante("00000002B", RolSolicitante.DOCTOR);
    private final Solicitante administrador =
            new Solicitante("00000003C", RolSolicitante.ADMINISTRADOR);

    @Test
    void devuelveLaUrlBaseConLaQueSeConstruyo() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost:8080");

        assertEquals("http://localhost:8080", api.getBaseUrl());
    }

    @Test
    void exigeUnSolicitanteConDni() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarMisSeguimientos(null)).getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarRevisionesProgramadas(new SolicitanteSinDni(null)))
                .getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.obtenerDetalle(new SolicitanteSinDni("   "), 1L))
                .getError().getStatus());
        assertEquals(401, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(new SolicitanteSinDni(null), 101L))
                .getError().getStatus());
    }

    @Test
    void exigeElRolAdecuadoEnLasConsultasDelPaciente() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarMisSeguimientos(doctor)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarMisSeguimientos(administrador)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarRevisionesProgramadas(doctor)).getError().getStatus());
        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarRevisionesProgramadas(administrador)).getError().getStatus());
    }

    @Test
    void validaLosIdentificadoresObligatorios() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(400, assertThrows(ApiException.class,
                () -> api.obtenerDetalle(paciente, null)).getError().getStatus());
        assertEquals(400, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(paciente, null)).getError().getStatus());
    }

    @Test
    void elDetalleInexistenteDevuelveNoEncontrado() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(404, assertThrows(ApiException.class,
                () -> api.obtenerDetalle(paciente, 999L)).getError().getStatus());
    }

    @Test
    void elPacienteVeSusTresSeguimientosOrdenadosPorFecha() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        List<InformacionSeguimientoDTO> seguimientos = api.listarMisSeguimientos(paciente);

        assertEquals(3, seguimientos.size());
        assertEquals(List.of(EstadoSeguimiento.PENDIENTE, EstadoSeguimiento.CANCELADO,
                EstadoSeguimiento.REPROGRAMADO),
                seguimientos.stream().map(InformacionSeguimientoDTO::getEstado).toList());
        assertEquals(List.of(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 24),
                LocalDate.of(2027, 1, 15)),
                seguimientos.stream().map(InformacionSeguimientoDTO::getFechaPrevista).toList());
        assertTrue(seguimientos.stream().allMatch(
                seguimiento -> Long.valueOf(101L).equals(seguimiento.getPacienteId())));
        assertTrue(seguimientos.stream().allMatch(
                seguimiento -> seguimiento.getTipoPruebaNombre() != null
                        && seguimiento.getRecomendaciones() != null
                        && seguimiento.getPreparacionPrevia() != null
                        && seguimiento.getRequisitosSeguridad() != null));
    }

    @Test
    void lasRevisionesProgramadasExcluyenLasCanceladas() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        List<InformacionSeguimientoDTO> revisiones = api.listarRevisionesProgramadas(paciente);

        assertEquals(2, revisiones.size());
        assertEquals(List.of(1L, 2L), revisiones.stream()
                .map(InformacionSeguimientoDTO::getSeguimientoId).toList());
        assertTrue(revisiones.stream().noneMatch(
                seguimiento -> seguimiento.getEstado() == EstadoSeguimiento.CANCELADO));
    }

    @Test
    void elDetalleDevuelveLasRecomendacionesDeLaPrueba() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        InformacionSeguimientoDTO detalle = api.obtenerDetalle(paciente, 2L);

        assertEquals(2L, detalle.getSeguimientoId());
        assertEquals("TAC abdominal con contraste", detalle.getTipoPruebaNombre());
        assertEquals(EstadoSeguimiento.REPROGRAMADO, detalle.getEstado());
        assertEquals(LocalDate.of(2027, 1, 15), detalle.getFechaPrevista());
        assertTrue(detalle.getRecomendaciones().contains("Ayuno de 6 horas"));
        assertEquals("Ayuno de 6 horas y analítica renal reciente.",
                detalle.getPreparacionPrevia());
        assertEquals("Comprobar función renal y alergias al contraste",
                detalle.getRequisitosSeguridad());
    }

    @Test
    void elPersonalAutorizadoPuedeListarPorPaciente() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(3, api.listarPorPaciente(paciente, 101L).size());
        assertEquals(3, api.listarPorPaciente(doctor, 101L).size());
        assertEquals(3, api.listarPorPaciente(administrador, 101L).size());
        assertTrue(api.listarPorPaciente(doctor, 202L).isEmpty());
    }

    @Test
    void unPacienteNoPuedeConsultarLosDatosDeOtroPaciente() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");

        assertEquals(403, assertThrows(ApiException.class,
                () -> api.listarPorPaciente(paciente, 999L)).getError().getStatus());
    }

    @Test
    void losDatosDevueltosSonCopiasIndependientes() {
        InformacionSeguimientoApiClient api =
                new InformacionSeguimientoApiClientDemo("http://localhost");
        InformacionSeguimientoDTO detalle = api.obtenerDetalle(paciente, 1L);

        detalle.setEstado(EstadoSeguimiento.CANCELADO);
        detalle.setRecomendaciones("Modificada");

        InformacionSeguimientoDTO deNuevo = api.obtenerDetalle(paciente, 1L);
        assertEquals(EstadoSeguimiento.PENDIENTE, deNuevo.getEstado());
        assertTrue(deNuevo.getRecomendaciones().contains("No requiere preparación previa"));
    }

    /**
     * Doble de {@link Solicitante} que permite simular un DNI nulo o en blanco.
     */
    private static final class SolicitanteSinDni extends Solicitante {

        private final String dni;

        private SolicitanteSinDni(String dni) {
            super("00000000T", RolSolicitante.PACIENTE);
            this.dni = dni;
        }

        @Override
        public String getDni() {
            return dni;
        }
    }
}
