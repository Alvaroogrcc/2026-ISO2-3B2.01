package es.sescam.servidor.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Informe operativo de admisión (CU-16).
 * <p>
 * Contiene el tipo de informe, el periodo y una tabla simple de columnas y
 * filas que puede exportarse a CSV. Es un modelo de datos sin lógica de negocio.
 * </p>
 */
public class InformeOperativo {

    private TipoInformeOperativo tipo;
    private LocalDate desde;
    private LocalDate hasta;
    private List<String> columnas = new ArrayList<>();
    private List<List<String>> filas = new ArrayList<>();

    /**
     * Crea un informe operativo vacío.
     */
    public InformeOperativo() {
    }

    /**
     * Crea un informe operativo con todos sus datos.
     *
     * @param tipo tipo de informe
     * @param desde primer día del periodo
     * @param hasta último día del periodo
     * @param columnas nombres de las columnas
     * @param filas filas del informe
     */
    public InformeOperativo(TipoInformeOperativo tipo, LocalDate desde, LocalDate hasta,
                            List<String> columnas, List<List<String>> filas) {
        this.tipo = tipo;
        this.desde = desde;
        this.hasta = hasta;
        this.columnas = columnas == null ? new ArrayList<>() : new ArrayList<>(columnas);
        this.filas = copiarFilas(filas);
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
        this.filas = copiarFilas(filas);
    }

    private List<List<String>> copiarFilas(List<List<String>> origen) {
        List<List<String>> copia = new ArrayList<>();
        if (origen == null) {
            return copia;
        }
        for (List<String> fila : origen) {
            copia.add(fila == null ? new ArrayList<>() : new ArrayList<>(fila));
        }
        return copia;
    }
}
