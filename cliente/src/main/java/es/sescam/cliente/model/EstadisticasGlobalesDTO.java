package es.sescam.cliente.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Estadísticas globales para viajar por la API del cliente (CU-21).
 */
public class EstadisticasGlobalesDTO {

    private LocalDate desde;
    private LocalDate hasta;
    private List<FilaEstadisticaDTO> filas = new ArrayList<>();
    private String csv;

    /**
     * Crea unas estadísticas vacías.
     */
    public EstadisticasGlobalesDTO() {
    }

    /**
     * Crea unas estadísticas con todos sus datos.
     *
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param filas filas agregadas
     * @param csv contenido CSV
     */
    public EstadisticasGlobalesDTO(LocalDate desde, LocalDate hasta,
                                   List<FilaEstadisticaDTO> filas, String csv) {
        this.desde = desde;
        this.hasta = hasta;
        setFilas(filas);
        this.csv = csv;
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

    public List<FilaEstadisticaDTO> getFilas() {
        return filas;
    }

    public void setFilas(List<FilaEstadisticaDTO> filas) {
        this.filas = filas == null ? new ArrayList<>() : new ArrayList<>(filas);
    }

    public String getCsv() {
        return csv;
    }

    public void setCsv(String csv) {
        this.csv = csv;
    }
}
