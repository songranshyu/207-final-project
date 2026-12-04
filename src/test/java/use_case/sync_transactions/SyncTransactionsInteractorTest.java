package use_case.sync_transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.BankConnection;
import entity.Money;
import entity.Tag;
import entity.Transaction;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the Import bank transactions use case (CLAUDE.md section 8.1), using a fake bank, an in-memory store
 * and a fake presenter: no network, files or Swing.
 */
class SyncTransactionsInteractorTest {

    private static final String ACCESS_TOKEN = "access-sandbox-test";
    private static final LocalDate DAY = LocalDate.now().minusDays(3);
    private static final String STORE = "Superstore";

    private FakeBankGateway gateway;
    private InMemorySyncDataAccess dataAccess;
    private FakePresenter presenter;
    private SyncTransactionsInteractor interactor;

    @BeforeEach
    void setUp() {
        gateway = new FakeBankGateway();
        dataAccess = new InMemorySyncDataAccess();
        presenter = new FakePresenter();
        interactor = new SyncTransactionsInteractor(gateway, dataAccess, presenter);
    }

    // ---------- First sync and later syncs ----------

    @Test
    void firstSyncConnectsTheBankAndImportsPostedTransactions() {
        gateway.result = new BankSyncResult(
                List.of(posted("p1", 1234, "FOOD_AND_DRINK"), posted("p2", 899, "TRANSPORTATION")),
                List.of(), List.of(), "cursor-1");

        interactor.execute();

        assertEquals(1, gateway.connectCalls);
        assertEquals(ACCESS_TOKEN, gateway.lastAccessToken);
        assertNull(gateway.lastCursor, "the first sync asks for the whole history");
        assertEquals(new SyncTransactionsOutputData(2, 0, 0), presenter.successData);
        assertNull(presenter.failMessage);
        assertEquals(2, dataAccess.transactionCount());
        assertEquals("cursor-1", dataAccess.savedCursor());
    }

    @Test
    void importedTransactionGetsTheBankDetailsAndAStartingTag() {
        gateway.result = addedOnly(posted("p1", 1234, "FOOD_AND_DRINK"));

        interactor.execute();

        final Transaction imported = dataAccess.findByPlaidTransactionId("p1");
        assertNotNull(imported);
        assertEquals(Transaction.Source.BANK, imported.getSource());
        assertNotEquals("p1", imported.getId(), "our own id is separate from the bank's id");
        assertEquals(DAY, imported.getDate());
        assertEquals(STORE, imported.getStoreName());
        assertEquals(new Money(1234, "CAD"), imported.getTotal());
        assertEquals(Set.of(new Tag("FOOD_AND_DRINK")), imported.getTags());
    }

    @Test
    void laterSyncReusesTheSavedConnectionAndCursor() {
        dataAccess.saveBankConnection(connectionWithCursor("cursor-1"));
        gateway.result = new BankSyncResult(List.of(), List.of(), List.of(), "cursor-2");

        interactor.execute();

        assertEquals(0, gateway.connectCalls, "an already connected bank is not connected again");
        assertEquals(ACCESS_TOKEN, gateway.lastAccessToken);
        assertEquals("cursor-1", gateway.lastCursor);
        assertEquals("cursor-2", dataAccess.savedCursor());
    }

