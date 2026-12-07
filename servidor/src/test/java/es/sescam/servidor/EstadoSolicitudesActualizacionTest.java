package es.sescam.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.EntidadNoEncontrada;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadoSolicitud;
import es.sescam.servidor.model.SolicitudEstado;

/**
 * Pruebas de actualización de estado y transiciones (CU-08).
 */
class EstadoSolicitudesActualizacionTest extends EstadoSolicitudesServiceTestBase {

    @Test
    void actualizaEstadoYElMedicoLoVe() {
        SolicitudEstado actualizada = servicio.actualizarEstado(administrativo,
                pendiente.getId(), EstadoSolicitud.CITADA);

        assertEquals(EstadoSolicitud.CITADA, actualizada.getEstado());
        SolicitudEstado desdeMedico = servicio.listarMisSolicitudes(medico).stream()
                .filter(s -> pendiente.getId().equals(s.getSolicitudId()))
                .findFirst().orElseThrow();
        assertEquals(EstadoSolicitud.CITADA, desdeMedico.getEstado());
        assertTrue(auditoria.getEventos().stream()
                .anyMatch(e -> e.contains("|CAMBIO_ESTADO")));

        assertEquals(EstadoSolicitud.CANCELADA, servicio.actualizarEstado(administrador,
                paraCancelar.getId(), EstadoSolicitud.CANCELADA).getEstado());
    }

    @Test
    void respetaLasTransicionesDeEstado() {
        assertEquals(EstadoSolicitud.INFORMADA, servicio.actualizarEstado(administrativo,
                otraRealizada.getId(), EstadoSolicitud.INFORMADA).getEstado());
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, pendiente.getId(),
                        EstadoSolicitud.REALIZADA));
        assertThrows(ValidacionIncorrecta.class,
                () -> servicio.actualizarEstado(administrativo, informada.getId(),
                        EstadoSolicitud.CANCELADA));
    }

    @Test
    void rechazaActualizacionesSinPermisoONulas() {
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(medico,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(pacienteUser,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(AccesoDenegado.class, () -> servicio.actualizarEstado(null,
                pendiente.getId(), EstadoSolicitud.CITADA));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(
                administrativo, null, EstadoSolicitud.CITADA));
        assertThrows(ValidacionIncorrecta.class, () -> servicio.actualizarEstado(
                administrativo, pendiente.getId(), null));
        assertThrows(EntidadNoEncontrada.class, () -> servicio.actualizarEstado(
                administrativo, 999L, EstadoSolicitud.CITADA));
    }
}
