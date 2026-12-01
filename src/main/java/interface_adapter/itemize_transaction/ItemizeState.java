package interface_adapter.itemize_transaction;

public class ItemizeState {
    private String transactionId = "";

    private String itemizedTotal = "0.00";
    private String remaining = "0.00";
    private String errorMessage = "";

    public ItemizeState() {
    }

    public ItemizeState(ItemizeState copy) {
        transactionId = copy.transactionId;
        itemizedTotal = copy.itemizedTotal;
        remaining = copy.remaining;
        errorMessage = copy.errorMessage;
    }

    public String getTransactionId() {return transactionId; }

    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public void setItemizedTotal(String itemizedTotal) { this.itemizedTotal = itemizedTotal; }

    public void setRemaining(String remaining) { this.remaining = remaining; }

    public String getItemizedTotal() { return itemizedTotal; }

    public String getRemaining() { return remaining; }

    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getErrorMessage() { return errorMessage;}
}