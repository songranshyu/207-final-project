package interface_adapter.itemize_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import use_case.itemize_transaction.ItemizeInputBoundary;
import use_case.itemize_transaction.ItemizeInputData;

class ItemizeControllerTest {

    @Test
    void passesTheInputToTheInteractor() {
        final CapturingBoundary boundary = new CapturingBoundary();
        final ItemizeController controller = new ItemizeController(boundary);

        controller.execute("demo-1", List.of("Milk"), List.of(350L));

        assertNotNull(boundary.received);
        assertEquals("demo-1", boundary.received.getTransactionId());
        assertEquals(List.of("Milk"), boundary.received.getNames());
        assertEquals(List.of(350L), boundary.received.getPrices());
    }

    @Test
    void loadPassesTheIdToTheInteractor() {
        final CapturingBoundary boundary = new CapturingBoundary();
        final ItemizeController controller = new ItemizeController(boundary);

        controller.load("demo-1");

        assertEquals("demo-1", boundary.loadedId);
    }

    private static class CapturingBoundary implements ItemizeInputBoundary {
        private ItemizeInputData received;
        private String loadedId;

        @Override
        public void execute(ItemizeInputData itemizeInputData) {
            received = itemizeInputData;
        }

        @Override
        public void load(String transactionId) {
            loadedId = transactionId;
        }
    }
}