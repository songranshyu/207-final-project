package app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import data_access.JsonTransactionRepository;
import view.MainWindow;

/** Entry point of the bookkeeping desktop application. */
public final class Main {
    private Main() {
    }

    /**
     * Opens the main window.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final JsonTransactionRepository repository = new JsonTransactionRepository();
            SampleData.seedIfEmpty(repository);

            final MainWindow window = AppBuilder.build(repository);
            AppBuilder.connectSync(window, repository);
            ItemizeFeature.connect(window, repository);
            window.setVisible(true);

            final String notice = repository.getNotice();
            if (!notice.isEmpty()) {
                JOptionPane.showMessageDialog(window, notice);
            }
        });
    }
}
