package es.sescam.cliente.view;

import java.util.List;

import es.sescam.cliente.model.EncuestaSatisfaccionDTO;
import es.sescam.cliente.model.IncidenciaPacienteDTO;

/**
 * Implementación base de la vista de incidencias y encuestas (CU-04).
 */
public class IncidenciaEncuestaViewImpl implements IncidenciaEncuestaView {

    @Override
    public void mostrarIncidencia(IncidenciaPacienteDTO incidencia) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarIncidenciasPaciente(List<IncidenciaPacienteDTO> incidencias) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarEncuesta(EncuestaSatisfaccionDTO encuesta) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Implementación de vista pendiente
    }
}
