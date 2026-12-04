package view;

import interface_adapter.sync_transactions.SyncTransactionsController;
import interface_adapter.sync_transactions.SyncTransactionsState;
import interface_adapter.sync_transactions.SyncTransactionsViewModel;

import java.awt.Color;
import java.awt.FlowLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * The Sync button and the message from the last sync (use case: Import bank transactions).
 *
 * <p>Pressing Sync runs the sync on a background thread, because it waits for the bank (the first sync can take
 * up to about 30 seconds). Meanwhile the window keeps responding and the button is disabled, so a second sync
 * can't start. The result arrives through the view model (Observer pattern) and is shown next to the button.
 *
 * <p>The sync saves transactions from that background thread, so the main window turns off its other
 * transaction buttons while it runs (see {@link #setOnSyncStarted}); otherwise a list being read or edited at the
 * same moment could crash or show half the changes.
 */
public final class SyncTransactionsView extends JPanel implements PropertyChangeListener {
    private static final int GAP = 8;
    private static final int MAX_MESSAGE_LENGTH = 80;
    private static final Color ERROR_COLOR = Color.RED.darker();

    private final SyncTransactionsController controller;
    private final JButton syncButton = new JButton("Sync");
    private final JLabel statusLabel = new JLabel(" ");
    private final Color normalColor = statusLabel.getForeground();
    private Runnable onSyncStarted = () -> { };
    private Runnable onSyncFinished = () -> { };

    /**
     * Creates the Sync button and starts listening to the view model.
     *
     * @param controller starts a sync
     * @param viewModel tells this view the result of each sync
     */
    public SyncTransactionsView(SyncTransactionsController controller, SyncTransactionsViewModel viewModel) {
        super(new FlowLayout(FlowLayout.RIGHT, GAP, 0));
        this.controller = controller;

        syncButton.addActionListener(event -> startSync());
        add(statusLabel);
        add(syncButton);
        viewModel.addPropertyChangeListener(this);
    }

    /**
     * Sets what to do just before every sync starts; the main window uses this to turn off the buttons that read
     * or change transactions until the sync has finished.
     *
     * @param action runs on Swing's thread before the background sync starts
     */
    public void setOnSyncStarted(Runnable action) {
        this.onSyncStarted = Objects.requireNonNull(action);
    }

    /**
     * Sets what to do after every sync, whether it worked or not; the main window uses this to reload its list
     * and turn its buttons back on.
     *
     * @param action runs on Swing's thread once a sync has finished
     */
    public void setOnSyncFinished(Runnable action) {
        this.onSyncFinished = Objects.requireNonNull(action);
    }

    /**
     * Shows the result of a sync. The view model calls this on the background thread that ran the sync, so the
     * label is updated later on Swing's own thread, the only thread allowed to change Swing components.
     *
     * @param event the change; its new value is the new {@link SyncTransactionsState}
     */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SyncTransactionsViewModel.STATE_PROPERTY.equals(event.getPropertyName())) {
            return;
        }
        final SyncTransactionsState state = (SyncTransactionsState) event.getNewValue();
        SwingUtilities.invokeLater(() -> showMessage(state.getStatusMessage(), state.isError()));
    }

    private void startSync() {
        syncButton.setEnabled(false);
        onSyncStarted.run();
        showMessage("Syncing with your bank...", false);
        new SyncWorker().execute();
    }

    /**
     * Shows a message next to the button, in red if it's an error. Long messages (Plaid's errors can be long) are
     * cut short, with the full text in the tooltip.
     *
     * @param message the message to show
     * @param error true if the message describes a failure
     */
    private void showMessage(String message, boolean error) {
        String shown = message;
        String tooltip = null;
        if (message.length() > MAX_MESSAGE_LENGTH) {
            shown = message.substring(0, MAX_MESSAGE_LENGTH) + "...";
            tooltip = message;
        }
        statusLabel.setText(shown);
        statusLabel.setToolTipText(tooltip);
        if (error) {
            statusLabel.setForeground(ERROR_COLOR);
        } else {
            statusLabel.setForeground(normalColor);
        }
    }

    /**
     * Runs one sync off Swing's thread, then re-enables the button and runs the "finished" action.
     */
    private final class SyncWorker extends SwingWorker<Void, Void> {

        @Override
        protected Void doInBackground() {
            // Waits for the bank; the result reaches the view through the presenter and view model.
            controller.execute();
            return null;
        }

        /**
         * Runs on Swing's thread after the sync. Calling {@code get()} is what reveals an unexpected error (for
         * example the data file couldn't be written): without it, the error would disappear silently. Nothing is
         * lost in that case, because the sync only saves its position once everything else is saved.
         */
        @Override
        protected void done() {
            try {
                get();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                showMessage("Sync was interrupted. Please try again.", true);
            } catch (ExecutionException exception) {
                final Throwable cause = exception.getCause();
                String reason = cause.getMessage();
                if (reason == null) {
                    reason = cause.getClass().getSimpleName();
                }
                showMessage("Sync failed unexpectedly: " + reason, true);
            } finally {
                syncButton.setEnabled(true);
                onSyncFinished.run();
            }
        }
    }
}
