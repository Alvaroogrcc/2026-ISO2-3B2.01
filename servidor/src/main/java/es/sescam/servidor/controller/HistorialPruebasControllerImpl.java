package es.sescam.servidor.controller;

import java.util.List;
import java.util.Objects;

import es.sescam.servidor.model.EntradaHistorialPrueba;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.HistorialPruebasService;

/**
 * Implementación del controlador del historial de pruebas (CU-03).
 * <p>
 * Solo delega en {@link HistorialPruebasService}; no contiene reglas de negocio
 * ni acceso directo a repositorios.
 * </p>
 */
public class HistorialPruebasControllerImpl implements HistorialPruebasController {

    private final HistorialPruebasService historialPruebasService;

    /**
     * Crea el controlador con el servicio del historial.
     *
     * @param historialPruebasService servicio del historial de pruebas
     */
    public HistorialPruebasControllerImpl(HistorialPruebasService historialPruebasService) {
        this.historialPruebasService = Objects.requireNonNull(historialPruebasService,
                "historialPruebasService");
    }

    @Override
    public List<EntradaHistorialPrueba> listarMisPruebas(Usuario usuario) {
        return historialPruebasService.listarMisPruebas(usuario);
    }

    @Override
    public EntradaHistorialPrueba obtenerDetalle(Usuario usuario, Long solicitudId) {
        return historialPruebasService.obtenerDetalle(usuario, solicitudId);
    }
}
