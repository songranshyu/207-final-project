package entity;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the Transaction entity.
 */
class TransactionTest {

    private static final LocalDate DATE =
            LocalDate.now().minusDays(2);

    private Transaction createManualTransaction() {
        return new Transaction(
                "tx001",
                DATE,
                "Superstore",
                new Money(12000, "CAD"));
    }

    private Transaction createBankTransaction() {
        return new Transaction(
                "bank001",
                Transaction.Source.BANK,
                "plaid001",
                DATE,
                "Coffee Shop",
                new Money(1500, "CAD"));
    }

    @Test
    void testManualTransactionConstructor() {
        Transaction transaction = createManualTransaction();

        assertEquals("tx001", transaction.getId());
        assertEquals(Transaction.Source.MANUAL,
                transaction.getSource());
        assertNull(transaction.getPlaidTransactionId());
        assertEquals(DATE, transaction.getDate());
        assertEquals("Superstore", transaction.getStoreName());
        assertEquals(new Money(12000, "CAD"),
                transaction.getTotal());
        assertEquals("", transaction.getDescription());
        assertTrue(transaction.getTags().isEmpty());
    }

    @Test
    void testBankTransactionConstructor() {
        Transaction transaction = createBankTransaction();

        assertEquals(Transaction.Source.BANK,
                transaction.getSource());
        assertEquals("plaid001",
                transaction.getPlaidTransactionId());
    }

    @Test
    void testTrimmedFields() {
        Transaction transaction = new Transaction(
                "  tx002  ",
                DATE,
                "  Walmart  ",
                new Money(1000, "CAD"));

        assertEquals("tx002", transaction.getId());
        assertEquals("Walmart", transaction.getStoreName());
    }

