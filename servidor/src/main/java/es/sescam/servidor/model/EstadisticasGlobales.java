package es.sescam.servidor.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Estadísticas globales y reporte consolidado del sistema (CU-21).
 * <p>
 * Contiene el periodo consultado y las filas agregadas por módulo, rol, tipo de
 * prueba y estado. Es un modelo de datos sin lógica de negocio.
 * </p>
 */
public class EstadisticasGlobales {

    private LocalDate desde;
    private LocalDate hasta;
    private List<FilaEstadistica> filas = new ArrayList<>();

    /**
     * Crea unas estadísticas vacías.
     */
    public EstadisticasGlobales() {
    }

    /**
     * Crea unas estadísticas con todos sus datos.
     *
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param filas filas agregadas
     */
    public EstadisticasGlobales(LocalDate desde, LocalDate hasta,
                                List<FilaEstadistica> filas) {
        this.desde = desde;
        this.hasta = hasta;
        setFilas(filas);
    }

    public LocalDate getDesde() {
        return desde;
    }

    public void setDesde(LocalDate desde) {
        this.desde = desde;
    }

    public LocalDate getHasta() {
        return hasta;
    }

    public void setHasta(LocalDate hasta) {
        this.hasta = hasta;
    }

    public List<FilaEstadistica> getFilas() {
        return filas;
    }

    public void setFilas(List<FilaEstadistica> filas) {
        this.filas = filas == null ? new ArrayList<>() : new ArrayList<>(filas);
    }
}
