package es.sescam.servidor.controller;

import java.time.LocalDate;

import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de entrada de las estadísticas globales (CU-21).
 */
public interface EstadisticaGlobalController {

    /**
     * Obtiene las estadísticas globales filtradas.
     *
     * @param usuario administrador del sistema
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param modulo módulo por el que filtrar
     * @param rol rol por el que filtrar
     * @param tipoPruebaId tipo de prueba por el que filtrar
     * @return estadísticas agregadas
     */
    EstadisticasGlobales obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta,
                                             String modulo, Rol rol, Long tipoPruebaId);

    /**
     * Exporta las estadísticas a CSV.
     *
     * @param usuario administrador del sistema
     * @param estadisticas estadísticas a exportar
     * @return contenido CSV
     */
    String exportar(Usuario usuario, EstadisticasGlobales estadisticas);
}
