package use_case.itemize_transaction;

import java.util.ArrayList;

import entity.Transaction;
import entity.LineItem;
import entity.Money;

import java.util.List;
import java.util.Locale;

public class ItemizeInteractor implements ItemizeInputBoundary{
    private static final long CENTS_PER_DOLLAR = 100L;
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
        final String validationError = validateInput(itemizeInputData); 
        if (validationError != null) {
            presenter.prepareFailView(validationError);
            return;
        }

        final String id = itemizeInputData.getTransactionId().trim();

        final Transaction transaction = dataAccess.get(id.trim()); //change when transaction class is here
        if (transaction == null) {
            presenter.prepareFailView("Transaction with ID " + id + "doesn't not exist");
            return;
        } 

        final String currency = transaction.getTotal().getCurrency();
        final List<LineItem> lineItems;
        try {
            lineItems = buildNewLineItem(itemizeInputData.getNames(), itemizeInputData.getPrices(), currency);
        }
        catch (IllegalArgumentException ex) {
            presenter.prepareFailView(ex.getMessage());
            return; 
        }

        final List<LineItem> combinedItems = new ArrayList<>(transaction.getLineItems());
        combinedItems.addAll(lineItems);

        final Money itemizedTotal = sumLineItems(combinedItems, currency);
        final long totalCents = transaction.getTotal().getCents();
        if (itemizedTotal.getCents() > totalCents) {
            final long excessCents = itemizedTotal.getCents() - totalCents;
            presenter.prepareFailView("Items exceed the total by " + formatDollars(excessCents));
            return;
        }

        transaction.setLineItems(combinedItems);
        dataAccess.save(transaction);

        final Money remaining = transaction.getTotal().subtract(itemizedTotal);
        presenter.prepareSuccessView(new ItemizeOutputData(transaction.getId(), itemizedTotal, remaining));
    }

    private String validateInput(ItemizeInputData itemizeInputData) {
        if (itemizeInputData == null) {
            return "Transaction input can not be empty";
        }

        final String id = itemizeInputData.getTransactionId();
        if (id == null || id.trim().isEmpty()) {
            return "Transaction ID cannot be empty";
        }

        final List<String> names = itemizeInputData.getNames();
        final List<Long> prices = itemizeInputData.getPrices();
        if (names == null || prices == null || names.size() != prices.size()) {
            return "Names and prices can not be empty and need to match in length";
        }
        return null;

    }

    private List<LineItem> buildNewLineItem(List<String> names, List<Long> prices, String currency) {
        final List<LineItem> items = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            final String itemName = names.get(i);
            final Long priceCents = prices.get(i);
            if (itemName == null || itemName.trim().isEmpty() || priceCents == null) {
                throw new IllegalArgumentException("Each line item must have a valid name and price");
            }
            items.add(new LineItem(itemName.trim(), 1, new Money(priceCents, currency), null));
        }
        return items;
    }

    private Money sumLineItems(List<LineItem> items, String currency) {
        Money total = new Money(0, currency);
        for (LineItem item : items) {
            final long lineCents = item.getPrice().getCents() * item.getQuantity();
            total = total.add(new Money(lineCents, currency));
        }
        return total;
    }

    private String formatDollars(long cents) {
        return String.format(Locale.US, "$%.2f", (double) cents / CENTS_PER_DOLLAR);
    }

}