    @Test
    void testInvalidTransactionId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "", DATE, "Store",
                        new Money(100, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "   ", DATE, "Store",
                        new Money(100, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        null, DATE, "Store",
                        new Money(100, "CAD")));
    }

    @Test
    void testInvalidSource() {
        assertThrows(NullPointerException.class,
                () -> new Transaction(
                        "tx001", null, null, DATE,
                        "Store", new Money(100, "CAD")));
    }

    @Test
    void testInvalidPlaidId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "bank001", Transaction.Source.BANK,
                        "", DATE, "Store",
                        new Money(100, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "bank001", Transaction.Source.BANK,
                        null, DATE, "Store",
                        new Money(100, "CAD")));
    }

    @Test
    void testManualTransactionIgnoresPlaidId() {
        Transaction transaction = new Transaction(
                "tx001",
                Transaction.Source.MANUAL,
                "unused-id",
                DATE,
                "Store",
                new Money(100, "CAD"));

        assertNull(transaction.getPlaidTransactionId());
    }

    @Test
    void testInvalidDate() {
        assertThrows(NullPointerException.class,
                () -> new Transaction(
                        "tx001", null, "Store",
                        new Money(100, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "tx001",
                        LocalDate.now().plusDays(1),
                        "Store",
                        new Money(100, "CAD")));
    }

    @Test
    void testInvalidStoreName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "tx001", DATE, "",
                        new Money(100, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "tx001", DATE, null,
                        new Money(100, "CAD")));
    }

    @Test
    void testInvalidManualAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "tx001", DATE, "Store",
                        new Money(0, "CAD")));

        assertThrows(IllegalArgumentException.class,
                () -> new Transaction(
                        "tx001", DATE, "Store",
                        new Money(-100, "CAD")));
    }

    @Test
    void testNullTotal() {
        assertThrows(NullPointerException.class,
                () -> new Transaction(
                        "tx001", DATE, "Store", null));
    }

    @Test
    void testBankRefundAllowed() {
        Transaction transaction = new Transaction(
                "bank001", Transaction.Source.BANK,
                "plaid001", DATE, "Store",
                new Money(-500, "CAD"));

        assertEquals(-500,
                transaction.getTotal().getCents());
    }

    @Test
    void testDescription() {
        Transaction transaction = createManualTransaction();

        transaction.setDescription("Weekly shopping");
        assertEquals("Weekly shopping",
                transaction.getDescription());

        transaction.setDescription(null);
        assertEquals("", transaction.getDescription());
    }

    @Test
    void testDescriptionLengthLimit() {
        Transaction transaction = createManualTransaction();

        transaction.setDescription("a".repeat(200));
        assertEquals(200,
                transaction.getDescription().length());

        assertThrows(IllegalArgumentException.class,
                () -> transaction.setDescription(
                        "a".repeat(201)));

        assertEquals(200,
                transaction.getDescription().length());
    }

    @Test
    void testAddAndRemoveTags() {
        Transaction transaction = createManualTransaction();

        assertTrue(transaction.addTag(new Tag("Groceries")));
        assertFalse(transaction.addTag(new Tag("groceries ")));
        assertTrue(transaction.addTag(new Tag("Shopping")));

        assertEquals(2, transaction.getTags().size());

        assertTrue(transaction.removeTag(new Tag("GROCERIES")));
        assertFalse(transaction.removeTag(new Tag("Unknown")));

        assertEquals(Set.of(new Tag("Shopping")),
                transaction.getTags());
    }

    @Test
    void testNullTagsRejected() {
        Transaction transaction = createManualTransaction();

        assertThrows(NullPointerException.class,
                () -> transaction.addTag(null));

        assertThrows(NullPointerException.class,
                () -> transaction.removeTag(null));
    }

    @Test
    void testTagsCannotBeModifiedExternally() {
        Transaction transaction = createManualTransaction();
        transaction.addTag(new Tag("Food"));

        Set<Tag> tags = transaction.getTags();

        assertThrows(UnsupportedOperationException.class,
                () -> tags.add(new Tag("Shopping")));

        transaction.addTag(new Tag("Travel"));

        assertEquals(1, tags.size());
        assertEquals(2, transaction.getTags().size());
    }

    @Test
    void testUpdateBankDetails() {
        Transaction transaction = createBankTransaction();

        transaction.setDescription("Coffee with friends");
        transaction.addTag(new Tag("Food"));

        LocalDate newDate = LocalDate.now().minusDays(1);
        Money newTotal = new Money(2000, "CAD");

        transaction.updateBankDetails(
                newDate, "New Coffee Shop", newTotal);

        assertEquals(newDate, transaction.getDate());
        assertEquals("New Coffee Shop",
                transaction.getStoreName());
        assertEquals(newTotal, transaction.getTotal());

        // User-added information must be preserved.
        assertEquals("Coffee with friends",
                transaction.getDescription());
        assertTrue(transaction.getTags()
                .contains(new Tag("Food")));
    }

    @Test
    void testManualTransactionCannotSync() {
        Transaction transaction = createManualTransaction();

        assertThrows(IllegalStateException.class,
                () -> transaction.updateBankDetails(
                        DATE, "New Store",
                        new Money(200, "CAD")));
    }

    @Test
    void testInvalidBankUpdate() {
        Transaction transaction = createBankTransaction();
        Money amount = new Money(200, "CAD");

        assertThrows(NullPointerException.class,
                () -> transaction.updateBankDetails(
                        null, "Store", amount));

        assertThrows(IllegalArgumentException.class,
                () -> transaction.updateBankDetails(
                        LocalDate.now().plusDays(1),
                        "Store", amount));

        assertThrows(IllegalArgumentException.class,
                () -> transaction.updateBankDetails(
                        DATE, "", amount));

        assertThrows(IllegalArgumentException.class,
                () -> transaction.updateBankDetails(
                        DATE, null, amount));

        assertThrows(NullPointerException.class,
                () -> transaction.updateBankDetails(
                        DATE, "Store", null));

        // Invalid updates must leave the original data unchanged.
        assertEquals(DATE, transaction.getDate());
        assertEquals("Coffee Shop",
                transaction.getStoreName());
        assertEquals(new Money(1500, "CAD"),
                transaction.getTotal());
    }

    @Test
    void testEquals() {
        Transaction first = createManualTransaction();
        Transaction sameId = new Transaction(
                "tx001", DATE, "Another Store",
                new Money(3000, "CAD"));

        Transaction different = new Transaction(
                "tx999", DATE, "Store",
                new Money(100, "CAD"));

        assertEquals(first, first);
        assertEquals(first, sameId);
        assertNotEquals(first, different);
        assertNotEquals(first, null);
        assertNotEquals(first, "tx001");
    }

    @Test
    void testHashCode() {
        Transaction first = createManualTransaction();
        Transaction sameId = new Transaction(
                "tx001", DATE, "Walmart",
                new Money(500, "CAD"));

        assertEquals(first.hashCode(), sameId.hashCode());
    }
}
