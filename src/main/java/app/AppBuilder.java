package app;

import data_access.PlaidBankGateway;
import data_access.PlaidCredentials;
import entity.BankConnection;
import entity.Money;
import entity.Tag;
import entity.Transaction;
import interface_adapter.generate_report.GenerateReportController;
import interface_adapter.generate_report.GenerateReportPresenter;
import interface_adapter.generate_report.GenerateReportViewModel;
import interface_adapter.sync_transactions.SyncTransactionsController;
import interface_adapter.sync_transactions.SyncTransactionsPresenter;
import interface_adapter.sync_transactions.SyncTransactionsViewModel;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionPresenter;
import interface_adapter.tag_transaction.TagTransactionViewModel;
import use_case.generate_report.GenerateReportDataAccessInterface;
import use_case.generate_report.GenerateReportInteractor;
import use_case.generate_report.grouping.GroupByStore;
import use_case.generate_report.grouping.GroupByTag;
import use_case.sync_transactions.BankGateway;
import use_case.sync_transactions.SyncTransactionsDataAccessInterface;
import use_case.sync_transactions.SyncTransactionsInteractor;
import use_case.tag_transaction.TagTransactionDataAccessInterface;
import use_case.tag_transaction.TagTransactionInteractor;
import view.MainWindow;
import view.ReportView;
import view.SyncTransactionsView;
import view.TagTransactionView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;

/** Builds and connects the application's layers. */
public final class AppBuilder {
    private static final long DEMO_GROCERY_CENTS = 12000L;
    private static final long DEMO_COFFEE_CENTS = 1499L;
    private AppBuilder() {
    }

    /** Temporary demo: replaced by Member 3's JSON repository later. */
    public static MainWindow build() {
        DemoRepository repository = new DemoRepository();
        Transaction grocery = new Transaction("demo-1", LocalDate.now().minusDays(2),
                "Superstore", new Money(DEMO_GROCERY_CENTS, "CAD"));
        grocery.addTag(new Tag("Groceries"));
        grocery.setDescription("Weekly groceries");
        repository.save(grocery);
        repository.save(new Transaction("demo-2", LocalDate.now().minusDays(1),
                "Coffee Shop", new Money(DEMO_COFFEE_CENTS, "CAD")));
        MainWindow window = build(repository);
        connectSync(window, repository);
        return window;
    }

    /**
     * Adds the Sync button to the main window (use case: Import bank transactions).
     *
     * <p>Without Plaid keys (no {@code plaid.properties} and no environment variables), the app still opens; the
     * Sync button is just disabled, and its tooltip says why.
     *
     * @param window the main window; its list is reloaded after every sync
     * @param dataAccess where imported transactions and the bank connection are saved
     */
    public static void connectSync(MainWindow window, SyncTransactionsDataAccessInterface dataAccess) {
        final PlaidCredentials credentials;
        try {
            credentials = PlaidCredentials.load();
        } catch (IllegalStateException exception) {
            JButton unavailable = new JButton("Sync (no Plaid keys)");
            unavailable.setEnabled(false);
            unavailable.setToolTipText(exception.getMessage());
            window.setSyncControls(unavailable);
            return;
        }

        connectSync(window, dataAccess,
                new PlaidBankGateway(credentials.getClientId(), credentials.getSecret()));
    }

    /**
     * Adds the Sync button, getting transactions from the given bank (Plaid in the app, a fake when testing).
     *
     * <p>While a sync runs, the window's other transaction buttons are off: the sync saves from a background
     * thread, and reading or editing the same data at that moment could crash or show half the changes.
     *
     * @param window the main window
     * @param dataAccess where imported transactions and the bank connection are saved
     * @param gateway where transactions come from
     */
    public static void connectSync(MainWindow window, SyncTransactionsDataAccessInterface dataAccess,
                                   BankGateway gateway) {
        SyncTransactionsViewModel viewModel = new SyncTransactionsViewModel();
        SyncTransactionsPresenter presenter = new SyncTransactionsPresenter(viewModel);
        SyncTransactionsInteractor interactor = new SyncTransactionsInteractor(gateway, dataAccess, presenter);
        SyncTransactionsController controller = new SyncTransactionsController(interactor);

        SyncTransactionsView syncView = new SyncTransactionsView(controller, viewModel);
        syncView.setOnSyncStarted(() -> window.setTransactionActionsEnabled(false));
        syncView.setOnSyncFinished(() -> {
            try {
                window.refresh();
            } finally {
                // Even if reloading the list fails, the buttons must come back.
                window.setTransactionActionsEnabled(true);
            }
        });
        window.setSyncControls(syncView);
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

        }, () -> {
            GenerateReportDataAccessInterface reportRepository = period ->
                    repository.findAll().stream()
                            .filter(transaction -> period.contains(transaction.getDate()))
                            .toList();

            GenerateReportViewModel reportViewModel = new GenerateReportViewModel();
            GenerateReportPresenter reportPresenter =
                    new GenerateReportPresenter(reportViewModel);
            GenerateReportInteractor reportInteractor = new GenerateReportInteractor(
                    reportRepository, reportPresenter, new GroupByTag(), new GroupByStore());
            GenerateReportController reportController =
                    new GenerateReportController(reportInteractor);

            return new ReportView(reportController, reportViewModel);
        });
    }

    /** Temporary storage that only lasts while the app runs; Sync uses it too until the JSON repository is in. */
    private static final class DemoRepository
            implements TagTransactionDataAccessInterface, SyncTransactionsDataAccessInterface {
        private final Map<String, Transaction> transactions = new LinkedHashMap<>();
        private BankConnection bankConnection;

        @Override
        public BankConnection getBankConnection() {
            return bankConnection;
        }

        @Override
        public void saveBankConnection(BankConnection connection) {
            this.bankConnection = connection;
        }

        @Override
        public Transaction findByPlaidTransactionId(String plaidTransactionId) {
            for (Transaction transaction : transactions.values()) {
                if (plaidTransactionId.equals(transaction.getPlaidTransactionId())) {
                    return transaction;
                }
            }
            return null;
        }

        @Override
        public void deleteByPlaidTransactionId(String plaidTransactionId) {
            transactions.values().removeIf(
                    transaction -> plaidTransactionId.equals(transaction.getPlaidTransactionId()));
        }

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
