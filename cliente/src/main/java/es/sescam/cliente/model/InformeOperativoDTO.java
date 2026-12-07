package es.sescam.cliente.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Informe operativo para viajar por la API del cliente (CU-16).
 */
public class InformeOperativoDTO {

    private TipoInformeOperativo tipo;
    private LocalDate desde;
    private LocalDate hasta;
    private List<String> columnas = new ArrayList<>();
    private List<List<String>> filas = new ArrayList<>();
    private String csv;

    /**
     * Crea un informe vacío.
     */
    public InformeOperativoDTO() {
    }

    /**
     * Crea un informe con todos sus datos.
     *
     * @param tipo tipo de informe
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param columnas columnas del informe
     * @param filas filas del informe
     * @param csv contenido CSV
     */
    public InformeOperativoDTO(TipoInformeOperativo tipo, LocalDate desde, LocalDate hasta,
                               List<String> columnas, List<List<String>> filas, String csv) {
        this.tipo = tipo;
        this.desde = desde;
        this.hasta = hasta;
        setColumnas(columnas);
        setFilas(filas);
        this.csv = csv;
    }

    public TipoInformeOperativo getTipo() {
        return tipo;
    }

    public void setTipo(TipoInformeOperativo tipo) {
        this.tipo = tipo;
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

    public List<String> getColumnas() {
        return columnas;
    }

    public void setColumnas(List<String> columnas) {
        this.columnas = columnas == null ? new ArrayList<>() : new ArrayList<>(columnas);
    }

    public List<List<String>> getFilas() {
        return filas;
    }

    public void setFilas(List<List<String>> filas) {
        List<List<String>> copia = new ArrayList<>();
        if (filas != null) {
            for (List<String> fila : filas) {
                copia.add(fila == null ? new ArrayList<>() : new ArrayList<>(fila));
            }
        }
        this.filas = copia;
    }

    public String getCsv() {
        return csv;
    }

    public void setCsv(String csv) {
        this.csv = csv;
    }
}
