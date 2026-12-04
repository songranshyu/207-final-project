package interface_adapter.generate_report;

import java.time.LocalDate;

import use_case.generate_report.GenerateReportOutputBoundary;
import use_case.generate_report.GenerateReportOutputData;
import use_case.generate_report.ReportPeriod;

public final class GenerateReportPresenter implements GenerateReportOutputBoundary {
    private final GenerateReportViewModel viewModel;

    public GenerateReportPresenter(GenerateReportViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(GenerateReportOutputData report) {
        ReportPeriod period = report.period();
        LocalDate start = period.getStartDate();
        LocalDate end = period.getEndDate();

        String periodLabel = start.toString();
        if (!start.equals(end)) {
            periodLabel = start + " to " + end;
        }

        GenerateReportState state = new GenerateReportState(
                periodLabel,
                report.groupTotalsCents(),
                report.totalSpentCents(),
                report.untaggedCents());

        viewModel.setState(state);
    }
}