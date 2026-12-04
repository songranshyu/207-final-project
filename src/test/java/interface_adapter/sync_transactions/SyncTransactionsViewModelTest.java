package interface_adapter.sync_transactions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that the view model tells its listeners (the Sync view) about every new state.
 */
class SyncTransactionsViewModelTest {

    private SyncTransactionsViewModel viewModel;
    private List<PropertyChangeEvent> events;
    private PropertyChangeListener listener;

    @BeforeEach
    void setUp() {
        viewModel = new SyncTransactionsViewModel();
        events = new ArrayList<>();
        listener = events::add;
        viewModel.addPropertyChangeListener(listener);
    }

    @Test
    void startsWithNoMessageAndNoError() {
        assertEquals("", viewModel.getState().getStatusMessage());
        assertFalse(viewModel.getState().isError());
    }

    @Test
    void newStateIsSentToListeners() {
        final SyncTransactionsState oldState = viewModel.getState();
        final SyncTransactionsState newState = new SyncTransactionsState("Imported 1 transaction", false);

        viewModel.setState(newState);

        assertSame(newState, viewModel.getState());
        assertEquals(1, events.size());
        assertEquals(SyncTransactionsViewModel.STATE_PROPERTY, events.get(0).getPropertyName());
        assertSame(oldState, events.get(0).getOldValue());
        assertSame(newState, events.get(0).getNewValue());
    }

    @Test
    void sameMessageTwiceStillNotifiesBothTimes() {
        // Pressing Sync twice with nothing new must update the view both times.
        viewModel.setState(new SyncTransactionsState("No new transactions", false));
        viewModel.setState(new SyncTransactionsState("No new transactions", false));

        assertEquals(2, events.size());
    }

    @Test
    void removedListenerIsNoLongerNotified() {
        viewModel.removePropertyChangeListener(listener);

        viewModel.setState(new SyncTransactionsState("Imported 1 transaction", false));

        assertEquals(0, events.size());
    }

    @Test
    void nullStateIsRejected() {
        assertThrows(NullPointerException.class, () -> viewModel.setState(null));
    }
}
