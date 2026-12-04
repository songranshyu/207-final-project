package use_case.itemize_transaction;

import java.time.LocalDate;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Money;
import entity.Transaction;

import static org.junit.jupiter.api.Assertions.*;

public class ItemizeInteractorTest {
    private DemoDataAccess dataAccess;
    private DemoPresenter presenter;
    private ItemizeInteractor interactor;

    private static class DemoDataAccess implements ItemizeDataAccessInterface {
        private final Map<String, Transaction> transactions = new HashMap<>();
        private int saveCount;

        @Override
        public Transaction get(String id) {
            return transactions.get(id);
        }

        @Override
        public void save(Transaction transaction) {
            saveCount++;
            transactions.put(transaction.getId(), transaction);
        }
    }

    private static class DemoPresenter implements ItemizeOutputBoundary {
        private ItemizeOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(ItemizeOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        dataAccess = new DemoDataAccess();
        dataAccess.transactions.put("demo-1", new Transaction("demo-1", LocalDate.now(), "Demo Store",
                new Money(2500, "CAD")));
        presenter = new DemoPresenter();
        interactor = new ItemizeInteractor(dataAccess, presenter);
    }

    private void run(String id, List<String> names, List<Long> prices) {
        interactor.execute(new ItemizeInputData(id, names, prices));
    }

    private void assertFailed(String expectedMessage) {
        assertEquals(expectedMessage, presenter.error);
        assertNull(presenter.success);
        assertEquals(0, dataAccess.saveCount);
    }

    @Test
    void itemizedOneItem() {
        run("demo-1", List.of("Milk"), List.of(500L));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("demo-1", presenter.success.getTransactionId());
        assertEquals(500, presenter.success.getItemizedTotal().getCents());
        assertEquals(2000, presenter.success.getRemaining().getCents());
        assertEquals(1, dataAccess.saveCount);
        assertEquals(1, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void itemizesSeveralItems() {
        run("demo-1", List.of("A", "B"), List.of(100L, 200L));

        assertEquals(300, presenter.success.getItemizedTotal().getCents());
        assertEquals(2200, presenter.success.getRemaining().getCents());
        assertEquals(2, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void AddsToExistingItems() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of("B"), List.of(300L));

        assertEquals(800, presenter.success.getItemizedTotal().getCents());
        assertEquals(1700, presenter.success.getRemaining().getCents());
        assertEquals(2, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void itemsMatchTheTotal() {
        run("demo-1", List.of("Everything"), List.of(2500L));

        assertEquals(0, presenter.success.getRemaining().getCents());
    }

    @Test
    void trimsTransactionId() {
        run("  demo-1  ", List.of("Milk"), List.of(500L));

        assertNotNull(presenter.success);
    }

    @Test
    void nullInput() {
        interactor.execute(null);
        assertFailed("Transaction input can not be empty");
    }

    @Test
    void nullId() {
        run(null, List.of("Milk"), List.of(500L));
        // Update to match ItemizeInteractor's exact message, e.g. "Transaction ID cannot be empty"
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void blankId() {
        run("   ", List.of("Milk"), List.of(500L));
        // Update to match ItemizeInteractor's exact message, e.g. "Transaction ID cannot be empty"
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void nullLists() {
        run("demo-1", null, List.of(500L));
        // Update to match ItemizeInteractor's exact message
        assertFailed("Names and prices is empty or not match in length");
    }

    @Test
    void listSizesDiffer() {
        run("demo-1", List.of("A", "B"), List.of(500L));
        // Update to match ItemizeInteractor's exact message
        assertFailed("Names and prices is empty or not match in length");
    }

    @Test
    void transactionDoesNotExist() {
        run("ghost", List.of("Milk"), List.of(500L));
        assertFailed("Transaction with ID ghost does not exist");
    }

    @Test
    void blankItemName() {
        run("demo-1", List.of("  "), List.of(500L));
        // Update to match ItemizeInteractor's exact message
        assertFailed("Each line item must have a valid name and price");
    }

    @Test
    void nullPrice() {
        run("demo-1", List.of("Milk"), Collections.singletonList(null));
        assertFailed("Each line item must have a valid name and price");
    }

    @Test
    void negativePrice() {
        run("demo-1", List.of("Milk"), List.of(-100L));
        assertFailed("Price cannot be negative");
    }

    @Test
    void oneItemInTheBatchIsInvalid() {
        run("demo-1", Arrays.asList("Good", ""), List.of(100L, 200L));

        assertFailed("Each line item must have a valid name and price");
        assertTrue(dataAccess.transactions.get("demo-1").getLineItems().isEmpty());
    }

    @Test
    void itemsExceedTheTransactionTotal() {
        run("demo-1", List.of("TV"), List.of(3000L));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("exceeds"));
        assertEquals(0, dataAccess.saveCount);
    }
}