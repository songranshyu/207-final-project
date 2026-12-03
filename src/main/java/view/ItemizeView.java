package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeEvent;
import java.math.BigDecimal;
import java.util.List;

import interface_adapter.itemize_transaction.ItemizeController;
import interface_adapter.itemize_transaction.ItemizeState;
import interface_adapter.itemize_transaction.ItemizeViewModel;

public class ItemizeView extends JPanel implements PropertyChangeListener {

    private ItemizeController controller;
    private final JTextField transactionIdField = new JTextField(15);
    private final JTextField itemNameField = new JTextField(12);
    private final JTextField itemPriceField = new JTextField(12);
    private final JLabel errorLabel = new JLabel();
    private final JLabel noticeLabel = new JLabel();

    private final JLabel itemizedTotalLabel = new JLabel("$0.00");
    private final JLabel remainingLabel = new JLabel("0.00");

    public ItemizeView(ItemizeViewModel viewModel) {
        viewModel.addPropertyChangeListener(this);
        final JButton saveButton = new JButton("Save Items");

        final JLabel title = new JLabel("transaction Screen");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        setLayout(new FlowLayout());
        add(new JLabel("Transaction ID"));
        add(transactionIdField);
        add(new JLabel("Item name"));
        add(itemNameField);
        add(new JLabel("Price"));
        add(itemPriceField);
        add(saveButton);
        add(new JLabel("Itemized Total: "));
        add(itemizedTotalLabel);
        add(new JLabel("Remaining: "));
        add(remainingLabel);
        add(noticeLabel);
        add(errorLabel);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onSaveClicked();
            }
        });
    }
    public void setController(ItemizeController controller) {
        this.controller = controller;
    }

    public void setNotice(final String notice) {
        noticeLabel.setText(notice == null ? "": notice);
    }

    private void onSaveClicked(){
        final String id = transactionIdField.getText().trim();
        final String itemName =itemNameField.getText().trim();
        final String price = itemPriceField.getText().trim();

        if (itemName.isEmpty() || price.isEmpty()) {
            errorLabel.setText("Error: Item name or price is empty. ");
            return;
        }

        final long prices;
        try{
            final BigDecimal dollars = new BigDecimal(price);
            prices = dollars.movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException ex) {
            errorLabel.setText("Invalid dollar amount");
            return;
        }
        errorLabel.setText("");
        if (controller != null) {
            controller.execute(id, List.of(itemName), List.of(prices));
        }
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
            itemNameField.setText("");
            itemPriceField.setText("");
        }
    }

    public void setTransactionId(String id) {
        transactionIdField.setText(id);
    }
}