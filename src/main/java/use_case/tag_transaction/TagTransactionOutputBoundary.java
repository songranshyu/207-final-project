package use_case.tag_transaction;

/**
 * Output boundary for the Tag Transaction use case.
 */
public interface TagTransactionOutputBoundary {

    /**
     * Handles a successful transaction update.
     *
     * @param outputData the updated transaction data
     */
    void prepareSuccessView(TagTransactionOutputData outputData);

    /**
     * Handles a failed transaction update.
     *
     * @param errorMessage the reason for failure
     */
    void prepareFailView(String errorMessage);
}
