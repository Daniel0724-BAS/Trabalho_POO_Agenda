package repository;

import model.Agenda;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class AgendaArquivoRepository implements AgendaRepository {

    private Path caminhoArquivo;

    public AgendaArquivoRepository(Path caminho) {
        this.caminhoArquivo = caminho;
    }

    @Override
    public void salvar(Agenda agenda) throws IOException {
        garantirDiretorio();
        try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(caminhoArquivo))) {
            saida.writeObject(agenda);
        }
    }

    @Override
    public Agenda carregar() throws IOException {
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(caminhoArquivo))) {
            Agenda agenda = (Agenda) entrada.readObject();
            agenda.sincronizarIds();
            return agenda;
        } catch (ClassNotFoundException e) {
            throw new IOException("Arquivo da agenda inválido ou de versão incompatível.", e);
        }
    }

    @Override
    public boolean existeArquivo() {
        return Files.isRegularFile(caminhoArquivo);
    }

    public Path getCaminhoArquivo() {
        return caminhoArquivo;
    }

    private void garantirDiretorio() throws IOException {
        Path pasta = caminhoArquivo.getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
    }
}