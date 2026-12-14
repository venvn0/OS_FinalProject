package app;

import escototo.MainMenu;
import javax.swing.SwingUtilities;
import ui.Theme;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainMenu().setVisible(true);
        });
    }
}
