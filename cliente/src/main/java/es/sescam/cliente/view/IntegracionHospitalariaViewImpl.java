package es.sescam.cliente.view;

import java.util.List;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;

/**
 * Implementación sin interfaz gráfica de la vista de integración hospitalaria
 * (CU-20).
 * <p>
 * Sirve como implementación de referencia para los clientes que todavía no
 * disponen de interfaz gráfica. La vista de escritorio se implementa en el
 * panel correspondiente de {@code ClienteMain}.
 * </p>
 */
public class IntegracionHospitalariaViewImpl implements IntegracionHospitalariaView {

    /**
     * Crea una vista de integración hospitalaria sin comportamiento gráfico.
     */
    public IntegracionHospitalariaViewImpl() {
    }

    @Override
    public void mostrarAntecedentes(List<AntecedenteClinicoDTO> antecedentes) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarImagenes(List<ImagenMedicaDTO> imagenes) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarFallo(FalloIntegracionDTO fallo) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarFallos(List<FalloIntegracionDTO> fallos) {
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
