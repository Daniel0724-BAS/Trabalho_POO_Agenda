package app;

import controller.AgendaController;
import repository.AgendaArquivoRepository;
import repository.AgendaRepository;
import views.AgendaFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    private static final Path CAMINHO_ARQUIVO = Paths.get("dados", "agenda.dat");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // se falhar, o Swing usa o visual padrão
        }

        AgendaRepository repositorio = new AgendaArquivoRepository(CAMINHO_ARQUIVO);

        try {

            AgendaController controller = new AgendaController(repositorio);
            AgendaFrame tela = new AgendaFrame(controller);
            tela.setVisible(true);

        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Não foi possível abrir a agenda:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}