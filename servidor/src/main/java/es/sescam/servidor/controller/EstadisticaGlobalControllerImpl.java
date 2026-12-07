package es.sescam.servidor.controller;

import java.time.LocalDate;
import java.util.Objects;

import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;
import es.sescam.servidor.service.EstadisticaGlobalService;

/**
 * Implementación del controlador de estadísticas globales (CU-21). Solo delega
 * en el servicio.
 */
public class EstadisticaGlobalControllerImpl implements EstadisticaGlobalController {

    private final EstadisticaGlobalService estadisticaGlobalService;

    /**
     * Crea el controlador con el servicio de estadísticas.
     *
     * @param estadisticaGlobalService servicio de estadísticas globales
     */
    public EstadisticaGlobalControllerImpl(EstadisticaGlobalService estadisticaGlobalService) {
        this.estadisticaGlobalService = Objects.requireNonNull(estadisticaGlobalService,
                "estadisticaGlobalService");
    }

    @Override
    public EstadisticasGlobales obtenerEstadisticas(Usuario usuario, LocalDate desde,
                                                    LocalDate hasta, String modulo, Rol rol,
                                                    Long tipoPruebaId) {
        return estadisticaGlobalService.obtenerEstadisticas(usuario, desde, hasta, modulo, rol,
                tipoPruebaId);
    }

    @Override
    public String exportar(Usuario usuario, EstadisticasGlobales estadisticas) {
        return estadisticaGlobalService.exportar(usuario, estadisticas);
    }
}
