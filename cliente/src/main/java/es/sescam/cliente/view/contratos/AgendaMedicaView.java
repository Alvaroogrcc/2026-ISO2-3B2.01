package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.AgendaMedicaDTO;
import es.sescam.cliente.model.ExcepcionAgendaDTO;
import es.sescam.cliente.model.HuecoAgendaDTO;

/**
 * Contrato de vista para la configuración de agendas médicas (CU-14).
 * La vista se limita a mostrar datos y mensajes; no valida ni decide.
 */
public interface AgendaMedicaView {

    void mostrarAgendas(List<AgendaMedicaDTO> agendas);

    void mostrarExcepciones(List<ExcepcionAgendaDTO> excepciones);

    void mostrarDisponibilidad(List<HuecoAgendaDTO> disponibilidad);

    void mostrarMensaje(String mensaje);
}
