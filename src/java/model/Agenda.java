package model;

import exception.ItemNaoEncontradoException;
import exception.LimiteDiaExcedidoException;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public class Agenda implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String nome;
    private final Map<LocalDate, Dia> dias;

    public Agenda(String nome) {
        this.nome = nome;
        this.dias = new TreeMap<>();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Map<LocalDate, Dia> getDias() {
        return new TreeMap<>(dias);
    }

    public Dia buscarDia(LocalDate data) {
        return dias.get(data);
    }

    private Dia buscarOuCriarDia(LocalDate data) {
        return dias.computeIfAbsent(data, Dia::new);
    }

    public List<ItemAgenda> adicionarItem(
            LocalDate data, ItemAgenda item)
            throws LimiteDiaExcedidoException {

        Objects.requireNonNull(data, "Data inválida.");
        Objects.requireNonNull(item, "Item inválido.");

        item.validar();

        Dia dia = buscarOuCriarDia(data);

        List<ItemAgenda> conflitos =
                dia.buscarConflitos(item);

        dia.adicionarItem(item);

        return conflitos;
    }

    public List<ItemAgenda> editarItem(
            LocalDate data, ItemAgenda item)
            throws ItemNaoEncontradoException {

        Objects.requireNonNull(item, "Item inválido.");

        ItemAgenda existente =
                buscarItem(data, item.getId());

        if (existente != item) {
            throw new IllegalArgumentException(
                    "Utilize o item original para edição.");
        }

        item.validar();

        return buscarDia(data).buscarConflitos(item);
    }

    public void removerItem(LocalDate data, int id)
            throws ItemNaoEncontradoException {

        buscarItem(data, id);

        buscarDia(data).removerItem(id);
    }

    public void concluirItem(LocalDate data, int id)
            throws ItemNaoEncontradoException {

        ItemAgenda item = buscarItem(data, id);

        item.concluir();
    }

    public void reabrirItem(LocalDate data, int id)
            throws ItemNaoEncontradoException {

        ItemAgenda item = buscarItem(data, id);

        item.reabrir();
    }

    public ItemAgenda buscarItem(LocalDate data, int id)
            throws ItemNaoEncontradoException {

        Dia dia = buscarDia(data);

        if (dia == null) {
            throw new ItemNaoEncontradoException(
                    "Nenhum dia encontrado na data " + data);
        }

        return dia.buscarItem(id);
    }

    public List<ItemAgenda> listarItens(LocalDate data) {

        Dia dia = buscarDia(data);

        if (dia == null) {
            return new ArrayList<>();
        }

        return dia.listarItens();
    }

    public List<ItemAgenda> listarPorPrioridade(
            LocalDate data) {

        Dia dia = buscarDia(data);

        if (dia == null) {
            return new ArrayList<>();
        }

        return dia.listarPorPrioridade();
    }

    public List<ItemAgenda> buscarPorTitulo(
            LocalDate data, String trecho) {

        Dia dia = buscarDia(data);

        if (dia == null) {
            return new ArrayList<>();
        }

        return dia.buscarPorTitulo(trecho);
    }

    public int getVagasDisponiveis(LocalDate data) {

        Dia dia = buscarDia(data);

        if (dia == null) {
            return Dia.getLimiteItens();
        }

        return dia.getVagasDisponiveis();
    }

    public void sincronizarIds() {

        int maiorId = 0;

        for (Dia dia : dias.values()) {
            maiorId = Math.max(maiorId, dia.getMaiorId());
        }

        ItemAgenda.sincronizarProximoId(maiorId);
    }
}