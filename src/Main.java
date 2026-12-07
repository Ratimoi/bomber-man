import javax.swing.SwingUtilities;

import console.MenuConsole;
import gui.JanelaPrincipal;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--console")) {
            MenuConsole.executar();
        } else {
            SwingUtilities.invokeLater(JanelaPrincipal::new);
        }
    }
}
