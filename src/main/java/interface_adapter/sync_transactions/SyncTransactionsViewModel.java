package interface_adapter.sync_transactions;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * Holds the Sync view's current state and tells the view when it changes (Observer pattern).
 *
 * <p>The presenter sets a new state; the view registers as a listener and redraws when it hears
 * {@link #STATE_PROPERTY}.
 */
public final class SyncTransactionsViewModel {
    /**
     * The property name sent with every change; the view checks for it.
     */
    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    private SyncTransactionsState state = new SyncTransactionsState();

    /**
     * Returns the current state.
     *
     * @return what the view should show right now
     */
    public SyncTransactionsState getState() {
        return state;
    }

    /**
     * Replaces the state and tells every listener.
     *
     * <p>Listeners are told even when the message is the same as last time (for example "No new transactions"
     * twice), because {@link SyncTransactionsState} doesn't override {@code equals}, so the old and new states are
     * never equal. Don't add {@code equals} to it, or repeated results would stop reaching the view.
     *
     * <p>Listeners run on the thread that calls this method. A sync runs on a background thread, so the view must
     * update Swing components through {@code SwingUtilities.invokeLater}.
     *
     * @param newState the new state; not null
     * @throws NullPointerException if {@code newState} is null
     */
    public void setState(SyncTransactionsState newState) {
        final SyncTransactionsState oldState = this.state;
        this.state = Objects.requireNonNull(newState);
        support.firePropertyChange(STATE_PROPERTY, oldState, newState);
    }

    /**
     * Registers a listener to be told about every new state.
     *
     * @param listener the listener to add, usually the Sync view
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Stops telling a listener about new states.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
