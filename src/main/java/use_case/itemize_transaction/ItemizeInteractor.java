package use_case.itemize_transaction;

import entity.Transaction; //chnage
import entity.LineItem;
import java.util.List;


public class ItemizeInteractor implements ItemizeInputBoundary{
    private final ItemizeDataAccessInterface dataAccess;
    private final ItemizeOutputBoundary presenter;
    private final Transaction transaction;

    /**
     *
     * @param itemizeDataAccessInterface data access interface of itemize transaction
     * @param itemizeOutputBoundary output boundary of itemize transaction
     * @param transaction transaction
     */
    public ItemizeInteractor(ItemizeDataAccessInterface itemizeDataAccessInterface,
                             ItemizeOutputBoundary itemizeOutputBoundary,
                             Transaction transaction) {
        this.dataAccess = itemizeDataAccessInterface;
        this.presenter = itemizeOutputBoundary;
        this.transaction = transaction;
    }

    @Override
    public void execute(ItemizeInputData itemizeInputData) {
        final String id = itemizeInputData.getTransactionId();
        // making sure the input is valid
        if (itemizeInputData == null || id == null || id.isEmpty()) {
            presenter.prepareFailView("Transaction ID can not be empty");
            return;
        }
        final List<String> names = itemizeInputData.getNames();
        final List<Long> prices = itemizeInputData.getPrices();
        if (names == null || prices == null || names.size() != prices.size()) {
            presenter.prepareFailView("Names and prices can not be empty and need to match in length");
            return;
        }
        final Transaction transaction = dataAccess.get(id); //change when transaction class is here
        if (transaction == null) {
            presenter.prepareFailView("Transaction with ID " + id + "doesn't not exist");
        } else {

        }

    }

}



