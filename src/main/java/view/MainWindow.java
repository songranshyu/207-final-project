package view;

import entity.Tag;
import entity.Transaction;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Main transaction list and navigation hub. */
public final class MainWindow extends JFrame {
    private static final int WINDOW_WIDTH = 850;
    private static final int WINDOW_HEIGHT = 500;
    private static final int DIALOG_WIDTH = 570;
    private static final int DIALOG_HEIGHT = 390;
    private static final int GAP = 8;
    private static final int ITEMIZE_DIALOG_WIDTH = 760;
    private static final int ITEMIZE_DIALOG_HEIGHT = 200;
    private final JButton itemizeButton = new JButton("Itemize (not connected)");
    private Function<Transaction, JPanel> itemizeEditorFactory;


    private final Supplier<List<Transaction>> transactionSource;
    private final Function<Transaction, JPanel> editorFactory;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Store", "Amount", "Tags"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel status = new JLabel(" ");
    private List<Transaction> displayed = List.of();

    public MainWindow(Supplier<List<Transaction>> transactionSource,
                      Function<Transaction, JPanel> editorFactory,
                      Supplier<JPanel> reportFactory) {
        super("Bookkeeping App");
        this.transactionSource = transactionSource;
        this.editorFactory = editorFactory;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(GAP, GAP));

        add(new JLabel("Transactions (newest first)"), BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton edit = new JButton("Tag and Describe");
        edit.addActionListener(event -> openEditor());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(event -> refresh());
        JButton sync = new JButton("Sync (not connected)");
        //JButton itemize = new JButton("Itemize (not connected)");
        itemizeButton.setEnabled(false);          // was itemize.setEnabled(false);
        itemizeButton.addActionListener(event -> openItemize());   // new line
        JButton report = new JButton("Report");
        sync.setEnabled(false);
        report.addActionListener(event -> new FlowLayout(FlowLayout.LEFT));
        //itemize.setEnabled(false);
        report.setEnabled(false);


        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(edit);
        buttons.add(refresh);
        buttons.add(sync);
        buttons.add(itemizeButton);               // was buttons.add(itemize);
        buttons.add(report);
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
        refresh();
    }

    private void openReport(Supplier<JPanel> reportFactory) {
        JDialog dialog = new JDialog(this, "Spending Report", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(reportFactory.get());
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openEditor() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction first.");
            return;
        }

        Transaction transaction = displayed.get(row);
        JDialog dialog = new JDialog(this, "Tag and Describe", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout());
        content.add(editorFactory.apply(transaction), BorderLayout.CENTER);
        JButton back = new JButton("Back to List");
        back.addActionListener(event -> dialog.dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(back);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refresh();
    }

    /**
     * Connects the Itemize screen and enables its button.
     *
     * @param factory builds the Itemize panel for the selected transaction
     */
    public void setItemizeEditor(Function<Transaction, JPanel> factory) {
        this.itemizeEditorFactory = factory;
        itemizeButton.setText("Itemize");
        itemizeButton.setEnabled(true);
    }

    private void openItemize() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction first.");
            return;
        }

        Transaction transaction = displayed.get(row);
        JDialog dialog = new JDialog(this, "Itemize Transaction", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout());
        content.add(itemizeEditorFactory.apply(transaction), BorderLayout.CENTER);
        JButton back = new JButton("Back to List");
        back.addActionListener(event -> dialog.dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(back);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setSize(ITEMIZE_DIALOG_WIDTH, ITEMIZE_DIALOG_HEIGHT);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refresh();
    }

    public void refresh() {
        displayed = new ArrayList<>(transactionSource.get());
        displayed.sort(Comparator.comparing(Transaction::getDate).reversed());
        tableModel.setRowCount(0);
        for (Transaction transaction : displayed) {
            String tags = transaction.getTags().stream()
                    .map(Tag::getName)
                    .collect(Collectors.joining(", "));
            tableModel.addRow(new Object[]{transaction.getDate(), transaction.getStoreName(),
                    transaction.getTotal(), tags});
        }
        status.setText(displayed.isEmpty()
                ? "No transactions yet."
                : displayed.size() + " transaction(s) shown");
    }
}

