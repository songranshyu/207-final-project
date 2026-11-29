package interface_adapter.generate_report;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public final class GenerateReportViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private GenerateReportState state;

    public GenerateReportState getState() {
        return state;
    }

    public void setState(GenerateReportState newState) {
        GenerateReportState previousState = state;
        state = newState;
        changes.firePropertyChange("state", previousState, newState);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("state", listener);
    }
}