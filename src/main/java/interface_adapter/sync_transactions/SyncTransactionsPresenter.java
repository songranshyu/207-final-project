package interface_adapter.sync_transactions;

import use_case.sync_transactions.SyncTransactionsOutputBoundary;
import use_case.sync_transactions.SyncTransactionsOutputData;

/**
 * Turns the result of a sync into the message the user sees, and puts it in the view model.
 *
 * <p>The interactor only reports counts; how they are worded ("Imported 3 transactions, updated 1") is decided
 * here, so the wording can change without touching the use case.
 */
public final class SyncTransactionsPresenter implements SyncTransactionsOutputBoundary {
    private static final String NOTHING_NEW_MESSAGE = "No new transactions";
    private static final String FAILURE_PREFIX = "Sync failed: ";

    private final SyncTransactionsViewModel viewModel;

    /**
     * Creates the presenter; AppBuilder passes in the view model the Sync view listens to.
     *
     * @param viewModel where to put the message for the view
     */
    public SyncTransactionsPresenter(SyncTransactionsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SyncTransactionsOutputData outputData) {
        viewModel.setState(new SyncTransactionsState(successMessage(outputData), false));
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new SyncTransactionsState(FAILURE_PREFIX + errorMessage, true));
    }

    /**
     * Words the counts as one line, for example "Imported 1 transaction" or
     * "Imported 3 transactions, updated 1, removed 2". Updated and removed are left out when they are 0.
     *
     * @param outputData how many transactions were imported, updated and removed
     * @return the message to show, or "No new transactions" if nothing changed
     */
    private static String successMessage(SyncTransactionsOutputData outputData) {
        final int imported = outputData.importedCount();
        final int updated = outputData.updatedCount();
        final int removed = outputData.removedCount();
        if (imported == 0 && updated == 0 && removed == 0) {
            return NOTHING_NEW_MESSAGE;
        }

        final StringBuilder message = new StringBuilder("Imported " + imported + " transaction");
        if (imported != 1) {
            message.append('s');
        }
        if (updated > 0) {
            message.append(", updated ").append(updated);
        }
        if (removed > 0) {
            message.append(", removed ").append(removed);
        }
        return message.toString();
    }
}
