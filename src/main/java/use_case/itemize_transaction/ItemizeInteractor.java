package use_case.itemize_transaction;

import java.util.ArrayList;

import entity.Transaction;
import entity.LineItem;
import entity.Money;

import java.util.List;

public class ItemizeInteractor implements ItemizeInputBoundary{
    private final ItemizeDataAccessInterface dataAccess;
    private final ItemizeOutputBoundary presenter;

    /**
     *
     * @param itemizeDataAccessInterface data access interface of itemize transaction
     * @param itemizeOutputBoundary output boundary of itemize transaction
     */
    public ItemizeInteractor(ItemizeDataAccessInterface itemizeDataAccessInterface,
                             ItemizeOutputBoundary itemizeOutputBoundary) {
        this.dataAccess = itemizeDataAccessInterface;
        this.presenter = itemizeOutputBoundary;
    }

    @Override
    public void execute(ItemizeInputData itemizeInputData) {
        // making sure the input is valid
        if (itemizeInputData == null) {
            presenter.prepareFailView("Transaction input can not be empty");
            return;
        }

        final String id = itemizeInputData.getTransactionId();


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

        final Transaction transaction = dataAccess.get(id.trim()); //change when transaction class is here
        if (transaction == null) {
            presenter.prepareFailView("Transaction with ID " + id + "doesn't not exist");
            return;
        } 

        final String currency = transaction.getTotal().getCurrency();
        final List<LineItem> lineItems = new ArrayList<>();

        for (int i = 0; i < names.size(); i++) {
            final String itemName = names.get(i);
            final Long priceCents = prices.get(i);
            if (itemName == null || itemName.trim().isEmpty() || priceCents == null) {
                presenter.prepareFailView("Each line item must have a valid name and price");
                return;
            }
            try {
                lineItems.add(new LineItem(itemName.trim(), 1, new Money(priceCents, currency), null));
            }
            catch (IllegalArgumentException ex) {
                presenter.prepareFailView(ex.getMessage());
                return;
            }

            Money itemPrice = new Money(0, currency);
            for (LineItem item : lineItems) {
                itemPrice = itemPrice.add(new Money(item.getPrice().getCents() * item.getQuantity(), currency));
            }

            if (itemPrice.getCents() > transaction.getTotal().getCents()) {
                presenter.prepareFailView("Line items total exceeds the transaction total");
                return;
            }

            transaction.setLineItems(lineItems);
            dataAccess.save(transaction);

            presenter.prepareSuccessView(new ItemizeOutputData(transaction.getId(), itemPrice, transaction.getTotal().subtract(itemPrice)));
        }

    }

}



