package use_case.sync_transactions;

/**
 * What a successful sync changed, for the presenter to show (e.g. "Imported 12", or "No new transactions" when all
 * three counts are 0). Holds only numbers, never entities.
 *
 * @param importedCount new transactions saved
 * @param updatedCount  saved transactions whose amount, date or store the bank changed
 * @param removedCount  saved transactions deleted because the bank removed them
 */
public record SyncTransactionsOutputData(int importedCount, int updatedCount, int removedCount) {
}
