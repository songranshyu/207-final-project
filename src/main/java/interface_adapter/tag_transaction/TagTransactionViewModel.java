package interface_adapter.tag_transaction;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.Objects;

/**
 * View model for the Tag Transaction use case.
 */
public final class TagTransactionViewModel {

    public static final String STATE_PROPERTY = "state";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private TagTransactionState state =
            new TagTransactionState();

    /**
     * Returns the current state.
     *
     * @return current view state
     */
    public TagTransactionState getState() {
        return state;
    }

    /**
     * Updates the state and notifies the view.
     *
     * @param newState the new state
     */
    public void setState(TagTransactionState newState) {
        TagTransactionState oldState = state;
        state = Objects.requireNonNull(newState);

        support.firePropertyChange(
                STATE_PROPERTY, oldState, newState);
    }

    /**
     * Registers a listener for state changes.
     *
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a registered listener.
     *
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}

