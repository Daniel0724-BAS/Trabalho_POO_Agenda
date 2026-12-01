package views;

import exception.AgendaException;
import exception.HorarioInvalidoException;
import model.Evento;
import model.ItemAgenda;
import model.Lembrete;
import model.Prioridade;
import model.Tarefa;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class AgendaFrame extends JFrame {

    private void limparCampos() {
        txtTitulo.setText("");
        txtDescricao.setText("");
        txtHorario.setText("");
        txtHorarioFim.setText("");
        cbPrioridade.setSelectedIndex(0);
        chkAlertaSonoro.setSelected(false);
        tabelaItens.clearSelection();

    }

    private void adicionarPelaTela() {
        try {
            String tipo = (String) cbTipo.getSelectedItem();
            String titulo = txtTitulo.getText.getText().trim();
            String descricao = txtDescricao.getText().trim();
            LocalTime horario = LerHorario(txtHorario.getText());
            List<ItemAgenda> conflitos;

            if ("Evento".equals(tipo)) {
                LocalTime fim = lerHorario(txtHorarioFim.getText());
                conflitos = controller.adicionarEvento(titulo, descricao, horario, fim);

            } else if ("Tarefa".equals(tipo)) {
                Prioridade prioridade = (Prioridade) cbPrioridade.getSelectedItem();
                conflitos = controller.adicionarTarefa(titulo, descricao, horario, prioridade);
            } else {
                conflitos = controller.adicionarLembrete(titulo, descricao, horario, chkAlertaSonoro.isSelected());
            }

            atualizarTabela(); 
            atualizarVagas();
            limparCampos();
            avisarConflito(conflitos);
        } catch (AgendaException e) {
            mostrarErro(e.getMessege());

        }
    }

    private void removerPelaTela() {
        ItemAgenda item = itemSelecionado();
        if (item == null) {
            return;
        }
        try {
            controller.removerItem(item.getId());
            atualizarTabela();
            atualizarVagas();

        } catch (AgendaException e) {
            mostrarErro(e.getMessege());
        }
    }
        private void concluirPelaTela() {
            ItemAgenda item = itemSelecionado();
            if (item == null) {
                return;
            }
            try {
                controller.concluirItem(item.getId());
                atualizarTabela();
            } catch (AgendaException e) {
                mostrarErro(e.getMessege());
            }
        }

        private void reabrirPelaTela() {
            ItemAgenda item = itemSelecionado();
            if (item == null) {
                return;
            }
            try {
                controller.reabrirItem(item.getId());
                atualizarTabela();

            } catch (AgendaException e) {
                mostrarErro(e.getMessage());
            }
        }

        private void buscarPelaTela() {
            String texto = txtBusca.getText().trim();
            if (texto.isEmpty()) {
                atualizarTabela();
                return;
            }
            modeloTabela.setItens(controller.buscarPorTitulo(texto), controller.getDataSelecionada());
        }

        private void ordenarPelaTabela() {
            List<ItemAgenda> itens;
            if ("Prioridade".equals(cbOrdenacao.getSelectedItem())) {
                itens = controller.listarItens();
            }
            modeloTabela.setItens(itens, controller.getDataSelecionada());
        }

        private LocalTime lerHorario(String texto) throws HorarioInvalidoException {
            if (texto == null || texto.isBlank()) {
                throw new HorarioInvalidoException("Informe o horário no formato HH:mm.");
            }
            try {
                return LocalTime.parse(text.trim());
            } catch (DateTimeParseException e) {
                throw new HorarioInvalidoException("Horário inválido: use o formato HH:mm (ex: 14:30).");
            }
        }

        
}
