package interface_adapter.sync_transactions;

import use_case.sync_transactions.SyncTransactionsInputBoundary;

/**
 * Turns the user pressing Sync into a call to the sync use case.
 *
 * <p>Sync needs no input from the user, so there is no input data to build: the controller just starts the use
 * case. The result does not come back here; the interactor sends it to the presenter, which updates the view model.
 */
public final class SyncTransactionsController {
    private final SyncTransactionsInputBoundary inputBoundary;

    /**
     * Creates the controller; AppBuilder passes in the interactor.
     *
     * @param inputBoundary the sync use case to start
     */
    public SyncTransactionsController(SyncTransactionsInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    /**
     * Runs one sync with the bank.
     *
     * <p>This waits for the bank to answer, which can take several seconds, so the view should call it from a
     * background thread (for example a {@code SwingWorker}), not from the button's click handler directly.
     * Otherwise the whole window freezes until the sync finishes.
     */
    public void execute() {
        inputBoundary.execute();
    }
}
