package app;

import entity.Tag;
import entity.Transaction;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionPresenter;
import interface_adapter.tag_transaction.TagTransactionViewModel;
import use_case.tag_transaction.TagTransactionDataAccessInterface;
import use_case.tag_transaction.TagTransactionInteractor;
import view.MainWindow;
import view.TagTransactionView;

import java.util.List;

import interface_adapter.generate_report.GenerateReportController;
import interface_adapter.generate_report.GenerateReportPresenter;
import interface_adapter.generate_report.GenerateReportViewModel;
import use_case.generate_report.GenerateReportDataAccessInterface;
import use_case.generate_report.GenerateReportInteractor;
import use_case.generate_report.grouping.GroupByStore;
import use_case.generate_report.grouping.GroupByTag;
import view.ReportView;

/** Builds and connects the application's layers. */
public final class AppBuilder {
    private AppBuilder() {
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
}
