package use_case.tag_transaction;

import java.util.List;

/**
 * Output data after updating a transaction.
 *
 * @param transactionId the updated transaction ID
 * @param tagNames      the saved tag names
 * @param description   the saved description
 */
public record TagTransactionOutputData(
        String transactionId,
        List<String> tagNames,
        String description) {

    public TagTransactionOutputData {
        tagNames = List.copyOf(tagNames);
    }
}
