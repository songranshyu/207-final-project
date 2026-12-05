package use_case.itemize_transaction;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Money;
import entity.Transaction;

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
        dataAccess.transactions.put("demo-1",
                new Transaction("demo-1", LocalDate.now(), "Demo Store", new Money(2500, "CAD")));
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
    void itemizesOneItem() {
        run("demo-1", List.of("Milk"), List.of(500L));

        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals("demo-1", presenter.success.getTransactionId());
        assertEquals(500, presenter.success.getItemizedTotal().getCents());
        assertEquals(2000, presenter.success.getRemaining().getCents());
        assertEquals(1, presenter.success.getItems().size());
        assertEquals("Milk", presenter.success.getItems().get(0).name());
        assertEquals(1, dataAccess.saveCount);
        assertEquals(1, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void itemizesSeveralItemsInOneCall() {
        run("demo-1", List.of("A", "B"), List.of(100L, 200L));

        assertEquals(300, presenter.success.getItemizedTotal().getCents());
        assertEquals(2200, presenter.success.getRemaining().getCents());
        assertEquals(2, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void sendingTheFullListAddsAnItem() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of("A", "B"), List.of(500L, 300L));

        assertEquals(800, presenter.success.getItemizedTotal().getCents());
        assertEquals(1700, presenter.success.getRemaining().getCents());
        assertEquals(2, dataAccess.transactions.get("demo-1").getLineItems().size());
    }

    @Test
    void eachCallReplacesTheSavedItems() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of("B"), List.of(300L));

        assertEquals(300, presenter.success.getItemizedTotal().getCents());
        assertEquals(1, dataAccess.transactions.get("demo-1").getLineItems().size());
        assertEquals("B", dataAccess.transactions.get("demo-1").getLineItems().get(0).getName());
    }

    @Test
    void editingAnItemChangesItsPrice() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of("A"), List.of(700L));

        assertEquals(700, presenter.success.getItemizedTotal().getCents());
        assertEquals(1800, presenter.success.getRemaining().getCents());
    }

    @Test
    void removingEveryItemClearsTheTotals() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of(), List.of());

        assertEquals(0, presenter.success.getItemizedTotal().getCents());
        assertEquals(2500, presenter.success.getRemaining().getCents());
        assertTrue(presenter.success.getItems().isEmpty());
        assertTrue(dataAccess.transactions.get("demo-1").getLineItems().isEmpty());
    }

    @Test
    void allowsItemsThatExactlyMatchTheTotal() {
        run("demo-1", List.of("Everything"), List.of(2500L));

        assertEquals(0, presenter.success.getRemaining().getCents());
    }

    @Test
    void trimsTheTransactionId() {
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
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void blankId() {
        run("   ", List.of("Milk"), List.of(500L));
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void nullLists() {
        run("demo-1", null, List.of(500L));
        assertFailed("Names and prices can not be empty and need to match in length");
    }

    @Test
    void listSizesDiffer() {
        run("demo-1", List.of("A", "B"), List.of(500L));
        assertFailed("Names and prices can not be empty and need to match in length");
    }

    @Test
    void transactionDoesNotExist() {
        run("ghost", List.of("Milk"), List.of(500L));
        assertFailed("Transaction with ID ghost does not exist");
    }

    @Test
    void blankItemName() {
        run("demo-1", List.of("  "), List.of(500L));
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
    void oneItemInTheListIsInvalid() {
        run("demo-1", Arrays.asList("Good", ""), List.of(100L, 200L));

        assertFailed("Each line item must have a valid name and price");
        assertTrue(dataAccess.transactions.get("demo-1").getLineItems().isEmpty());
    }

    @Test
    void failsWhenItemsExceedTheTransactionTotal() {
        run("demo-1", List.of("TV"), List.of(3000L));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("exceed"));
        assertTrue(presenter.error.contains("$5.00"));
        assertEquals(0, dataAccess.saveCount);
    }

    @Test
    void failedUpdateKeepsTheOldItems() {
        run("demo-1", List.of("A"), List.of(500L));
        run("demo-1", List.of("A"), List.of(9000L));

        assertNotNull(presenter.error);
        assertEquals(1, dataAccess.saveCount);
        assertEquals(500, dataAccess.transactions.get("demo-1").getLineItems().get(0).getPrice().getCents());
    }

    @Test
    void loadShowsSavedItemsWithoutSaving() {
        run("demo-1", List.of("A"), List.of(500L));
        interactor.load("demo-1");

        assertEquals(500, presenter.success.getItemizedTotal().getCents());
        assertEquals(2000, presenter.success.getRemaining().getCents());
        assertEquals(1, presenter.success.getItems().size());
        assertEquals(1, dataAccess.saveCount);
    }

    @Test
    void loadWithNoItemsStartsFromTheFullTotal() {
        interactor.load("demo-1");

        assertEquals(0, presenter.success.getItemizedTotal().getCents());
        assertEquals(2500, presenter.success.getRemaining().getCents());
        assertTrue(presenter.success.getItems().isEmpty());
        assertEquals(0, dataAccess.saveCount);
    }

    @Test
    void loadFailsOnNullId() {
        interactor.load(null);
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void loadFailsOnBlankId() {
        interactor.load("  ");
        assertFailed("Transaction ID cannot be empty");
    }

    @Test
    void loadFailsWhenTransactionDoesNotExist() {
        interactor.load("ghost");
        assertFailed("Transaction with ID ghost does not exist");
    }
}