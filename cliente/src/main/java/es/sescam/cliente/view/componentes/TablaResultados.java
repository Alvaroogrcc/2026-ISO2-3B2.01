package es.sescam.cliente.view.componentes;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Tabla de resultados reutilizable por todos los paneles.
 */
public final class TablaResultados extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modelo = new DefaultTableModel() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);

    /**
     * Crea la tabla vacía.
     */
    public TablaResultados() {
        super(new BorderLayout());
        tabla.setAutoCreateRowSorter(true);
        tabla.setFillsViewportHeight(true);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    /**
     * Muestra una lista de filas.
     *
     * @param columnas nombres de columna
     * @param filas valores de cada fila
     */
    public void mostrar(String[] columnas, List<Object[]> filas) {
        modelo.setDataVector(filas.toArray(new Object[0][]), columnas);
    }

    /**
     * Vacía la tabla.
     */
    public void limpiar() {
        modelo.setRowCount(0);
        modelo.setColumnCount(0);
    }

    /**
     * Devuelve el número de filas visibles.
     *
     * @return filas de la tabla
     */
    public int filas() {
        return modelo.getRowCount();
    }
}
