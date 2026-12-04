
package app;

import javax.swing.SwingUtilities;

/**
 * Entry point of the bookkeeping desktop application.
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> AppBuilder.build().setVisible(true));
    }
}
