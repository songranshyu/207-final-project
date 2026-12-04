
package interface_adapter.tag_transaction;

import java.util.List;
import java.util.Objects;

import use_case.tag_transaction.TagTransactionInputBoundary;
import use_case.tag_transaction.TagTransactionInputData;

/**
 * Controller for editing transaction tags and descriptions.
 */
public final class TagTransactionController {

    private final TagTransactionInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the input boundary for the use case
     */
    public TagTransactionController(
            TagTransactionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(
                interactor, "Interactor cannot be null");
    }

    /**
     * Passes user input to the Tag Transaction use case.
     *
     * @param transactionId the transaction to edit
     * @param tagNames      the complete list of desired tags
     * @param description   the updated description
     */
    public void execute(String transactionId,
                        List<String> tagNames,
                        String description) {

        TagTransactionInputData inputData =
                new TagTransactionInputData(
                        transactionId,
                        tagNames,
                        description);

        interactor.execute(inputData);
    }
}

