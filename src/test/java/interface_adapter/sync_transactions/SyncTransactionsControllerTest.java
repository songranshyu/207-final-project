package interface_adapter.sync_transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import use_case.sync_transactions.SyncTransactionsInputBoundary;

/**
 * Tests that the controller starts the sync use case.
 */
class SyncTransactionsControllerTest {

    @Test
    void executeRunsTheUseCaseOnce() {
        final FakeInputBoundary useCase = new FakeInputBoundary();
        final SyncTransactionsController controller = new SyncTransactionsController(useCase);

        controller.execute();

        assertEquals(1, useCase.timesRun);
    }

    /**
     * Stands in for the interactor and counts how many times it was started.
     */
    private static final class FakeInputBoundary implements SyncTransactionsInputBoundary {
        private int timesRun;

        @Override
        public void execute() {
            timesRun++;
        }
    }
}
