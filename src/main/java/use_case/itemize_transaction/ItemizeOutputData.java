package use_case.itemize_transaction;
//need to change / come back when money class r made
import entity.Money;

import java.util.List;

/**
 * Output Data for the Itemize Transaction Use Case
 */
public class ItemizeOutputData {

    private final String transactionId;
    private final Money itemizedTotal;
    private final Money remaining;
    private final List<Line> items;

    /***
     * ItemizeOutputData instance
     *
     * @param transactionId the ID of the itemize transaction
     * @param itemizedTotal the total amount in line items
     * @param remaining the remain amount that are not in line item
     * @param items the saved items, in order
     */

    public ItemizeOutputData(String transactionId, Money itemizedTotal, Money remaining, List<Line> items) {
        this.transactionId = transactionId;
        this.itemizedTotal = itemizedTotal;
        this.remaining = remaining;
        this.items = List.copyOf(items);
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getItemizedTotal() {
        return itemizedTotal;
    }

    public Money getRemaining() {
        return  remaining;
    }

    public List<Line> getItems() {
        return items;
    }

    /**
     * Each line have one saved item
     *
     * @param name the item name
     * @param price the item price
     */
    public record Line(String name, Money price) {
    }
}
