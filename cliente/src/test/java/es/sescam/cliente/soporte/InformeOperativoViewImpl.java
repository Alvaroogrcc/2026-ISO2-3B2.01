package es.sescam.cliente.soporte;


import es.sescam.cliente.model.InformeOperativoDTO;
import es.sescam.cliente.view.contratos.InformeOperativoView;

/**
 * Implementación de referencia sin interfaz gráfica de la vista de informes
 * operativos (CU-16).
 */
public class InformeOperativoViewImpl implements InformeOperativoView {

    @Override
    public void mostrarInforme(InformeOperativoDTO informe) {
        // Implementación de vista pendiente (escritorio/móvil/web)
    }

    @Override
    public void mostrarCsv(String csv) {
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
