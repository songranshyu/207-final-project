package interface_adapter.itemize_transaction;

import java.util.ArrayList;
import java.util.List;

public class ItemizeState {
    private String transactionId = "";
    private String itemizedTotal = "0.00";
    private String remaining = "0.00";
    private String errorMessage = "";
    private List<ItemRow> items = new ArrayList<>();

    public ItemizeState() {
    }

    public ItemizeState(ItemizeState copy) {
        transactionId = copy.transactionId;
        itemizedTotal = copy.itemizedTotal;
        remaining = copy.remaining;
        errorMessage = copy.errorMessage;
        items = new ArrayList<>(copy.items);
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getItemizedTotal() {
        return itemizedTotal;
    }

    public void setItemizedTotal(String itemizedTotal) {
        this.itemizedTotal = itemizedTotal;
    }

    public String getRemaining() {
        return remaining;
    }

    public void setRemaining(String remaining) {
        this.remaining = remaining;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<ItemRow> getItems() {
        return items;
    }

    public void setItems(List<ItemRow> items) {
        this.items = new ArrayList<>(items);
    }
}
