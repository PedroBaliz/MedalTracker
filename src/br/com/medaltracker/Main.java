
package br.com.medaltracker;

import br.com.medaltracker.repository.MedalhaRepository;
import br.com.medaltracker.service.MedalhaService;
import br.com.medaltracker.ui.MedalhaFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;

public class Main {

    private static final String ARQUIVO_DADOS = "medalhas.csv";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            usarVisualDoSistema();

            try {
                MedalhaRepository repository = new MedalhaRepository(ARQUIVO_DADOS);
                MedalhaService service = new MedalhaService(repository);
                new MedalhaFrame(service).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                    "Não foi possível ler o arquivo " + ARQUIVO_DADOS + ":\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static void usarVisualDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Se não for possível, o Swing usa o visual padrão.
        }
    }
}
