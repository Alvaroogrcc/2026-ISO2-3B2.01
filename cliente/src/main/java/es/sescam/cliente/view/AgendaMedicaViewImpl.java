package es.sescam.cliente.view;

import java.util.List;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;

/**
 * Implementación de vista pendiente de plataforma (escritorio/móvil/web),
 * siguiendo el patrón del resto de vistas del proyecto.
 */
public class AgendaMedicaViewImpl implements AgendaMedicaView {

    @Override
    public void mostrarAgendas(List<AgendaMedicaDTO> agendas) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }
}
