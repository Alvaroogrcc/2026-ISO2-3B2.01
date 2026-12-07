package es.sescam.cliente.soporte;


import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import es.sescam.cliente.model.ListaEsperaDTO;
import es.sescam.cliente.view.contratos.ListaEsperaView;

/**
 * Implementación sin interfaz gráfica de la vista de listas de espera.
 * <p>
 * Sirve como implementación de referencia para clientes sin representación
 * gráfica. La vista de escritorio se implementa en {@link ListaEsperaViewSwing}.
 * </p>
 */
public class ListaEsperaViewImpl implements ListaEsperaView {

    /**
     * Crea una vista de listas de espera sin comportamiento gráfico.
     */
    public ListaEsperaViewImpl() {
    }

    @Override
    public void mostrarListaEspera(List<ListaEsperaDTO> entradas) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarEntrada(ListaEsperaDTO entrada) {
        // Sin representación gráfica en esta implementación.
    }

    @Override
    public void mostrarHueco(Optional<LocalTime> hueco) {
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
