package use_case.tag_transaction;

/**
 * Input boundary for the Tag and Describe Transaction use case.
 */
public interface TagTransactionInputBoundary {

    /**
     * Updates the tags and description of a transaction.
     *
     * @param inputData the user's input data
     */
    void execute(TagTransactionInputData inputData);
}
