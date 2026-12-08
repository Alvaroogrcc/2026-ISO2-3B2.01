package es.sescam.cliente.soporte;


import java.util.List;

import es.sescam.cliente.model.EntradaHistorialPruebaDTO;
import es.sescam.cliente.view.contratos.HistorialPruebasView;

/**
 * Implementación de referencia sin interfaz gráfica de la vista del historial
 * de pruebas (CU-03). La vista de escritorio se implementa en
 * {@link HistorialPruebasViewSwing}.
 */
public class HistorialPruebasViewImpl implements HistorialPruebasView {

    @Override
    public void mostrarHistorial(List<EntradaHistorialPruebaDTO> historial) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarDetalle(EntradaHistorialPruebaDTO entrada) {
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
