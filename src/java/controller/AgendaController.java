package controller;

import model.Agenda;
import model.Dia;
import model.ItemAgenda;
import model.Evento;
import model.Tarefa;
import model.Lembrete;
import model.Prioridade;
import java.io.IOException;

import repository.AgendaRepository;

import exception.ItemNaoEncontradoException;
import exception.LimiteDiaExcedidoException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class AgendaController {

    private Agenda agenda;
    private final AgendaRepository repositorio;
    private LocalDate dataSelecionada;

    public AgendaController(AgendaRepository repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio);
        this.dataSelecionada = LocalDate.now();

        carregarAgenda();
    }

    public LocalDate getDataSelecionada() {
        return dataSelecionada;
    }

    public void irParaData(LocalDate data) {
        this.dataSelecionada = Objects.requireNonNull(data);
    }

    public void irParaDiaAnterior() {
        dataSelecionada = dataSelecionada.minusDays(1);
    }

    public void irParaProximoDia() {
        dataSelecionada = dataSelecionada.plusDays(1);
    }

    public List<ItemAgenda> adicionarEvento(
            String titulo,
            String descricao,
            LocalTime inicio,
            LocalTime fim)
            throws LimiteDiaExcedidoException {

        Evento evento = new Evento(
                titulo, descricao, inicio, fim);

        List<ItemAgenda> conflitos =
                agenda.adicionarItem(dataSelecionada, evento);

        salvar();

        return conflitos;
    }

    public List<ItemAgenda> adicionarTarefa(
            String titulo,
            String descricao,
            LocalTime prazo,
            Prioridade prioridade)
            throws LimiteDiaExcedidoException {

        Tarefa tarefa = new Tarefa(
                titulo, descricao, prazo, prioridade);

        List<ItemAgenda> conflitos =
                agenda.adicionarItem(dataSelecionada, tarefa);

        salvar();

        return conflitos;
    }

    public List<ItemAgenda> adicionarLembrete(
            String titulo,
            String descricao,
            LocalTime horario,
            boolean alertaSonoro)
            throws LimiteDiaExcedidoException {

        Lembrete lembrete = new Lembrete(
                titulo, descricao, horario, alertaSonoro);

        List<ItemAgenda> conflitos =
                agenda.adicionarItem(dataSelecionada, lembrete);

        salvar();

        return conflitos;
    }

    public List<ItemAgenda> editarItem(
            int id,
            String titulo,
            String descricao,
            LocalTime inicio,
            LocalTime fim)
            throws ItemNaoEncontradoException {

        ItemAgenda item =
                agenda.buscarItem(dataSelecionada, id);

        if (!(item instanceof Evento evento)) {
            throw new IllegalArgumentException(
                    "O item selecionado não é um evento.");
        }

        Evento novo = new Evento(
                titulo, descricao, inicio, fim);

        novo.validar();

        evento.setTitulo(titulo);
        evento.setDescricao(descricao);
        evento.setHorarioInicio(inicio);
        evento.setHorarioFim(fim);

        List<ItemAgenda> conflitos =
                agenda.editarItem(dataSelecionada, evento);

        salvar();

        return conflitos;
    }

    public List<ItemAgenda> editarItem(
            int id,
            String titulo,
            String descricao,
            LocalTime prazo,
            Prioridade prioridade)
            throws ItemNaoEncontradoException {

        ItemAgenda item =
                agenda.buscarItem(dataSelecionada, id);

        if (!(item instanceof Tarefa tarefa)) {
            throw new IllegalArgumentException(
                    "O item selecionado não é uma tarefa.");
        }


        Tarefa nova = new Tarefa(
                titulo, descricao, prazo, prioridade);

        nova.validar();

        tarefa.setTitulo(titulo);
        tarefa.setDescricao(descricao);
        tarefa.setPrazo(prazo);
        tarefa.setPrioridade(prioridade);

        List<ItemAgenda> conflitos =
                agenda.editarItem(dataSelecionada, tarefa);

        salvar();

        return conflitos;
    }

    public List<ItemAgenda> editarItem(
            int id,
            String titulo,
            String descricao,
            LocalTime horario,
            boolean alertaSonoro)
            throws ItemNaoEncontradoException {

        ItemAgenda item =
                agenda.buscarItem(dataSelecionada, id);

        if (!(item instanceof Lembrete lembrete)) {
            throw new IllegalArgumentException(
                    "O item selecionado não é um lembrete.");
        }

        Lembrete novo = new Lembrete(
                titulo, descricao, horario, alertaSonoro);

        novo.validar();

        lembrete.setTitulo(titulo);
        lembrete.setDescricao(descricao);
        lembrete.setHorario(horario);
        lembrete.setAlertaSonoro(alertaSonoro);

        List<ItemAgenda> conflitos =
                agenda.editarItem(dataSelecionada, lembrete);

        salvar();

        return conflitos;
    }

    public void removerItem(int id)
            throws ItemNaoEncontradoException {

        agenda.removerItem(dataSelecionada, id);
        salvar();
    }

    public void concluirItem(int id)
            throws ItemNaoEncontradoException {

        agenda.concluirItem(dataSelecionada, id);
        salvar();
    }

    public void reabrirItem(int id)
            throws ItemNaoEncontradoException {

        agenda.reabrirItem(dataSelecionada, id);
        salvar();
    }

    public List<ItemAgenda> listarItens() {
        return agenda.listarItens(dataSelecionada);
    }

    public List<ItemAgenda> listarPorPrioridade() {
        return agenda.listarPorPrioridade(dataSelecionada);
    }

    public List<ItemAgenda> buscarPorTitulo(String trecho) {
        return agenda.buscarPorTitulo(
                dataSelecionada, trecho);
    }

    public int getVagasDisponiveis() {
        return agenda.getVagasDisponiveis(dataSelecionada);
    }

    public int getLimiteItens() {
        return Dia.getLimiteItens();
    }

    public boolean isItemAtrasado(ItemAgenda item) {
        return item.isAtrasado(dataSelecionada);
    }

    public void carregarAgenda() {
        try {
            if (repositorio.existeArquivo()) {
                agenda = repositorio.carregar();
            } else {
                agenda = new Agenda("Minha Agenda");
            }
            agenda.sincronizarIds();
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao carregar a agenda.", e);
        }
    }

    private void salvar() {
        try {
            repositorio.salvar(agenda);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Erro ao salvar a agenda.", e);
        }
    }
}
