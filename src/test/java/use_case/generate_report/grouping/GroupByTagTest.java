package use_case.generate_report.grouping;

import static org.junit.jupiter.api.Assertions.assertEquals;

import entity.Money;
import entity.Tag;
import entity.Transaction;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.generate_report.GenerateReportOutputData;
import use_case.generate_report.ReportPeriod;

class GroupByTagTest {

    @Test
    void groupsTaggedPurchasesAndTracksUntaggedSpending() {
        LocalDate date = LocalDate.of(2026, 11, 23);
        ReportPeriod period = ReportPeriod.daily(date);
        Transaction purchase = new Transaction("1", date, "Market", new Money(1_200L, "CAD"));
        purchase.addTag(new Tag("Groceries"));
        purchase.addTag(new Tag("Weekly run"));
        Transaction untagged = new Transaction("2", date, "Cafe", new Money(800L, "CAD"));
        Transaction refund = new Transaction("3", Transaction.Source.BANK,
                "bank-3", date, "Market", new Money(-300L, "CAD"));
        refund.addTag(new Tag("Groceries"));

        GenerateReportOutputData report = new GroupByTag().buildReport(
                period, List.of(purchase, untagged, refund));

        assertEquals(Map.of("Groceries", 1_200L, "Weekly run", 1_200L), report.groupTotalsCents());
        assertEquals(2_000L, report.totalSpentCents());
        assertEquals(800L, report.untaggedCents());
    }
}
