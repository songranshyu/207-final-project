package interface_adapter.sync_transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.sync_transactions.SyncTransactionsOutputData;

/**
 * Tests the messages the presenter puts in the view model after a sync.
 */
class SyncTransactionsPresenterTest {

    private SyncTransactionsViewModel viewModel;
    private SyncTransactionsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new SyncTransactionsViewModel();
        presenter = new SyncTransactionsPresenter(viewModel);
    }

    @Test
    void nothingChangedSaysNoNewTransactions() {
        presenter.prepareSuccessView(new SyncTransactionsOutputData(0, 0, 0));

        assertEquals("No new transactions", viewModel.getState().getStatusMessage());
        assertFalse(viewModel.getState().isError());
    }

    @Test
    void oneImportUsesTheSingular() {
        presenter.prepareSuccessView(new SyncTransactionsOutputData(1, 0, 0));

        assertEquals("Imported 1 transaction", viewModel.getState().getStatusMessage());
    }

    @Test
    void severalImportsUseThePlural() {
        presenter.prepareSuccessView(new SyncTransactionsOutputData(3, 0, 0));

        assertEquals("Imported 3 transactions", viewModel.getState().getStatusMessage());
        assertFalse(viewModel.getState().isError());
    }

    @Test
    void updatedAndRemovedAreAddedWhenNotZero() {
        presenter.prepareSuccessView(new SyncTransactionsOutputData(2, 1, 4));

        assertEquals("Imported 2 transactions, updated 1, removed 4", viewModel.getState().getStatusMessage());
    }

    @Test
    void onlyUpdatesStillReportZeroImported() {
        presenter.prepareSuccessView(new SyncTransactionsOutputData(0, 1, 0));

        assertEquals("Imported 0 transactions, updated 1", viewModel.getState().getStatusMessage());
    }

    @Test
    void failureIsShownAsAnErrorWithTheReason() {
        presenter.prepareFailView("Plaid can't be reached");

        assertEquals("Sync failed: Plaid can't be reached", viewModel.getState().getStatusMessage());
        assertTrue(viewModel.getState().isError());
    }

    @Test
    void successAfterAFailureClearsTheError() {
        presenter.prepareFailView("Plaid can't be reached");
        presenter.prepareSuccessView(new SyncTransactionsOutputData(1, 0, 0));

        assertFalse(viewModel.getState().isError());
    }
}
