package interface_adapter.generate_report;

import use_case.generate_report.GenerateReportInputBoundary;
import use_case.generate_report.GenerateReportInputData;
import use_case.generate_report.GenerateReportInputData.Grouping;
import use_case.generate_report.ReportPeriod;

public final class GenerateReportController {
    private final GenerateReportInputBoundary interactor;

    public GenerateReportController(GenerateReportInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void generateReport(ReportPeriod period, Grouping grouping) {
        interactor.execute(new GenerateReportInputData(period, grouping));
    }
}