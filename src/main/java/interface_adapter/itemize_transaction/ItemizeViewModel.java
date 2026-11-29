package interface_adapter.itemize_transaction;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Itemize View
 */
public class ItemizeViewModel {

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    private static final String STATE = "state";

    private ItemizeState state = new ItemizeState();

    public ItemizeState getState() { return this.state; }

    public void setState(ItemizeState state) { this.state = state; }

    public void firePropertyChanged() {
        pcs.firePropertyChange(STATE, null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeSupport listener) {
        this.pcs.addPropertyChangeListener((PropertyChangeListener) listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        this.pcs.removePropertyChangeListener(listener);
    }
}