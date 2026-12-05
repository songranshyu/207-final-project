
package app;

import javax.swing.SwingUtilities;

import data_access.JsonTransactionRepository;
import view.MainWindow;

/** Entry point of the bookkeeping desktop application. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JsonTransactionRepository repository = new JsonTransactionRepository();
            SampleData.seedIfEmpty(repository);

            final MainWindow window = AppBuilder.build(repository);
            ItemizeFeature.connect(window, repository);
            window.setVisible(true);
        });
    }
}
