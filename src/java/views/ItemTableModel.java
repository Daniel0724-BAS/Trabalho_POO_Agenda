package views;

import model.ItemAgenda;
import model.Tarefa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class ItemTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUNAS = {"Tipo", "Título", "Horário", "Prioridade", "Status"};

    private List<ItemAgenda> itens;
    private LocalDate dataReferencia;

    public ItemTableModel() {
        this.itens = new ArrayList<>();
        this.dataReferencia = LocalDate.now();
    }

    public void setItens(List<ItemAgenda> itens, LocalDate data) {
        this.itens = new ArrayList<>(itens);
        this.dataReferencia = data;
        fireTableDataChanged();
    }

    public ItemAgenda getItemAt(int linha) {
        return itens.get(linha);
    }

    public boolean isAtrasado(int linha) {
        return itens.get(linha).isAtrasado(dataReferencia);
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        ItemAgenda item = itens.get(linha);
        switch (coluna) {
            case 0:
                return item.getTipo();
            case 1:
                return item.getTitulo();
            case 2:
		if (item.getHorarioReferencia().equals(item.getHorarioLimite())) {
                    return item.getHorarioReferencia().toString();
                }
                return item.getHorarioReferencia() + " - " + item.getHorarioLimite();
            case 3:
                if (item instanceof Tarefa) {
                    return ((Tarefa) item).getPrioridade().getRotulo();
                }
                return "-";
            case 4:
                return item.isConcluido() ? "Concluído" : "Pendente";
            default:
                return null;
        }
    }
}