package view;

import javax.swing.*;
import java.awt.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import interface_adapter.itemize_transaction.ItemRow;
import interface_adapter.itemize_transaction.ItemizeController;
import interface_adapter.itemize_transaction.ItemizeState;
import interface_adapter.itemize_transaction.ItemizeViewModel;

public class ItemizeView extends JPanel implements PropertyChangeListener {

    private static final int ID_FIELD_WIDTH = 8;
    private static final int NAME_FIELD_WIDTH = 12;
    private static final int PRICE_FIELD_WIDTH = 8;
    private static final int GAP = 8;
    private static final String ADD_TEXT = "Add Item";
    private static final String UPDATE_TEXT = "Update Item";

    private ItemizeController controller;
    private List<ItemRow> items = new ArrayList<>();

    private final JTextField transactionIdField = new JTextField(ID_FIELD_WIDTH);
    private final JTextField itemNameField = new JTextField(NAME_FIELD_WIDTH);
    private final JTextField itemPriceField = new JTextField(PRICE_FIELD_WIDTH);
    private final JButton saveButton = new JButton(ADD_TEXT);
    private final JButton removeButton = new JButton("Remove Item");
    private final JButton newButton = new JButton("New Item");
    private final JLabel errorLabel = new JLabel();
    private final JLabel noticeLabel = new JLabel();

    private final JLabel itemizedTotalLabel = new JLabel("$0.00");
    private final JLabel remainingLabel = new JLabel("0.00");

    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Item", "Price"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ItemizeView(ItemizeViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);

        final JPanel form = new JPanel(new FlowLayout());
        form.add(new JLabel("Transaction ID"));
        form.add(transactionIdField);
        form.add(new JLabel("Item name"));
        form.add(itemNameField);
        form.add(new JLabel("Price"));
        form.add(itemPriceField);
        form.add(saveButton);
        form.add(removeButton);
        form.add(newButton);

        final JPanel summary = new JPanel(new FlowLayout());
        summary.add(new JLabel("Itemized Total: "));
        summary.add(itemizedTotalLabel);
        summary.add(new JLabel("Remaining: "));
        summary.add(remainingLabel);
        summary.add(noticeLabel);
        summary.add(errorLabel);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        removeButton.setEnabled(false);

        setLayout(new BorderLayout(GAP, GAP));
        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summary, BorderLayout.SOUTH);

        saveButton.addActionListener(event -> onSaveClicked());
        removeButton.addActionListener(event -> onRemoveClicked());
        newButton.addActionListener(event -> clearForm());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }
    public void setController(ItemizeController controller) {
        this.controller = controller;
    }

    public void setNotice(final String notice) {
        noticeLabel.setText(notice == null ? "": notice);
    }

    private void onSaveClicked() {
        final String id = transactionIdField.getText().trim();
        final String itemName = itemNameField.getText().trim();
        final String price = itemPriceField.getText().trim();

        if (id.isEmpty() || itemName.isEmpty() || price.isEmpty()) {
            errorLabel.setText("Error: Transaction ID, item name, and price are required.");
            return;
        }

        final long priceCents;
        try {
            priceCents = toCents(price);
        }
        catch (NumberFormatException | ArithmeticException ex) {
            errorLabel.setText("Invalid dollar amount");
            return;
        }

        final int selected = table.getSelectedRow();
        final List<String> names = new ArrayList<>();
        final List<Long> prices = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (i == selected) {
                names.add(itemName);
                prices.add(priceCents);
            }
            else {
                names.add(items.get(i).name());
                prices.add(toCents(items.get(i).plainPrice()));
            }
        }
        if (selected < 0) {
            names.add(itemName);
            prices.add(priceCents);
        }
        send(id, names, prices);
    }

    private void onRemoveClicked() {
        final int selected = table.getSelectedRow();
        if (selected < 0) {
            return;
        }
        final List<String> names = new ArrayList<>();
        final List<Long> prices = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (i != selected) {
                names.add(items.get(i).name());
                prices.add(toCents(items.get(i).plainPrice()));
            }
        }
        send(transactionIdField.getText().trim(), names, prices);
    }

    private void send(String id, List<String> names, List<Long> prices) {
        errorLabel.setText("");
        if (controller != null) {
            controller.execute(id, names, prices);
        }
    }

    private void onRowSelected() {
        final int row = table.getSelectedRow();
        if (row < 0 || row >= items.size()) {
            itemNameField.setText("");
            itemPriceField.setText("");
            setAddMode();
            return;
        }
        final ItemRow selected = items.get(row);
        itemNameField.setText(selected.name());
        itemPriceField.setText(selected.plainPrice());
        saveButton.setText(UPDATE_TEXT);
        removeButton.setEnabled(true);
    }

    private void setAddMode() {
        saveButton.setText(ADD_TEXT);
        removeButton.setEnabled(false);
    }

    private void clearForm() {
        table.clearSelection();
        itemNameField.setText("");
        itemPriceField.setText("");
        setAddMode();
    }

    private static long toCents(String dollars) {
        return new BigDecimal(dollars).movePointRight(2).longValueExact();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if("state".equals(evt.getPropertyName())) {
            final ItemizeState state = (ItemizeState) evt.getNewValue();
            if (state == null) {
                return;
            }

            if (state.getErrorMessage() != null && !state.getErrorMessage().isEmpty()){
                errorLabel.setText((state.getErrorMessage()));
                return;
            }
            errorLabel.setText("");
            itemizedTotalLabel.setText((state.getItemizedTotal()));
            remainingLabel.setText(state.getRemaining());
            items = new ArrayList<>(state.getItems());
            tableModel.setRowCount(0);
            for (ItemRow row : items) {
                tableModel.addRow(new Object[]{row.name(), row.displayPrice()});
            }
            clearForm();
        }
    }

    public void setTransactionId(String id) {
        transactionIdField.setText(id);
        transactionIdField.setEditable(false);
    }
}