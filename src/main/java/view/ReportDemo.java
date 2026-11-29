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

            List<Transaction> sampleTransactions = List.of(groceryRun, marketRun, transit);
            GenerateReportDataAccessInterface repository = period ->
                    sampleTransactions.stream()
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