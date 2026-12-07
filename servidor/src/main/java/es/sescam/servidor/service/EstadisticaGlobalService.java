package es.sescam.servidor.service;

import java.time.LocalDate;

import es.sescam.servidor.error.AccesoDenegado;
import es.sescam.servidor.error.ValidacionIncorrecta;
import es.sescam.servidor.model.EstadisticasGlobales;
import es.sescam.servidor.seguridad.Rol;
import es.sescam.servidor.seguridad.Usuario;

/**
 * Contrato de negocio de las estadísticas globales y reportes consolidados
 * (CU-21).
 * <p>
 * Solo el administrador del sistema puede consultar las estadísticas y
 * exportarlas. El reporte se agrega por módulo, rol, tipo de prueba y estado, y
 * puede filtrarse por esos mismos criterios y por periodo.
 * </p>
 * <p>
 * Todas las operaciones comprueban el rol (RNF-SEG-01) y registran el acceso en
 * la auditoría (RNF-SEG-02). Los datos se calculan en memoria.
 * </p>
 */
public interface EstadisticaGlobalService {

    /**
     * Obtiene las estadísticas globales del periodo y aplica los filtros
     * indicados.
     *
     * @param usuario administrador del sistema
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param modulo módulo por el que filtrar, o {@code null}/vacío para todos
     * @param rol rol por el que filtrar, o {@code null} para todos
     * @param tipoPruebaId tipo de prueba por el que filtrar, o {@code null}
     * @return estadísticas agregadas
     * @throws AccesoDenegado si el usuario no es administrador del sistema
     * @throws ValidacionIncorrecta si el periodo o el tipo de prueba no son válidos
     */
    EstadisticasGlobales obtenerEstadisticas(Usuario usuario, LocalDate desde, LocalDate hasta,
                                             String modulo, Rol rol, Long tipoPruebaId);

    /**
     * Exporta las estadísticas a texto CSV.
     *
     * @param usuario administrador del sistema
     * @param estadisticas estadísticas a exportar
     * @return contenido CSV
     * @throws AccesoDenegado si el usuario no es administrador del sistema
     * @throws ValidacionIncorrecta si las estadísticas son nulas
     */
    String exportar(Usuario usuario, EstadisticasGlobales estadisticas);
}
