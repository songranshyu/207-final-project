package interface_adapter.itemize_transaction;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ItemizeStateTest {

    @Test
    void hasSensibleDefaults() {
        final ItemizeState state = new ItemizeState();

        assertEquals("", state.getTransactionId());
        assertEquals("0.00", state.getItemizedTotal());
        assertEquals("0.00", state.getRemaining());
        assertEquals("", state.getErrorMessage());
        assertTrue(state.getItems().isEmpty());
    }

    @Test
    void settersUpdateValues() {
        final ItemizeState state = new ItemizeState();
        state.setTransactionId("demo-1");
        state.setItemizedTotal("$5.00");
        state.setRemaining("$20.00");
        state.setErrorMessage("oops");

        assertEquals("demo-1", state.getTransactionId());
        assertEquals("$5.00", state.getItemizedTotal());
        assertEquals("$20.00", state.getRemaining());
        assertEquals("oops", state.getErrorMessage());
    }

    @Test
    void copyConstructorCopiesEveryField() {
        final ItemizeState original = new ItemizeState();
        original.setTransactionId("demo-1");
        original.setItemizedTotal("$5.00");
        original.setRemaining("$20.00");
        original.setErrorMessage("oops");

        final ItemizeState copy = new ItemizeState(original);

        assertNotSame(original, copy);
        assertEquals("demo-1", copy.getTransactionId());
        assertEquals("$5.00", copy.getItemizedTotal());
        assertEquals("$20.00", copy.getRemaining());
        assertEquals("oops", copy.getErrorMessage());
    }

    @Test
    void copyConstructorCopiesTheItems() {
        final ItemizeState original = new ItemizeState();
        original.setItems(List.of(new ItemRow("Milk", "$5.00", "5.00")));

        final ItemizeState copy = new ItemizeState(original);

        assertEquals(original.getItems(), copy.getItems());
        assertNotSame(original.getItems(), copy.getItems());
    }
}