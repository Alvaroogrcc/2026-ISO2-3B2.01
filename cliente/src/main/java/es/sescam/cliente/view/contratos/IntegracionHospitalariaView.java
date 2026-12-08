package es.sescam.cliente.view.contratos;

import java.util.List;

import es.sescam.cliente.model.AntecedenteClinicoDTO;
import es.sescam.cliente.model.FalloIntegracionDTO;
import es.sescam.cliente.model.ImagenMedicaDTO;

/**
 * Contrato de vista de la integración con sistemas hospitalarios (CU-20).
 * <p>
 * La vista solo muestra datos y recoge entradas; no aplica reglas de negocio ni
 * accede a repositorios o servicios del servidor.
 * </p>
 */
public interface IntegracionHospitalariaView {

    /**
     * Muestra un listado de antecedentes clínicos.
     *
     * @param antecedentes antecedentes a mostrar
     */
    void mostrarAntecedentes(List<AntecedenteClinicoDTO> antecedentes);

    /**
     * Muestra un listado de imágenes médicas.
     *
     * @param imagenes imágenes a mostrar
     */
    void mostrarImagenes(List<ImagenMedicaDTO> imagenes);

    /**
     * Muestra un fallo de integración concreto.
     *
     * @param fallo fallo a mostrar
     */
    void mostrarFallo(FalloIntegracionDTO fallo);

    /**
     * Muestra un listado de fallos de integración.
     *
     * @param fallos fallos a mostrar
     */
    void mostrarFallos(List<FalloIntegracionDTO> fallos);

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto a mostrar
     */
    void mostrarMensaje(String mensaje);

    /**
     * Muestra una confirmación de operación correcta.
     *
     * @param mensaje texto de confirmación
     */
    void mostrarConfirmacion(String mensaje);

    /**
     * Muestra un error de operación.
     *
     * @param mensaje texto del error
     */
    void mostrarError(String mensaje);
}
