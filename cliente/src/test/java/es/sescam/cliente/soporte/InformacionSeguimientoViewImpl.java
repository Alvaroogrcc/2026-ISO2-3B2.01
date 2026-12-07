package es.sescam.cliente.soporte;


import java.util.List;

import es.sescam.cliente.model.InformacionSeguimientoDTO;
import es.sescam.cliente.view.contratos.InformacionSeguimientoView;

/**
 * Implementación sin interfaz gráfica de la vista de información de seguimiento.
 * <p>
 * Sirve como implementación de referencia para clientes sin representación
 * gráfica. La vista de escritorio se implementa en
 * {@link InformacionSeguimientoViewSwing}.
 * </p>
 */
public class InformacionSeguimientoViewImpl implements InformacionSeguimientoView {

    /**
     * Crea una vista de información de seguimiento sin comportamiento gráfico.
     */
    public InformacionSeguimientoViewImpl() {
    }

    @Override
    public void mostrarInformacionSeguimientos(List<InformacionSeguimientoDTO> seguimientos) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarInformacionSeguimiento(InformacionSeguimientoDTO seguimiento) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarConfirmacion(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarError(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }
}
