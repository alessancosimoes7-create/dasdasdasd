package chaos;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;

/** Ponto de entrada do Windows Chaos. */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Este programa precisa de uma interface gráfica (Windows).");
            return;
        }
        SwingUtilities.invokeLater(() -> new ChaosApp().start());
    }
}
