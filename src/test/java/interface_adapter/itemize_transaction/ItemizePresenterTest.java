package interface_adapter.itemize_transaction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Money;
import use_case.itemize_transaction.ItemizeOutputData;

class ItemizePresenterTest {

    private ItemizeViewModel viewModel;
    private ItemizePresenter presenter;
    private List<PropertyChangeEvent> events;

    @BeforeEach
    void setUp() {
        viewModel = new ItemizeViewModel();
        presenter = new ItemizePresenter(viewModel);
        events = new ArrayList<>();
        viewModel.addPropertyChangeListener(events::add);
    }

    @Test
    void successUpdatesStateAndFiresOnce() {
        presenter.prepareSuccessView(new ItemizeOutputData("demo-1",
                new Money(500, "CAD"), new Money(2000, "CAD"),
                List.of(new ItemizeOutputData.Line("Milk", new Money(500, "CAD")))));

        final ItemizeState state = viewModel.getState();
        assertEquals("demo-1", state.getTransactionId());
        assertEquals("$5.00", state.getItemizedTotal());
        assertEquals("$20.00", state.getRemaining());
        assertEquals(List.of(new ItemRow("Milk", "$5.00", "5.00")), state.getItems());
        assertEquals(1, events.size());
    }

    @Test
    void successWithNoItemsGivesAnEmptyTable() {
        presenter.prepareSuccessView(new ItemizeOutputData("demo-1",
                new Money(0, "CAD"), new Money(2500, "CAD"), List.of()));

        assertTrue(viewModel.getState().getItems().isEmpty());
    }

    @Test
    void successClearsEarlierError() {
        presenter.prepareFailView("Something went wrong");
        presenter.prepareSuccessView(new ItemizeOutputData("demo-1",
                new Money(500, "CAD"), new Money(2000, "CAD"), List.of()));

        assertEquals("", viewModel.getState().getErrorMessage());
    }
}