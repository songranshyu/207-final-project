package use_case.generate_report.grouping;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Money;
import entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.generate_report.GenerateReportOutputData;
import use_case.generate_report.ReportPeriod;

class GroupByStoreTest {

    @Test
    void combinesPurchasesAtTheSameStoreAndSkipsRefunds() {
        LocalDate date = LocalDate.of(2026, 11, 23);
        ReportPeriod period = ReportPeriod.daily(date);
        Transaction first = new Transaction("1", date, "Market", new Money(1_200L, "CAD"));
        Transaction second = new Transaction("2", date, "Market", new Money(800L, "CAD"));
        Transaction third = new Transaction("3", date, "Cafe", new Money(500L, "CAD"));
        Transaction refund = new Transaction("4", Transaction.Source.BANK,
                "bank-4", date, "Market", new Money(-300L, "CAD"));

        GenerateReportOutputData report = new GroupByStore().buildReport(
                period, List.of(first, second, third, refund));

        assertEquals(Map.of("Market", 2_000L, "Cafe", 500L), report.groupTotalsCents());
        assertEquals(2_500L, report.totalSpentCents());
        assertEquals(0L, report.untaggedCents());
    }
}
