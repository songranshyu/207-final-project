package use_case.sync_transactions;

import entity.BankConnection;
import entity.Transaction;

/**
 * What the sync use case needs from storage. Member 3's JsonTransactionRepository implements it for the app;
 * tests use an in-memory version.
 */
public interface SyncTransactionsDataAccessInterface {

    /**
     * Returns the saved bank connection.
     *
     * @return the connection, or null if no bank has been connected yet
     */
    BankConnection getBankConnection();

    /**
     * Saves the bank connection right away, replacing any earlier one (the MVP has one bank).
     *
     * @param bankConnection the connection to save, including its current cursor
     */
    void saveBankConnection(BankConnection bankConnection);

    /**
     * Finds a saved transaction by the id the bank gave it.
     *
     * @param plaidTransactionId the bank's id for the transaction
     * @return the transaction, or null if none is saved with that id
     */
    Transaction findByPlaidTransactionId(String plaidTransactionId);

    /**
     * Saves a transaction right away: adds it if new, or replaces the saved one with the same id.
     *
     * @param transaction the transaction to save
     */
    void save(Transaction transaction);

    /**
     * Deletes the saved transaction with this bank id. Does nothing if there is none.
     *
     * @param plaidTransactionId the bank's id for the transaction
     */
    void deleteByPlaidTransactionId(String plaidTransactionId);
}
