package use_case.sync_transactions;

import entity.BankConnection;
import entity.Money;
import entity.Tag;
import entity.Transaction;

import java.util.List;
import java.util.UUID;

/**
 * Imports bank transactions (use case: Import bank transactions).
 *
 * <p>Connects a bank if none is connected yet, then fetches what changed since the last sync and applies it:
 * <ul>
 *     <li>new transactions are saved, except pending ones and ones we already have (same bank id); the bank's
 *     category becomes the starting tag;</li>
 *     <li>changed transactions get the bank's new date, store and amount, keeping the user's tags and
 *     description;</li>
 *     <li>removed transactions are deleted.</li>
 * </ul>
 * The cursor is moved forward and saved only after all of that, so a failed sync loses nothing: the next sync
 * fetches the same changes again. If the bank can't be reached, the user sees a message and nothing is imported.
 */
public final class SyncTransactionsInteractor implements SyncTransactionsInputBoundary {
    private final BankGateway gateway;
    private final SyncTransactionsDataAccessInterface dataAccess;
    private final SyncTransactionsOutputBoundary presenter;

    /**
     * Creates the interactor with what it needs; the real ones come from AppBuilder, fakes from the tests.
     *
     * @param gateway    where to get transactions from the bank
     * @param dataAccess where transactions and the bank connection are saved
     * @param presenter  where to send the result
     */
    public SyncTransactionsInteractor(BankGateway gateway,
                                      SyncTransactionsDataAccessInterface dataAccess,
                                      SyncTransactionsOutputBoundary presenter) {
        this.gateway = gateway;
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        try {
            BankConnection connection = dataAccess.getBankConnection();
            if (connection == null) {
                // Save the new connection right away, so a failed first fetch doesn't connect a second time.
                connection = new BankConnection(gateway.connectToBank());
                dataAccess.saveBankConnection(connection);
            }

            final BankSyncResult bankSyncResult =
                    gateway.fetchChanges(connection.getAccessToken(), connection.getCursor());

            final int imported = importAdded(bankSyncResult.added());
            final int updated = applyModified(bankSyncResult.modified());
            final int removed = applyRemoved(bankSyncResult.removedIds());

            // Only now that every change is saved does the cursor move forward.
            connection.advanceCursor(bankSyncResult.nextCursor());
            dataAccess.saveBankConnection(connection);
            presenter.prepareSuccessView(new SyncTransactionsOutputData(imported, updated, removed));
        } catch (BankGatewayException e) {
            presenter.prepareFailView(e.getMessage());
        }
    }

    /**
     * Saves the new transactions, skipping pending ones and ones already saved.
     *
     * @param added the transactions the bank reports as new
     * @return how many were saved
     */
    private int importAdded(List<BankTransaction> added) {
        int imported = 0;
        for (BankTransaction bankTransaction : added) {
            if (bankTransaction.pending() || dataAccess.findByPlaidTransactionId(bankTransaction.id()) != null) {
                continue;
            }

            // Our own id is separate from the bank's id, which goes in the third slot (plaidTransactionId).
            final Transaction newTransaction = new Transaction(
                    UUID.randomUUID().toString(),
                    Transaction.Source.BANK,
                    bankTransaction.id(),
                    bankTransaction.date(),
                    bankTransaction.storeName(),
                    new Money(bankTransaction.amountCents(), bankTransaction.currency()));

            // The bank's category becomes the starting tag, if it gave one.
            if (bankTransaction.category() != null) {
                newTransaction.addTag(new Tag(bankTransaction.category()));
            }

            dataAccess.save(newTransaction);
            imported++;
        }
        return imported;
    }

    /**
     * Applies the bank's changes to transactions we already have, keeping the user's tags and description.
     *
     * @param modified the transactions the bank reports as changed
     * @return how many saved transactions were updated
     */
    private int applyModified(List<BankTransaction> modified) {
        int updated = 0;
        for (BankTransaction bankTransaction : modified) {
            final Transaction saved = dataAccess.findByPlaidTransactionId(bankTransaction.id());
            if (saved == null) {
                // We never imported it (for example it was pending), so there is nothing to update.
                continue;
            }

            saved.updateBankDetails(
                    bankTransaction.date(),
                    bankTransaction.storeName(),
                    new Money(bankTransaction.amountCents(), bankTransaction.currency()));
            dataAccess.save(saved);
            updated++;
        }
        return updated;
    }

    /**
     * Deletes the transactions the bank no longer has.
     *
     * @param removedIds the bank ids of the removed transactions
     * @return how many saved transactions were deleted
     */
    private int applyRemoved(List<String> removedIds) {
        int removed = 0;
        for (String plaidTransactionId : removedIds) {
            if (dataAccess.findByPlaidTransactionId(plaidTransactionId) == null) {
                continue;
            }

            dataAccess.deleteByPlaidTransactionId(plaidTransactionId);
            removed++;
        }
        return removed;
    }
}
