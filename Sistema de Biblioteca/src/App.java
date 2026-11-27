import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import dao.InicializadorBanco;
import ui.TelaPrincipal;

public class App {
    public static void main(String[] args) {
        try {
            InicializadorBanco.inicializar();
            SwingUtilities.invokeLater(
                    () -> new TelaPrincipal().setVisible(true));

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    null,
                    "Não foi possível iniciar o banco: " + erro.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}