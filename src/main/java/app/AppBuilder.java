package app;

import entity.Money;
import entity.Tag;
import entity.Transaction;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionPresenter;
import interface_adapter.tag_transaction.TagTransactionViewModel;
import use_case.tag_transaction.TagTransactionDataAccessInterface;
import use_case.tag_transaction.TagTransactionInteractor;
import view.MainWindow;
import view.TagTransactionView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Builds and connects the application's layers. */
public final class AppBuilder {
    private AppBuilder() {
    }

    /** Temporary demo: replaced by Member 3's JSON repository later. */
    public static MainWindow build() {
        DemoRepository repository = new DemoRepository();
        Transaction grocery = new Transaction("demo-1", LocalDate.now().minusDays(2),
                "Superstore", new Money(12000, "CAD"));
        grocery.addTag(new Tag("Groceries"));
        grocery.setDescription("Weekly groceries");
        repository.save(grocery);
        repository.save(new Transaction("demo-2", LocalDate.now().minusDays(1),
                "Coffee Shop", new Money(1499, "CAD")));
        return build(repository);
    }

    /** Injects a repository without coupling the use case to its implementation. */
    public static MainWindow build(TagTransactionDataAccessInterface repository) {
        return new MainWindow(repository::findAll, transaction -> {
            TagTransactionViewModel viewModel = new TagTransactionViewModel();
            TagTransactionPresenter presenter = new TagTransactionPresenter(viewModel);
            TagTransactionInteractor interactor = new TagTransactionInteractor(repository, presenter);
            TagTransactionController controller = new TagTransactionController(interactor);

            List<String> existingTags = repository.findAll()
                    .stream()
                    .flatMap(t -> t.getTags().stream())
                    .distinct()
                    .map(Tag::getName)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();

            return new TagTransactionView(
                    transaction,
                    controller,
                    viewModel,
                    existingTags);

        });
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