    @Test
    void nothingNewReportsZeroChanges() {
        dataAccess.saveBankConnection(connectionWithCursor("cursor-1"));
        gateway.result = new BankSyncResult(List.of(), List.of(), List.of(), "cursor-1");

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(0, 0, 0), presenter.successData);
        assertEquals(0, dataAccess.transactionCount());
    }

    // ---------- Which new transactions are imported ----------

    @Test
    void pendingTransactionIsSkipped() {
        gateway.result = addedOnly(pending("p3", 999));

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(0, 0, 0), presenter.successData);
        assertNull(dataAccess.findByPlaidTransactionId("p3"));
    }

    @Test
    void duplicateIsNotImportedAgain() {
        final Transaction alreadySaved = savedTransaction("our-1", "p1", 1234);
        dataAccess.save(alreadySaved);
        gateway.result = addedOnly(posted("p1", 1234, "FOOD_AND_DRINK"), posted("p2", 500, "FOOD_AND_DRINK"));

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(1, 0, 0), presenter.successData);
        assertEquals(2, dataAccess.transactionCount());
        assertEquals("our-1", dataAccess.findByPlaidTransactionId("p1").getId(), "the saved one is kept");
    }

    @Test
    void moneyComingInIsStoredWithANegativeAmount() {
        gateway.result = addedOnly(posted("p1", -500, "TRANSFER_IN"));

        interactor.execute();

        assertEquals(new Money(-500, "CAD"), dataAccess.findByPlaidTransactionId("p1").getTotal());
    }

    @Test
    void transactionWithoutCategoryGetsNoStartingTag() {
        gateway.result = addedOnly(posted("p1", 1234, null));

        interactor.execute();

        assertTrue(dataAccess.findByPlaidTransactionId("p1").getTags().isEmpty());
    }

    @Test
    void unknownCategoryCodeIsKeptAsTheStartingTag() {
        gateway.result = addedOnly(posted("p1", 1234, "SOME_NEW_CATEGORY"));

        interactor.execute();

        assertEquals(Set.of(new Tag("SOME_NEW_CATEGORY")), dataAccess.findByPlaidTransactionId("p1").getTags());
    }

    // ---------- Changed and removed transactions ----------

    @Test
    void changedTransactionGetsTheBankDetailsButKeepsTheUsersTagsAndDescription() {
        final Transaction saved = savedTransaction("our-1", "p1", 1234);
        saved.addTag(new Tag("Groceries"));
        saved.setDescription("Weekly shop");
        dataAccess.save(saved);
        final BankTransaction changed =
                new BankTransaction("p1", DAY.minusDays(1), "Superstore #2", 1500, "CAD", "FOOD_AND_DRINK", false);
        gateway.result = new BankSyncResult(List.of(), List.of(changed), List.of(), "cursor-2");

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(0, 1, 0), presenter.successData);
        final Transaction updated = dataAccess.findByPlaidTransactionId("p1");
        assertEquals(DAY.minusDays(1), updated.getDate());
        assertEquals("Superstore #2", updated.getStoreName());
        assertEquals(new Money(1500, "CAD"), updated.getTotal());
        assertEquals(Set.of(new Tag("Groceries")), updated.getTags());
        assertEquals("Weekly shop", updated.getDescription());
    }

    @Test
    void changeToATransactionWeNeverImportedIsIgnored() {
        gateway.result = new BankSyncResult(List.of(), List.of(posted("p9", 100, null)), List.of(), "cursor-2");

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(0, 0, 0), presenter.successData);
        assertNull(dataAccess.findByPlaidTransactionId("p9"));
    }

    @Test
    void removedTransactionIsDeletedAndUnknownIdsAreIgnored() {
        dataAccess.save(savedTransaction("our-1", "p1", 1234));
        gateway.result = new BankSyncResult(List.of(), List.of(), List.of("p1", "p9"), "cursor-2");

        interactor.execute();

        assertEquals(new SyncTransactionsOutputData(0, 0, 1), presenter.successData);
        assertNull(dataAccess.findByPlaidTransactionId("p1"));
        assertEquals(0, dataAccess.transactionCount());
    }

    // ---------- When the bank fails ----------

    @Test
    void bankErrorShowsAMessageAndChangesNothing() {
        dataAccess.saveBankConnection(connectionWithCursor("cursor-1"));
        gateway.fetchError = new BankGatewayException("Couldn't reach Plaid", new RuntimeException("timed out"));

        interactor.execute();

        assertEquals("Couldn't reach Plaid", presenter.failMessage);
        assertNull(presenter.successData);
        assertEquals("cursor-1", dataAccess.savedCursor(), "the cursor is kept");
        assertEquals(0, dataAccess.transactionCount());
    }

    @Test
    void failedConnectShowsAMessageAndSavesNoConnection() {
        gateway.connectError = new BankGatewayException("Plaid error (HTTP 400): INVALID_API_KEYS");

        interactor.execute();

        assertEquals("Plaid error (HTTP 400): INVALID_API_KEYS", presenter.failMessage);
        assertNull(dataAccess.getBankConnection());
        assertEquals(0, gateway.fetchCalls);
    }

    @Test
    void newConnectionIsKeptWhenTheFirstFetchFailsSoTheNextSyncDoesNotConnectAgain() {
        gateway.fetchError = new BankGatewayException("The bank is still preparing its data. Try again in a minute.");

        interactor.execute();

        assertNotNull(presenter.failMessage);
        assertNotNull(dataAccess.getBankConnection());
        assertNull(dataAccess.savedCursor(), "nothing was synced yet");

        gateway.fetchError = null;
        interactor.execute();

        assertEquals(1, gateway.connectCalls);
        assertEquals("cursor-1", dataAccess.savedCursor());
    }

    // ---------- Helpers ----------

    private static BankTransaction posted(String plaidId, long cents, String category) {
        return new BankTransaction(plaidId, DAY, STORE, cents, "CAD", category, false);
    }

    private static BankTransaction pending(String plaidId, long cents) {
        return new BankTransaction(plaidId, DAY, STORE, cents, "CAD", "FOOD_AND_DRINK", true);
    }

    private static BankSyncResult addedOnly(BankTransaction... added) {
        return new BankSyncResult(List.of(added), List.of(), List.of(), "cursor-1");
    }

    private static Transaction savedTransaction(String ourId, String plaidId, long cents) {
        return new Transaction(ourId, Transaction.Source.BANK, plaidId, DAY, STORE, new Money(cents, "CAD"));
    }

    private static BankConnection connectionWithCursor(String cursor) {
        final BankConnection connection = new BankConnection(ACCESS_TOKEN);
        connection.advanceCursor(cursor);
        return connection;
    }

    // ---------- Fakes ----------

    /**
     * A bank that returns whatever the test sets up, or fails when told to.
     */
    private static final class FakeBankGateway implements BankGateway {
        private BankSyncResult result = new BankSyncResult(List.of(), List.of(), List.of(), "cursor-1");
        private BankGatewayException connectError;
        private BankGatewayException fetchError;
        private int connectCalls;
        private int fetchCalls;
        private String lastAccessToken;
        private String lastCursor;

        @Override
        public String connectToBank() throws BankGatewayException {
            connectCalls++;
            if (connectError != null) {
                throw connectError;
            }
            return ACCESS_TOKEN;
        }

        @Override
        public BankSyncResult fetchChanges(String accessToken, String cursor) throws BankGatewayException {
            fetchCalls++;
            lastAccessToken = accessToken;
            lastCursor = cursor;
            if (fetchError != null) {
                throw fetchError;
            }
            return result;
        }
    }

    /**
     * Storage kept in memory. Like a real file, it keeps a copy of the bank connection as it was when saved, so a
     * cursor change only counts once the interactor actually saves it.
     */
    private static final class InMemorySyncDataAccess implements SyncTransactionsDataAccessInterface {
        private final Map<String, Transaction> transactionsByPlaidId = new LinkedHashMap<>();
        private BankConnection savedConnection;

        @Override
        public BankConnection getBankConnection() {
            return copyOf(savedConnection);
        }

        @Override
        public void saveBankConnection(BankConnection bankConnection) {
            savedConnection = copyOf(bankConnection);
        }

        @Override
        public Transaction findByPlaidTransactionId(String plaidTransactionId) {
            return transactionsByPlaidId.get(plaidTransactionId);
        }

        @Override
        public void save(Transaction transaction) {
            transactionsByPlaidId.put(transaction.getPlaidTransactionId(), transaction);
        }

        @Override
        public void deleteByPlaidTransactionId(String plaidTransactionId) {
            transactionsByPlaidId.remove(plaidTransactionId);
        }

        int transactionCount() {
            return transactionsByPlaidId.size();
        }

        String savedCursor() {
            if (savedConnection == null) {
                return null;
            }
            return savedConnection.getCursor();
        }

        private static BankConnection copyOf(BankConnection original) {
            if (original == null) {
                return null;
            }
            final BankConnection copy = new BankConnection(original.getAccessToken());
            if (original.getCursor() != null) {
                copy.advanceCursor(original.getCursor());
            }
            return copy;
        }
    }

    /**
     * Records what the interactor sends to the screen.
     */
    private static final class FakePresenter implements SyncTransactionsOutputBoundary {
        private SyncTransactionsOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(SyncTransactionsOutputData syncTransactionsOutputData) {
            successData = syncTransactionsOutputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}
