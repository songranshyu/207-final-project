package use_case.sync_transactions;

/**
 * How the sync result gets out of the use case. The interactor calls it; the presenter implements it.
 */
public interface SyncTransactionsOutputBoundary {

    /**
     * Called after a sync completed: every change was saved and the cursor moved forward.
     *
     * @param syncTransactionsOutputData how many transactions were imported, updated and removed
     */
    void prepareSuccessView(SyncTransactionsOutputData syncTransactionsOutputData);

    /**
     * Called when the sync failed (bank unreachable, bad keys, or the bank still preparing its data). Nothing was
     * saved and the cursor was kept, so the next sync tries the same changes again.
     *
     * @param errorMessage what went wrong, in words the user can read
     */
    void prepareFailView(String errorMessage);
}
