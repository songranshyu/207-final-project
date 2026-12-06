package data_access;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import entity.BankConnection;
import entity.Money;
import entity.Transaction;
import interface_adapter.itemize_transaction.ItemizePresenter;
import interface_adapter.itemize_transaction.ItemizeViewModel;
import use_case.itemize_transaction.ItemizeInputData;
import use_case.itemize_transaction.ItemizeInteractor;


public class JsonTransactionRepositoryTest {

    @TempDir
    Path tempDir;
    private Path jsonPath;

    @BeforeEach
    void getSampleDate() throws IOException {
        jsonPath = tempDir.resolve("data.json");
        try (InputStream in = JsonTransactionRepositoryTest.class.getResourceAsStream("/data.json")) {
            assertNotNull(in, "data.json not found");
            Files.copy(in, jsonPath);
        }
    }

    private JsonTransactionRepository load() {
        return new JsonTransactionRepository(jsonPath.toString());
    }

    @Test
    void loadsSample() {
        final JsonTransactionRepository repository = load();
        assertEquals(4, repository.findAll().size());
        assertEquals("", repository.getNotice());
    }

    @Test
    void returnTransaction() {
        final Transaction transaction = load().get("demo-1");
        assertNotNull(transaction);
        assertEquals("Demo Store", transaction.getStoreName());
        assertEquals(2500, transaction.getTotal().getCents());
        assertEquals("CAD", transaction.getTotal().getCurrency());
        assertEquals(Transaction.Source.MANUAL, transaction.getSource());
        assertEquals(LocalDate.of(2026, 11, 20), transaction.getDate());
    }

    @Test
    void returnNull() {
        assertNull(load().get("393"));
    }

    @Test
    void findByPlaidId() {
        final Transaction transaction = load().findByPlaidTransactionId("plaid_8f3a1c");
        assertNotNull(transaction);
        assertEquals("tx-bank-001", transaction.getId());
    }

    @Test
    void findByPlaidIdNull() {
        assertNull(load().findByPlaidTransactionId("33"));
    }

    @Test
    void saveTransaction() {
        final JsonTransactionRepository repository = load();
        repository.save(new Transaction("new-1", LocalDate.now(), "Cafe", new Money(500, "CAD")));
        final Transaction transaction = load().get("new-1");
        assertNotNull(transaction);
        assertEquals("Cafe", transaction.getStoreName());
        assertEquals(5, load().findAll().size());
    }

    @Test
    void deleteByPlaidId() {
        final JsonTransactionRepository repository = load();
        repository.deleteByPlaidTransactionId("plaid_2b9d77");
        assertNull(repository.get("plaid_2b9d77"));
        assertNull(load().get("plaid_2b9d77"));
        assertEquals(3, load().findAll().size());
    }

    @Test
    void deleteByNonExistPlaidId() {
        final JsonTransactionRepository repository = load();
        repository.deleteByPlaidTransactionId("plaid_2d77");

        assertEquals(4, load().findAll().size());
    }

    @Test
    void bankConnectionStartNull() {
        assertNull(load().getBankConnection());
    }

    @Test
    void bankConnectionReload() {
        final BankConnection connection = new BankConnection("token-1");
        connection.advanceCursor("cursor-1");
        load().saveBankConnection(connection);

        final BankConnection reload = load().getBankConnection();
        assertNotNull(reload);
        assertEquals("token-1", reload.getAccessToken());
        assertEquals("cursor-1", reload.getCursor());
    }

    @Test
    void emptyFile() {
        final Path newPath = tempDir.resolve("fresh").resolve("data.json");
        final JsonTransactionRepository repository = new JsonTransactionRepository(newPath.toString());
        assertTrue(Files.exists(newPath));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void corruptFile() throws IOException {
        Files.writeString(jsonPath, "not json");

        final JsonTransactionRepository repository = load();
        repository.save(new Transaction("new-1", LocalDate.now(), "Cafe", new Money(500, "CAD")));

        assertEquals("Transaction data file is corrupted or unreadable", repository.getNotice());
        assertEquals("not json", Files.readString(tempDir.resolve("data.json.damaged")).trim());
        assertNotNull(load().get("new-1"));
    }

    @Test
    void itemizedLineItem() {
        final JsonTransactionRepository repository = load();
        final ItemizeViewModel viewModel = new ItemizeViewModel();
        final ItemizeInteractor interactor = new ItemizeInteractor(repository, new ItemizePresenter(viewModel));
        interactor.execute(new ItemizeInputData("demo-1", List.of("Milk"), List.of(350L)));
        assertEquals("", viewModel.getState().getErrorMessage());
        final Transaction transaction = load().get("demo-1");
        assertEquals(1, transaction.getLineItems().size());
        assertEquals("Milk", transaction.getLineItems().get(0).getName());
    }

    @Test
    void transactionLoadedWithoutLineItemsHasAnEmptyList() throws Exception {
    Path file = tempDir.resolve("transactions-no-line-items.json");

    Files.writeString(file, "{\"old-1\": {\"id\": \"old-1\"}}", StandardCharsets.UTF_8);

    JsonTransactionRepository repository = new JsonTransactionRepository(file.toString());
    List<Transaction> transactions = repository.findAll();

    assertEquals(1, transactions.size());
    assertTrue(transactions.get(0).getLineItems().isEmpty());
    }
}
