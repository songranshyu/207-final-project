package view;

import app.AppBuilder;
import entity.Money;
import entity.Tag;
import entity.Transaction;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;
import use_case.tag_transaction.TagTransactionDataAccessInterface;

/** Launches the bookkeeping app with sample transactions. */
public final class ReportDemo {
    private ReportDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> AppBuilder.build(createRepository()).setVisible(true));
    }

    private static TagTransactionDataAccessInterface createRepository() {
        DemoRepository repository = new DemoRepository();
        LocalDate today = LocalDate.now();
        Tag groceries = new Tag("Groceries");

        Transaction groceryRun = new Transaction(
                "demo-1", today, "Grocery Store", new Money(8_500L, "CAD"));
        groceryRun.addTag(groceries);
        groceryRun.addTag(new Tag("Household"));

        Transaction marketRun = new Transaction(
                "demo-2", today, "Farmers Market", new Money(3_500L, "CAD"));
        marketRun.addTag(groceries);
        marketRun.addTag(new Tag("Local"));

        Transaction transit = new Transaction(
                "demo-3", today, "Transit", new Money(1_250L, "CAD"));

        repository.save(groceryRun);
        repository.save(marketRun);
        repository.save(transit);
        return repository;
    }

    private static final class DemoRepository implements TagTransactionDataAccessInterface {
        private final Map<String, Transaction> transactions = new LinkedHashMap<>();

        @Override
        public Transaction get(String transactionId) {
            return transactions.get(transactionId);
        }

        @Override
        public void save(Transaction transaction) {
            transactions.put(transaction.getId(), transaction);
        }

        @Override
        public List<Transaction> findAll() {
            return new ArrayList<>(transactions.values());
        }
    }
}
