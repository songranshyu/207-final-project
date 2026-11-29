package interface_adapter.tag_transaction;

import java.util.Objects;

import use_case.tag_transaction.TagTransactionOutputBoundary;
import use_case.tag_transaction.TagTransactionOutputData;

/**
 * Presenter for the Tag Transaction use case.
 */
public final class TagTransactionPresenter
        implements TagTransactionOutputBoundary {

    private final TagTransactionViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the view model to update
     */
    public TagTransactionPresenter(
            TagTransactionViewModel viewModel) {

        this.viewModel = Objects.requireNonNull(viewModel);
    }

    /**
     * Updates the view model after a successful save.
     *
     * @param outputData the saved transaction data
     */
    @Override
    public void prepareSuccessView(
            TagTransactionOutputData outputData) {

        TagTransactionState newState =
                new TagTransactionState(
                        outputData.transactionId(),
                        outputData.tagNames(),
                        outputData.description(),
                        null,
                        true);

        viewModel.setState(newState);
    }

    /**
     * Updates the view model when saving fails.
     *
     * @param errorMessage the failure message
     */
    @Override
    public void prepareFailView(String errorMessage) {

        TagTransactionState oldState =
                viewModel.getState();

        TagTransactionState newState =
                new TagTransactionState(
                        oldState.getTransactionId(),
                        oldState.getTagNames(),
                        oldState.getDescription(),
                        errorMessage,
                        false);

        viewModel.setState(newState);
    }
}
