package app;

import entity.Money;
import entity.Tag;
import entity.Transaction;
import interface_adapter.generate_report.GenerateReportController;
import interface_adapter.generate_report.GenerateReportPresenter;
import interface_adapter.generate_report.GenerateReportViewModel;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionPresenter;
import interface_adapter.tag_transaction.TagTransactionViewModel;
import use_case.generate_report.GenerateReportDataAccessInterface;
import use_case.generate_report.GenerateReportInteractor;
import use_case.generate_report.grouping.GroupByStore;
import use_case.generate_report.grouping.GroupByTag;
import use_case.tag_transaction.TagTransactionDataAccessInterface;
import use_case.tag_transaction.TagTransactionInteractor;
import view.MainWindow;
import view.ReportView;
import view.TagTransactionView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds and connects the application's layers.
 */
public final class AppBuilder {
    private static final long DEMO_GROCERY_CENTS = 12000L;
    private static final long DEMO_COFFEE_CENTS = 1499L;

    private AppBuilder() {
    }

    /**
     * Temporary demo: replaced by the shared JSON repository when it is ready.
     */
    public static MainWindow build() {
        DemoRepository repository = new DemoRepository();
        Transaction grocery = new Transaction("demo-1", LocalDate.now().minusDays(2),
                "Superstore", new Money(DEMO_GROCERY_CENTS, "CAD"));
        grocery.addTag(new Tag("Groceries"));
        grocery.setDescription("Weekly groceries");
        repository.save(grocery);
        repository.save(new Transaction("demo-2", LocalDate.now().minusDays(1),
                "Coffee Shop", new Money(DEMO_COFFEE_CENTS, "CAD")));
        return build(repository);
    }

    /**
     * Injects the repository through interfaces rather than concrete persistence classes.
     */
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

            return new TagTransactionView(transaction, controller, viewModel, existingTags);
        }, () -> {
            GenerateReportDataAccessInterface reportRepository = period ->
                    repository.findAll().stream()
                            .filter(transaction -> period.contains(transaction.getDate()))
                            .toList();

            GenerateReportViewModel reportViewModel = new GenerateReportViewModel();
            GenerateReportPresenter reportPresenter = new GenerateReportPresenter(reportViewModel);
            GenerateReportInteractor reportInteractor = new GenerateReportInteractor(
                    reportRepository, reportPresenter, new GroupByTag(), new GroupByStore());
            GenerateReportController reportController = new GenerateReportController(reportInteractor);
            return new ReportView(reportController, reportViewModel);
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
