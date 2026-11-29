package view;

import entity.Money;
import entity.Tag;
import entity.Transaction;
import interface_adapter.generate_report.GenerateReportController;
import interface_adapter.generate_report.GenerateReportPresenter;
import interface_adapter.generate_report.GenerateReportViewModel;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import use_case.generate_report.GenerateReportDataAccessInterface;
import use_case.generate_report.GenerateReportInteractor;
import use_case.generate_report.grouping.GroupByStore;
import use_case.generate_report.grouping.GroupByTag;

public final class ReportDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Transaction groceries = new Transaction(
                    "demo-1", LocalDate.now(), "Grocery Store", new Money(8_500L, "CAD"));
            groceries.addTag(new Tag("Groceries"));

            GenerateReportDataAccessInterface repository = period ->
                    List.of(groceries).stream()
                            .filter(transaction -> period.contains(transaction.getDate()))
                            .toList();

            GenerateReportViewModel viewModel = new GenerateReportViewModel();
            GenerateReportPresenter presenter = new GenerateReportPresenter(viewModel);
            GenerateReportInteractor interactor = new GenerateReportInteractor(
                    repository, presenter, new GroupByTag(), new GroupByStore());
            GenerateReportController controller = new GenerateReportController(interactor);

            JFrame frame = new JFrame("Spending report");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(new ReportView(controller, viewModel));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}