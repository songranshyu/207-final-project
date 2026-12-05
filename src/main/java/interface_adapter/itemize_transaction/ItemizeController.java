package interface_adapter.itemize_transaction;

import java.util.List;

import use_case.itemize_transaction.ItemizeInputBoundary;
import use_case.itemize_transaction.ItemizeInputData;

/**
 * The controller for the Itemize transaction
 */
public class ItemizeController {
    private final ItemizeInputBoundary interactor;

    public ItemizeController(ItemizeInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     *
     * @param id ID of the transaction to itemize
     * @param names list of line item names
     * @param prices list of line item prices in cents
     */
    public void execute(String id, List<String> names, List<Long> prices) {
        final ItemizeInputData itemizeInputData = new ItemizeInputData(id, names, prices);

        interactor.execute(itemizeInputData);
    }

    public void load(String id) {
        interactor.load(id);
    }
}
