package use_case.itemize_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Money;

class ItemizeDataTest {

    @Test
    void inputDataHoldsItsValues() {
        final ItemizeInputData data = new ItemizeInputData("demo-1", List.of("Milk"), List.of(350L));

        assertEquals("demo-1", data.getTransactionId());
        assertEquals(List.of("Milk"), data.getNames());
        assertEquals(List.of(350L), data.getPrices());
    }

    @Test
    void outputDataHoldsItsValues() {
        final Money total = new Money(500, "CAD");
        final Money remaining = new Money(2000, "CAD");
        final ItemizeOutputData data = new ItemizeOutputData("demo-1", total, remaining,
                List.of(new ItemizeOutputData.Line("Milk", total)));

        assertEquals("demo-1", data.getTransactionId());
        assertEquals(total, data.getItemizedTotal());
        assertEquals(remaining, data.getRemaining());
        assertEquals(1, data.getItems().size());
        assertEquals("Milk", data.getItems().get(0).name());
        assertEquals(total, data.getItems().get(0).price());
    }
}