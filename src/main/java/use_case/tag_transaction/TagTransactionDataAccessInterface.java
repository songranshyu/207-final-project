
package use_case.tag_transaction;

import entity.Transaction;

import java.util.List;

/**
 * Data access interface for the Tag Transaction use case.
 */
public interface TagTransactionDataAccessInterface {

    /**
     * Finds a transaction by its ID.
     *
     * @param transactionId the transaction ID
     * @return the transaction, or null if it does not exist
     */
    Transaction get(String transactionId);

    /**
     * Saves an updated transaction.
     *
     * @param transaction the transaction to save
     */
    void save(Transaction transaction);

    /**
     * Returns all transactions.
     * Used to find existing tags for suggestions.
     *
     * @return all stored transactions
     */
    List<Transaction> findAll();
}
