package interface_adapter.generate_report;

import java.util.Map;

public record GenerateReportState(
        String periodLabel,
        Map<String, Long> groupTotalsCents,
        long totalSpentCents,
        long untaggedCents) {

    public GenerateReportState {
        groupTotalsCents = Map.copyOf(groupTotalsCents);
    }
}