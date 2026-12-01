package interface_adapter.itemize_transaction;

import use_case.itemize_transaction.ItemizeOutputBoundary;
import use_case.itemize_transaction.ItemizeOutputData;

/**
 * The presenter for the itemize Transaction Use Case.
 */
public class ItemizePresenter implements ItemizeOutputBoundary {

    private final ItemizeViewModel viewModel;

    public ItemizePresenter(ItemizeViewModel viewModel) {
        this.viewModel = viewModel;

    }

    @Override
    public void prepareSuccessView(ItemizeOutputData out) {
        final ItemizeState state = this.viewModel.getState();
        state.setTransactionId(out.getTransactionId());
        state.setItemizedTotal(String.valueOf(out.getItemizedTotal()));
        state.setRemaining(String.valueOf(out.getRemaining()));
        state.setErrorMessage("");

        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final ItemizeState state = this.viewModel.getState();
        state.setErrorMessage(error);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

}

