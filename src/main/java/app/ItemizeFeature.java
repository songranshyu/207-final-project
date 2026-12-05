package app;

import interface_adapter.itemize_transaction.ItemizeController;
import interface_adapter.itemize_transaction.ItemizePresenter;
import interface_adapter.itemize_transaction.ItemizeViewModel;
import use_case.itemize_transaction.ItemizeDataAccessInterface;
import use_case.itemize_transaction.ItemizeInteractor;
import view.ItemizeView;
import view.MainWindow;
import entity.LineItem;
import entity.Money;
import entity.Transaction;
import interface_adapter.itemize_transaction.ItemizeState;

/** Wires the Itemize use case. */
public final class ItemizeFeature {
    private ItemizeFeature() {
    }

    /**
     * Builds an Itemize screen backed by the given data access.
     *
     * @param dataAccess where transactions are loaded and saved
     * @return the ready-to-show view
     */
    public static ItemizeView create(ItemizeDataAccessInterface dataAccess, String transactionId) {
        final ItemizeViewModel viewModel = new ItemizeViewModel();
        final ItemizePresenter presenter = new ItemizePresenter(viewModel);
        final ItemizeInteractor interactor = new ItemizeInteractor(dataAccess, presenter);
        final ItemizeController controller = new ItemizeController(interactor);

        final ItemizeView view = new ItemizeView(viewModel);
        view.setController(controller);
        view.setTransactionId(transactionId);

        final Transaction transaction = dataAccess.get(transactionId);
        if (transaction != null) {
            final String currency = transaction.getTotal().getCurrency();
            Money itemized = new Money(0, currency);
            for (LineItem item : transaction.getLineItems()) {
                itemized = itemized.add(
                        new Money(item.getPrice().getCents() * item.getQuantity(), currency));
            }

            final ItemizeState state = viewModel.getState();
            state.setTransactionId(transactionId);
            state.setItemizedTotal(itemized.toString());
            state.setRemaining(transaction.getTotal().subtract(itemized).toString());
            viewModel.firePropertyChanged();
        }

        return view;
    }

    /**
     * Connects the Itemize screen to the main window's Itemize button.
     *
     * @param window the main window
     * @param dataAccess where transactions are loaded and saved
     */
    public static void connect(MainWindow window, ItemizeDataAccessInterface dataAccess) {
        window.setItemizeEditor(transaction -> create(dataAccess, transaction.getId()));
    }
}