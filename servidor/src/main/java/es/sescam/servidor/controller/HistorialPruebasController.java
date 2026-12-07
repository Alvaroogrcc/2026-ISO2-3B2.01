package es.sescam.servidor.controller;

import java.util.List;

import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de entrada del historial de pruebas diagnósticas (CU-03).
 * <p>
 * La puerta de entrada delega en el servicio; las reglas de negocio, el control
 * de acceso y la auditoría viven en la capa de servicio.
 * </p>
 */
public interface HistorialPruebasController {

    /**
     * Lista las pruebas del historial del paciente autenticado.
     *
     * @param usuario paciente autenticado
     * @return entradas del historial propio
     */
    List<EntradaHistorialPrueba> listarMisPruebas(Usuario usuario);

    /**
     * Obtiene el detalle de una prueba del historial propio.
     *
     * @param usuario paciente autenticado
     * @param solicitudId identificador de la solicitud
     * @return entrada del historial con el detalle del informe
     */
    EntradaHistorialPrueba obtenerDetalle(Usuario usuario, Long solicitudId);
}
