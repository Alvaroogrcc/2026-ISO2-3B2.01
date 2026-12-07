package es.sescam.cliente.soporte;


import java.util.List;

import es.sescam.cliente.model.HuecoAgendaDTO;
import es.sescam.cliente.model.SolicitudEstadoDTO;
import es.sescam.cliente.view.contratos.EstadoSolicitudesView;

/**
 * Implementación de referencia sin interfaz gráfica de la vista de estado de
 * solicitudes y agendas (CU-08).
 */
public class EstadoSolicitudesViewImpl implements EstadoSolicitudesView {

    @Override
    public void mostrarSolicitudes(List<SolicitudEstadoDTO> solicitudes) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarDetalle(SolicitudEstadoDTO solicitud) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarError(String mensaje) {
        // Implementación de vista pendiente
    }
}
