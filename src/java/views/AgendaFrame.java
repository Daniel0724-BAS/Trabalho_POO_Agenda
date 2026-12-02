package views;

import exception.*;
import model.Evento;
import model.ItemAgenda;
import model.Lembrete;
import model.Prioridade;
import model.Tarefa;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import controller.AgendaController;
import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class AgendaFrame extends JFrame {

    private final AgendaController controller;

    private ItemTableModel modeloTabela;
    private JTable tabelaItens;

    private JLabel lblData;
    private JLabel lblVagas;

    private JTextField txtData;
    private JComboBox<String> cbTipo;
    private JTextField txtTitulo;
    private JTextArea txtDescricao;
    private JTextField txtHorario;
    private JTextField txtHorarioFim;
    private JComboBox<Prioridade> cbPrioridade;
    private JCheckBox chkAlertaSonoro;

    private JTextField txtBusca;
    private JComboBox<String> cbOrdenacao;

    private JButton btnAdicionar;
    private JButton btnEditar;
    private JButton btnRemover;
    private JButton btnConcluir;
    private JButton btnReabrir;

    private JButton btnDiaAnterior;
    private JButton btnProximoDia;
    private JButton btnIrParaData;
    private JButton btnBuscar;

    public AgendaFrame(AgendaController controller) {

        this.controller = Objects.requireNonNull(controller);

        setTitle("Agenda Pessoal");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        inicializarComponentes();

        add(montarPainelNavegacao(), BorderLayout.NORTH);
        add(montarPainelFormulario(), BorderLayout.WEST);
        add(montarPainelTabela(), BorderLayout.CENTER);

        configurarTabela();
        configurarEventos();
        atualizarTabela();
        atualizarVagas();
        atualizarCamposPorTipo();
    }

    private void inicializarComponentes() {

        modeloTabela = new ItemTableModel();
        tabelaItens = new JTable(modeloTabela);

        lblData = new JLabel(
                controller.getDataSelecionada().toString());

        lblVagas = new JLabel();

        txtData = new JTextField(
                controller.getDataSelecionada().toString(), 10);

        cbTipo = new JComboBox<>(
                new String[]{"Evento", "Tarefa", "Lembrete"});

        txtTitulo = new JTextField(20);

        txtDescricao = new JTextArea(4, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);

        txtHorario = new JTextField(10);
        txtHorarioFim = new JTextField(10);

        cbPrioridade = new JComboBox<>(
                Prioridade.values());

        chkAlertaSonoro = new JCheckBox("Alerta sonoro");

        txtBusca = new JTextField(15);

        cbOrdenacao = new JComboBox<>(
                new String[]{"Horário", "Prioridade"});

        btnAdicionar = new JButton("Adicionar");
        btnEditar = new JButton("Editar");
        btnRemover = new JButton("Remover");
        btnConcluir = new JButton("Concluir");
        btnReabrir = new JButton("Reabrir");

        btnDiaAnterior = new JButton("Dia anterior");
        btnProximoDia = new JButton("Próximo dia");
        btnIrParaData = new JButton("Ir para data");
        btnBuscar = new JButton("Buscar");
    }

    private JPanel montarPainelNavegacao() {

        JPanel painel = new JPanel(new FlowLayout());

        painel.add(btnDiaAnterior);
        painel.add(lblData);
        painel.add(btnProximoDia);

        painel.add(new JLabel("Data:"));
        painel.add(txtData);
        painel.add(btnIrParaData);

        painel.add(lblVagas);

        return painel;
    }

    private JPanel montarPainelFormulario() {

        JPanel painel = new JPanel();

        painel.setLayout(
                new BoxLayout(painel, BoxLayout.Y_AXIS));

        painel.setBorder(
                BorderFactory.createTitledBorder("Dados do item"));

        painel.add(new JLabel("Tipo:"));
        painel.add(cbTipo);

        painel.add(new JLabel("Título:"));
        painel.add(txtTitulo);

        painel.add(new JLabel("Descrição:"));
        painel.add(new JScrollPane(txtDescricao));

        painel.add(new JLabel("Horário / Prazo:"));
        painel.add(txtHorario);

        painel.add(new JLabel("Horário final:"));
        painel.add(txtHorarioFim);

        painel.add(new JLabel("Prioridade:"));
        painel.add(cbPrioridade);

        painel.add(chkAlertaSonoro);

        JPanel painelBotoes = new JPanel(
                new GridLayout(0, 2, 5, 5));

        painelBotoes.add(btnAdicionar);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnRemover);
        painelBotoes.add(btnConcluir);
        painelBotoes.add(btnReabrir);

        painel.add(painelBotoes);

        return painel;
    }

    private JPanel montarPainelTabela() {

        JPanel painel = new JPanel(new BorderLayout());

        painel.setBorder(
                BorderFactory.createTitledBorder("Itens da agenda"));

        JPanel painelBusca = new JPanel(new FlowLayout());

        painelBusca.add(new JLabel("Buscar:"));
        painelBusca.add(txtBusca);
        painelBusca.add(btnBuscar);

        painelBusca.add(new JLabel("Ordenar por:"));
        painelBusca.add(cbOrdenacao);

        painel.add(painelBusca, BorderLayout.NORTH);

        painel.add(
                new JScrollPane(tabelaItens),
                BorderLayout.CENTER);

        return painel;
    }

    private void configurarTabela() {

        tabelaItens.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabelaItens.setRowHeight(25);
        tabelaItens.setFillsViewportHeight(true);

        tabelaItens.getTableHeader()
                .setReorderingAllowed(false);

        LinhaAtrasadaRenderer renderer =
                new LinhaAtrasadaRenderer(modeloTabela);

        for (int i = 0; i < tabelaItens.getColumnCount(); i++) {
            tabelaItens.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(renderer);
        }
    }

    private void configurarEventos() {

        btnAdicionar.addActionListener(e -> adicionarPelaTela());
        btnEditar.addActionListener(e -> editarPelaTela());
        btnRemover.addActionListener(e -> removerPelaTela());
        btnConcluir.addActionListener(e -> concluirPelaTela());
        btnReabrir.addActionListener(e -> reabrirPelaTela());

        btnDiaAnterior.addActionListener(e -> diaAnteriorPelaTela());
        btnProximoDia.addActionListener(e -> proximoDiaPelaTela());
        btnIrParaData.addActionListener(e -> irParaDataPelaTela());
        btnBuscar.addActionListener(e -> buscarPelaTela());

        cbOrdenacao.addActionListener(e -> ordenarPelaTela());
        cbTipo.addActionListener(e -> atualizarCamposPorTipo());

        tabelaItens.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherCamposComSelecao();
            }
        });
    }

    private void atualizarTabela() {

        List<ItemAgenda> itens;

        if ("Prioridade".equals(cbOrdenacao.getSelectedItem())) {

            itens = controller.listarPorPrioridade();

        } else {

            itens = controller.listarItens();
        }

        modeloTabela.setItens(
                itens, controller.getDataSelecionada());

        lblData.setText(
                controller.getDataSelecionada().toString());

        txtData.setText(
                controller.getDataSelecionada().toString());

        atualizarVagas();
    }

    private void atualizarVagas() {

        int vagas = controller.getVagasDisponiveis();
        int limite = controller.getLimiteItens();

        lblVagas.setText(
                "Vagas disponíveis: " + vagas + "/" + limite);

        btnAdicionar.setEnabled(vagas > 0);
    }

    private void atualizarCamposPorTipo() {

        String tipo = (String) cbTipo.getSelectedItem();

        txtHorarioFim.setEnabled("Evento".equals(tipo));

        cbPrioridade.setEnabled("Tarefa".equals(tipo));

        chkAlertaSonoro.setEnabled("Lembrete".equals(tipo));
    }

    private void preencherCamposComSelecao() {

        int linha = tabelaItens.getSelectedRow();

        if (linha == -1) {
            return;
        }

        int linhaModelo =
                tabelaItens.convertRowIndexToModel(linha);

        ItemAgenda item = modeloTabela.getItemAt(linhaModelo);

        if (item == null) {
            return;
        }

        txtTitulo.setText(item.getTitulo());
        txtDescricao.setText(item.getDescricao());

        txtHorario.setText("");
        txtHorarioFim.setText("");
        cbPrioridade.setSelectedIndex(-1);
        chkAlertaSonoro.setSelected(false);

        if (item instanceof Evento evento) {

            cbTipo.setSelectedItem("Evento");

            txtHorario.setText(
                    evento.getHorarioInicio().toString());

            txtHorarioFim.setText(
                    evento.getHorarioFim().toString());

        } else if (item instanceof Tarefa tarefa) {

            cbTipo.setSelectedItem("Tarefa");

            txtHorario.setText(
                    tarefa.getPrazo().toString());

            cbPrioridade.setSelectedItem(
                    tarefa.getPrioridade());

        } else if (item instanceof Lembrete lembrete) {

            cbTipo.setSelectedItem("Lembrete");

            txtHorario.setText(
                    lembrete.getHorario().toString());

            chkAlertaSonoro.setSelected(
                    lembrete.isAlertaSonoro());
        }
    }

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
            String titulo = txtTitulo.getText().trim();
            String descricao = txtDescricao.getText().trim();
            LocalTime horario = lerHorario(txtHorario.getText());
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
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void editarPelaTela() {
        ItemAgenda item = itemSelecionado();
        if (item == null) {
            return;
        }
        try {
            String titulo = txtTitulo.getText().trim();
            String descricao = txtDescricao.getText().trim();
            LocalTime horario = lerHorario(txtHorario.getText());
            List<ItemAgenda> conflitos;

            if (item instanceof Evento) {
                LocalTime fim = lerHorario(txtHorarioFim.getText());
                conflitos = controller.editarItem(item.getId(), titulo, descricao, horario, fim);
            } else if (item instanceof Tarefa) {
                Prioridade prioridade = (Prioridade) cbPrioridade.getSelectedItem();
                conflitos = controller.editarItem(item.getId(), titulo, descricao, horario, prioridade);
            } else {
                conflitos = controller.editarItem(item.getId(), titulo, descricao, horario, chkAlertaSonoro.isSelected());
            }

            atualizarTabela();
            limparCampos();
            avisarConflito(conflitos);
        } catch (Exception e) {
            mostrarErro(e.getMessage());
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
            limparCampos();
        } catch (Exception e) {
            mostrarErro(e.getMessage());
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
        } catch (Exception e) {
            mostrarErro(e.getMessage());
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
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void diaAnteriorPelaTela() {
        try {
            controller.irParaDiaAnterior();
            limparCampos();
            atualizarTabela();
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void proximoDiaPelaTela() {
        try {
            controller.irParaProximoDia();
            limparCampos();
            atualizarTabela();
        } catch (Exception e) {
            mostrarErro(e.getMessage());
        }
    }

    private void irParaDataPelaTela() {
        try {
            LocalDate data = LocalDate.parse(txtData.getText().trim());
            controller.irParaData(data);
            limparCampos();
            atualizarTabela();
        } catch (DateTimeParseException e) {
            mostrarErro("Data inválida: use o formato AAAA-MM-DD (ex.: 2026-12-01).");
        } catch (Exception e) {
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

    private void ordenarPelaTela() {
        List<ItemAgenda> itens;
        if ("Prioridade".equals(cbOrdenacao.getSelectedItem())) {
            itens = controller.listarPorPrioridade();
        } else {
            itens = controller.listarItens();
        }
        modeloTabela.setItens(itens, controller.getDataSelecionada());
    }

    private LocalTime lerHorario(String texto) throws HorarioInvalidoException {
        if (texto == null || texto.isBlank()) {
            throw new HorarioInvalidoException("Informe o horário no formato HH:mm.");
        }
        try {
            return LocalTime.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new HorarioInvalidoException("Horário inválido: use o formato HH:mm (ex.: 14:30).");
        }
    }

    private ItemAgenda itemSelecionado() {
        int linha = tabelaItens.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um item na tabela.");
            return null;
        }
        return modeloTabela.getItemAt(tabelaItens.convertRowIndexToModel(linha));
    }

    private void avisarConflito(List<ItemAgenda> conflitos) {
        if (conflitos == null || conflitos.isEmpty()) {
            return;
        }
        StringBuilder mensagem = new StringBuilder("Há conflito de horário com:\n");
        for (ItemAgenda item : conflitos) {
            mensagem.append("- ").append(item.getTitulo()).append(" (").append(item.getResumo()).append(")\n");
        }
        JOptionPane.showMessageDialog(this, mensagem.toString(), "Conflito de horário", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}