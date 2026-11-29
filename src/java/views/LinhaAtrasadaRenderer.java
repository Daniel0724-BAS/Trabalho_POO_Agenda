package views;

public class LinhaAtrasadaRenderer {

    private ItemTableModel modelo;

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
