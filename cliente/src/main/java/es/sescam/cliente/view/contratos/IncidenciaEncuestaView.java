package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;

/**
 * Contrato de vista de incidencias y encuestas de satisfacción (CU-04).
 */
public interface IncidenciaEncuestaView {

    /**
     * Muestra una incidencia.
     *
     * @param incidencia incidencia a mostrar
     */
    void mostrarIncidencia(IncidenciaPacienteDTO incidencia);

    /**
     * Muestra una lista de incidencias de pacientes.
     *
     * @param incidencias incidencias a mostrar
     */
    void mostrarIncidenciasPaciente(List<IncidenciaPacienteDTO> incidencias);

    /**
     * Muestra una encuesta registrada.
     *
     * @param encuesta encuesta a mostrar
     */
    void mostrarEncuesta(EncuestaSatisfaccionDTO encuesta);

    /**
     * Muestra un mensaje informativo o de error.
     *
     * @param mensaje mensaje a mostrar
     */
    void mostrarMensaje(String mensaje);
}
