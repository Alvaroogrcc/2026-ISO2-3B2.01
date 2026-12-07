package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.IncidenciaDTO;
import es.sescam.cliente.model.RegistroRealizacionDTO;

/**
 * Contrato de vista del registro de realización de pruebas (CU-10).
 * <p>
 * Solo muestra datos y mensajes; no decide ni valida reglas de negocio.
 * </p>
 */
public interface RegistroRealizacionView {

    /**
     * Muestra el registro de realización de una prueba.
     *
     * @param registro registro a mostrar
     */
    void mostrarRegistro(RegistroRealizacionDTO registro);

    /**
     * Muestra la lista de incidencias documentadas.
     *
     * @param incidencias incidencias a mostrar; nunca nulo
     */
    void mostrarIncidencias(List<IncidenciaDTO> incidencias);

    /**
     * Muestra un mensaje de estado o error.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);
}
