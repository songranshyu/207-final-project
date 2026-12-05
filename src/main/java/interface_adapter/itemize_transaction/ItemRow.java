package interface_adapter.itemize_transaction;

/**
 * One row of the items table, as text.
 *
 * @param name the item name
 * @param displayPrice the price as shown in the table, like $5.00
 * @param plainPrice the price as a plain number for the edit field, like 5.00
 */
public record ItemRow(String name, String displayPrice, String plainPrice) {
}
