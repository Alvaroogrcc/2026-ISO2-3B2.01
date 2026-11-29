package es.sescam.cliente.view;

import java.util.List;

import es.sescam.cliente.model.AuditoriaDTO;

/**
 * Implementación sin interfaz gráfica de la vista de auditoría (CU-19).
 * <p>
 * Sirve como implementación de referencia para clientes sin representación
 * gráfica. La pestaña de escritorio se cablea en {@code ClienteMain}.
 * </p>
 */
public class AuditoriaViewImpl implements AuditoriaView {

    /**
     * Crea una vista de auditoría sin comportamiento gráfico.
     */
    public AuditoriaViewImpl() {
    }

    @Override
    public void mostrarPistas(List<AuditoriaDTO> pistas) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarError(String mensaje) {
        // Sin representación gráfica en esta implementación.
    }
}
