package use_case.sync_transactions;

/**
 * How a sync request gets into the use case. The controller calls it when the user presses Sync; the interactor
 * implements it.
 *
 * <p>There is no input data: pressing Sync involves nothing typed (like logout in the course's ca-login example).
 */
public interface SyncTransactionsInputBoundary {

    /**
     * Imports what changed at the bank since the last sync, connecting the bank first if none is connected yet.
     * The result goes to the output boundary.
     */
    void execute();
}
