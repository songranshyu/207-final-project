package interface_adapter.sync_transactions;

/**
 * What the Sync view shows: the message from the last sync, and whether it was an error.
 *
 * <p>A state never changes once created. To show something new, the presenter makes a new state and gives it to
 * the view model.
 */
public final class SyncTransactionsState {
    private final String statusMessage;
    private final boolean error;

    /**
     * Creates the state shown before the first sync: no message, no error.
     */
    public SyncTransactionsState() {
        this("", false);
    }

    /**
     * Creates a state with the given message.
     *
     * @param statusMessage the message to show, for example "Imported 3 transactions"
     * @param error         true if the sync failed, so the view can show the message as an error (for example in red)
     */
    public SyncTransactionsState(String statusMessage, boolean error) {
        this.statusMessage = statusMessage;
        this.error = error;
    }

    /**
     * Returns the message to show.
     *
     * @return the message from the last sync, or "" before the first sync
     */
    public String getStatusMessage() {
        return statusMessage;
    }

    /**
     * Returns whether the last sync failed.
     *
     * @return true if the message describes a failure
     */
    public boolean isError() {
        return error;
    }
}
