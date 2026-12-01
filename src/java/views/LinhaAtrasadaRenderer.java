package views;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class LinhaAtrasadaRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final ItemTableModel modelo;

    public LinhaAtrasadaRenderer(ItemTableModel modelo) {
        this.modelo = modelo;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        Component celula = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
            int linhaModelo = table.convertRowIndexToModel(row);
            celula.setForeground(modelo.isAtrasado(linhaModelo) ? Color.RED : table.getForeground());
        }
        return celula;
    }
}