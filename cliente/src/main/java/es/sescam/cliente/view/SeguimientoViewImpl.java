package es.sescam.cliente.view;

import java.util.List;

import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;

/**
 * Vista de texto de seguimientos. La implementación Swing se encuentra en la
 * aplicación de escritorio; esta clase permite usar el contrato sin UI.
 */
public class SeguimientoViewImpl implements SeguimientoView {

    @Override
    public void mostrarRegla(ReglaSeguimientoDTO regla) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarReglas(List<ReglaSeguimientoDTO> reglas) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarSeguimiento(SeguimientoDTO seguimiento) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarSeguimientos(List<SeguimientoDTO> seguimientos) {
        // Implementación de vista pendiente
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Implementación de vista pendiente
    }
}
