package interface_adapter.itemize_transaction;

import view.Itemize_transaction.ItemizeView;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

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

    public void addPropertyChangeListener(ItemizeView listener) {
        this.pcs.addPropertyChangeListener((PropertyChangeListener) listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        this.pcs.removePropertyChangeListener(listener);
    }
}