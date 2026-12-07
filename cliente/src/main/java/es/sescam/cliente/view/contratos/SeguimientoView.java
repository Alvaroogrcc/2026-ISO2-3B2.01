package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.ReglaSeguimientoDTO;
import es.sescam.cliente.model.SeguimientoDTO;

/**
 * Vista de seguimientos periódicos (CU-07). Solo muestra datos y recoge entradas.
 */
public interface SeguimientoView {

    void mostrarRegla(ReglaSeguimientoDTO regla);

    void mostrarReglas(List<ReglaSeguimientoDTO> reglas);

    void mostrarSeguimiento(SeguimientoDTO seguimiento);

    void mostrarSeguimientos(List<SeguimientoDTO> seguimientos);

    void mostrarMensaje(String mensaje);
}
