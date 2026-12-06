package use_case.itemize_transaction;

import java.util.ArrayList;
import java.util.List;

import entity.LineItem;
import entity.Money;
import entity.Transaction;

/**
 * The interactor for the Itemize Transaction use case.
 */
public class ItemizeInteractor implements ItemizeInputBoundary {
    private final ItemizeDataAccessInterface dataAccess;
    private final ItemizeOutputBoundary presenter;

    /**
     * Creates the interactor.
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
        if (itemizeInputData == null) {
            presenter.prepareFailView("Transaction input can not be empty");
            return;
        }

        final Transaction transaction = findTransaction(itemizeInputData.getTransactionId());
        if (transaction == null) {
            return;
        }

        final List<String> names = itemizeInputData.getNames();
        final List<Long> prices = itemizeInputData.getPrices();
        if (names == null || prices == null || names.size() != prices.size()) {
            presenter.prepareFailView("Names and prices can not be empty and need to match in length");
            return;
        }

        final String currency = transaction.getTotal().getCurrency();
        final List<LineItem> lineItems;
        try {
            lineItems = buildLineItems(names, prices, currency);
        } catch (IllegalArgumentException ex) {
            presenter.prepareFailView(ex.getMessage());
            return;
        }

        final Money itemizedTotal = sumLineItems(lineItems, currency);
        final long excessCents = itemizedTotal.getCents() - transaction.getTotal().getCents();
        if (excessCents > 0) {
            presenter.prepareFailView("Items exceed the total by " + new Money(excessCents, currency));
            return;
        }

        transaction.setLineItems(lineItems);
        dataAccess.save(transaction);

        presenter.prepareSuccessView(buildOutput(transaction, lineItems, itemizedTotal));
    }

    @Override
    public void load(String id) {
        final Transaction transaction = findTransaction(id);
        if (transaction == null) {
            return;
        }
        final List<LineItem> items = transaction.getLineItems();
        final Money itemizedTotal = sumLineItems(items, transaction.getTotal().getCurrency());
        presenter.prepareSuccessView(buildOutput(transaction, items, itemizedTotal));
    }

    private Transaction findTransaction(String id) {
        final String trimmed = id == null ? "" : id.trim();
        if (trimmed.isEmpty()) {
            presenter.prepareFailView("Transaction ID cannot be empty");
            return null;
        }
        final Transaction transaction = dataAccess.get(trimmed);
        if (transaction == null) {
            presenter.prepareFailView("Transaction with ID " + trimmed + " does not exist");
        }
        return transaction;
    }

    private List<LineItem> buildLineItems(List<String> names, List<Long> prices, String currency) {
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

    private ItemizeOutputData buildOutput(Transaction transaction, List<LineItem> items, Money itemizedTotal) {
        final List<ItemizeOutputData.Line> lines = new ArrayList<>();
        for (LineItem item : items) {
            lines.add(new ItemizeOutputData.Line(item.getName(), item.getPrice()));
        }
        return new ItemizeOutputData(transaction.getId(), itemizedTotal,
                transaction.getTotal().subtract(itemizedTotal), lines);
    }
}
