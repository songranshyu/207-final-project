package use_case.tag_transaction;

import entity.Money;
import entity.Tag;
import entity.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TagTransactionInteractor.
 */
class TagTransactionInteractorTest {
    private FakeRepository repository;
    private FakePresenter presenter;
    private TagTransactionInteractor interactor;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        repository = new FakeRepository();
        presenter = new FakePresenter();
        interactor = new TagTransactionInteractor(repository, presenter);
        transaction = new Transaction("tx001", LocalDate.now().minusDays(1),
                "Walmart", new Money(12550, "CAD"));
        repository.save(transaction);
        repository.saveCount = 0;
    }

    @Test
    void testSaveTagsAndDescription() {
        TagTransactionInputData input = new TagTransactionInputData(
                "tx001", List.of("Groceries", "Shopping"), "Weekly shopping");
        interactor.execute(input);
        assertEquals("Weekly shopping", transaction.getDescription());
        assertEquals(2, transaction.getTags().size());
        assertTrue(transaction.getTags().contains(new Tag("Groceries")));
        assertEquals(1, repository.saveCount);
        assertNotNull(presenter.success);
        assertNull(presenter.error);
        assertEquals("tx001", presenter.success.transactionId());
        assertEquals(List.of("Groceries", "Shopping"), presenter.success.tagNames());
        assertEquals("Weekly shopping", presenter.success.description());
    }

    @Test
    void testDuplicateTags() {
        TagTransactionInputData input = new TagTransactionInputData(
                "tx001", List.of("Groceries", "groceries ", "GROCERIES"), "Shopping");
        interactor.execute(input);
        assertEquals(1, transaction.getTags().size());
        assertEquals(1, repository.saveCount);
        assertEquals(List.of("Groceries"), presenter.success.tagNames());
    }

    @Test
    void testReuseExistingTag() {
        Transaction other = new Transaction("tx002", LocalDate.now().minusDays(2),
                "Superstore", new Money(2000, "CAD"));
        other.addTag(new Tag("Groceries"));
        repository.save(other);
        repository.saveCount = 0;
        interactor.execute(new TagTransactionInputData("tx001", List.of("groceries "), "Food"));
        assertEquals("Groceries", transaction.getTags().iterator().next().getName());
        assertEquals(List.of("Groceries"), presenter.success.tagNames());
        assertEquals("Food", presenter.success.description());
    }

    @Test
    void testRemoveTag() {
        transaction.addTag(new Tag("Shopping"));
        interactor.execute(new TagTransactionInputData("tx001", List.of(), "No tags"));
        assertTrue(transaction.getTags().isEmpty());
        assertEquals("No tags", transaction.getDescription());
        assertEquals(List.of(), presenter.success.tagNames());
    }

    @Test
    void testEmptyTagRejected() {
        transaction.setDescription("Original");
        interactor.execute(new TagTransactionInputData("tx001", List.of("Groceries", " "), "Changed"));
        assertNotNull(presenter.error);
        assertNull(presenter.success);
        assertEquals("Original", transaction.getDescription());
        assertEquals(0, repository.saveCount);
    }

    @Test
    void testDescriptionTooLong() {
        interactor.execute(new TagTransactionInputData("tx001", List.of("Food"), "a".repeat(201)));
        assertNotNull(presenter.error);
        assertEquals(0, repository.saveCount);
        assertTrue(transaction.getTags().isEmpty());
    }

    @Test
    void testDescriptionExactly200Characters() {
        interactor.execute(new TagTransactionInputData("tx001", List.of("Food"), "a".repeat(200)));
        assertNull(presenter.error);
        assertNotNull(presenter.success);
        assertEquals(200, transaction.getDescription().length());
    }

    @Test
    void testTransactionNotFound() {
        interactor.execute(new TagTransactionInputData("unknown", List.of("Food"), "Test"));
        assertEquals("Transaction not found", presenter.error);
        assertEquals(0, repository.saveCount);
    }

    @Test
    void testInvalidTransactionId() {
        interactor.execute(new TagTransactionInputData(" ", List.of("Food"), "Test"));
        assertEquals("Invalid transaction ID", presenter.error);
        assertEquals(0, repository.saveCount);
    }

    @Test
    void testNullDescription() {
        transaction.setDescription("Old description");
        interactor.execute(new TagTransactionInputData("tx001", List.of(), null));
        assertEquals("", transaction.getDescription());
        assertNotNull(presenter.success);
        assertEquals("", presenter.success.description());
    }

    @Test
    void testSaveFailureRestoresTransactionAndReportsFailure() {
        transaction.setDescription("Original description");
        transaction.addTag(new Tag("Original"));
        repository.failOnSave = true;

        interactor.execute(new TagTransactionInputData("tx001", List.of("Travel"), "Changed description"));

        assertEquals("Unable to save transaction changes", presenter.error);
        assertNull(presenter.success);
        assertEquals("Original description", transaction.getDescription());
        assertEquals(1, transaction.getTags().size());
        assertTrue(transaction.getTags().contains(new Tag("Original")));
        assertEquals(0, repository.saveCount);
    }

    private static class FakeRepository implements TagTransactionDataAccessInterface {
        private final Map<String, Transaction> transactions = new LinkedHashMap<>();
        private int saveCount;
        private boolean failOnSave;

        @Override
        public Transaction get(String id) {
            return transactions.get(id);
        }

        @Override
        public void save(Transaction value) {
            if (failOnSave) {
                throw new IllegalStateException("Simulated persistence failure");
            }
            transactions.put(value.getId(), value);
            saveCount++;
        }

        @Override
        public List<Transaction> findAll() {
            return List.copyOf(transactions.values());
        }
    }

    private static class FakePresenter implements TagTransactionOutputBoundary {
        private TagTransactionOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(TagTransactionOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
