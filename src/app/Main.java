package app;

import escototo.MainMenu;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Program entry point. Opens the main menu.
 * Owner: Escototo
 */
public class Main {

    public static void main(String[] args) {
        // Swing must be used from the Event Dispatch Thread (EDT), so we start there.
        SwingUtilities.invokeLater(() -> {
            try {
                // Look like a normal Windows/Mac/Linux app instead of the default Java look.
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Not important: keep the default look if this fails.
            }
            new MainMenu().setVisible(true);
        });
    }
}
