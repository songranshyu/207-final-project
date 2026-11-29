package use_case.itemize_transaction;

import java.util.ArrayList;

import entity.Transaction; //chnage
import entity.LineItem;
import entity.Money;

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
        if (itemizeInputData == null) {
            presenter.prepareFailView("Transaction input can not be empty");
            return;
        }

        if (id == null || id.trim().isEmpty()) {
            presenter.prepareFailView("Transaction ID cannot be empty");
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
            return;
        } 
        
        final List<LineItem> lineItems = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            final String itemName = names.get(i);
            final Long priceCents = prices.get(i);
            if (itemName == null || itemName.trim().isEmpty() || priceCents == null) {
                presenter.prepareFailView("Each line item must have a valid name and price");
                return;
            }
            final Money itemPrice = new Money(priceCents, "CAD");
            lineItems.add(new LineItem(itemName, 1, itemPrice, null));
            dataAccess.save(transaction);
        }

    }

}



