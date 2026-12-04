package interface_adapter.tag_transaction;

import java.util.List;

/**
 * Stores the current state of the Tag Transaction view.
 */
public final class TagTransactionState {

    private final String transactionId;
    private final List<String> tagNames;
    private final String description;
    private final String errorMessage;
    private final boolean success;

    /**
     * Creates an empty initial state.
     */
    public TagTransactionState() {
        this("", List.of(), "", null, false);
    }

    /**
     * Creates a state with the specified values.
     *
     * @param transactionId transaction ID
     * @param tagNames      transaction tags
     * @param description   transaction description
     * @param errorMessage  error message, if any
     * @param success       whether the save was successful
     */
    public TagTransactionState(
            String transactionId,
            List<String> tagNames,
            String description,
            String errorMessage,
            boolean success) {

        this.transactionId = transactionId;
        this.tagNames = List.copyOf(tagNames);
        this.description = description;
        this.errorMessage = errorMessage;
        this.success = success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public List<String> getTagNames() {
        return tagNames;
    }

    public String getDescription() {
        return description;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isSuccess() {
        return success;
    }
}
