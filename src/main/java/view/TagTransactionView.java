package view;

import entity.Tag;
import entity.Transaction;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionState;
import interface_adapter.tag_transaction.TagTransactionViewModel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Swing view for editing transaction tags and descriptions.
 */
public final class TagTransactionView extends JPanel {

    private static final int GAP = 8;
    private static final int TEXT_ROWS = 5;
    private static final int TEXT_COLUMNS = 30;
    private static final int MAX_SUGGESTIONS = 5;

    private final String transactionId;
    private final TagTransactionController controller;
    private final List<String> existingTagNames;

    private final JTextField tagsField =
            new JTextField(TEXT_COLUMNS);

    private final JTextArea descriptionArea =
            new JTextArea(TEXT_ROWS, TEXT_COLUMNS);

    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultListModel<String> suggestionModel =
            new DefaultListModel<>();

    private final JList<String> suggestionList =
            new JList<>(suggestionModel);

    /**
     * Creates the tag editing view.
     *
     * @param transaction transaction being edited
     * @param controller use case controller
     * @param viewModel view model
     * @param existingTagNames tags already used in the app
     */
    public TagTransactionView(
            Transaction transaction,
            TagTransactionController controller,
            TagTransactionViewModel viewModel,
            List<String> existingTagNames) {

        Objects.requireNonNull(transaction);
        this.controller = Objects.requireNonNull(controller);
        Objects.requireNonNull(viewModel);
        this.existingTagNames = List.copyOf(existingTagNames);
        this.transactionId = transaction.getId();

        setLayout(new BorderLayout(GAP, GAP));

        JLabel title = new JLabel(
                "Edit Transaction: " + transaction.getStoreName());
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(
                new GridLayout(0, 1, GAP, GAP));

        form.add(new JLabel("Tags (separate with commas):"));

        String currentTags = transaction.getTags()
                .stream()
                .map(Tag::getName)
                .collect(Collectors.joining(", "));

        tagsField.setText(currentTags);
        form.add(tagsField);

        // Autocomplete suggestions.
        form.add(new JLabel("Existing tag suggestions:"));

        suggestionList.setVisibleRowCount(3);
        suggestionList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    useSelectedSuggestion();
                }
            }
        });

        JButton useSuggestion =
                new JButton("Use Selected Tag");

        useSuggestion.addActionListener(
                event -> useSelectedSuggestion());

        JPanel suggestionPanel = new JPanel(
                new BorderLayout(GAP, GAP));

        suggestionPanel.add(
                new JScrollPane(suggestionList),
                BorderLayout.CENTER);

        suggestionPanel.add(
                useSuggestion,
                BorderLayout.EAST);

        form.add(suggestionPanel);

        tagsField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        updateSuggestions();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        updateSuggestions();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        updateSuggestions();
                    }
                });

        form.add(new JLabel(
                "Description (max 200 characters):"));

        descriptionArea.setText(transaction.getDescription());
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        form.add(new JScrollPane(descriptionArea));

        add(form, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(
                event -> saveChanges());

        bottomPanel.add(statusLabel, BorderLayout.CENTER);
        bottomPanel.add(saveButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        viewModel.addPropertyChangeListener(event -> {
            if (TagTransactionViewModel.STATE_PROPERTY.equals(
                    event.getPropertyName())) {

                TagTransactionState state = viewModel.getState();

                if (state.isSuccess()
                        && transactionId.equals(
                        state.getTransactionId())) {

                    tagsField.setText(
                            String.join(", ", state.getTagNames()));

                    descriptionArea.setText(
                            state.getDescription());

                    statusLabel.setText("Saved successfully!");
                }
                else if (state.getErrorMessage() != null) {
                    statusLabel.setText(
                            "Error: " + state.getErrorMessage());
                }
            }
        });

        updateSuggestions();
    }

    /**
     * Filters existing tags based on the current input.
     */
    private void updateSuggestions() {
        suggestionModel.clear();

        String text = tagsField.getText();
        int lastComma = text.lastIndexOf(',');

        String currentTag = text.substring(lastComma + 1)
                .trim()
                .toLowerCase(Locale.ROOT);

        if (currentTag.isEmpty()) {
            return;
        }

        for (String tagName : existingTagNames) {
            if (tagName.toLowerCase(Locale.ROOT)
                    .startsWith(currentTag)) {

                suggestionModel.addElement(tagName);

                if (suggestionModel.size() >= MAX_SUGGESTIONS) {
                    break;
                }
            }
        }
    }

    /**
     * Replaces the currently typed tag with a suggestion.
     */
    private void useSelectedSuggestion() {
        String selected = suggestionList.getSelectedValue();

        if (selected == null) {
            return;
        }

        String text = tagsField.getText();
        int lastComma = text.lastIndexOf(',');

        String prefix = lastComma < 0
                ? ""
                : text.substring(0, lastComma + 1) + " ";

        tagsField.setText(prefix + selected);
        tagsField.requestFocusInWindow();
    }

    /**
     * Sends the edited values to the controller.
     */
    private void saveChanges() {
        String text = tagsField.getText();

        List<String> tagNames;

        if (text.isBlank()) {
            tagNames = List.of();
        }
        else {
            tagNames = Arrays.asList(text.split(",", -1));
        }

        controller.execute(
                transactionId,
                tagNames,
                descriptionArea.getText());
    }
}
