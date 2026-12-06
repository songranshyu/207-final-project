package view;

import entity.Tag;
import entity.Transaction;
import interface_adapter.tag_transaction.TagTransactionController;
import interface_adapter.tag_transaction.TagTransactionState;
import interface_adapter.tag_transaction.TagTransactionViewModel;

import java.awt.BorderLayout;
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
    private static final int SUGGESTION_ROWS = 3;
    private static final int MAX_SUGGESTIONS = 5;

    private final String transactionId;
    private final TagTransactionController controller;
    private final List<String> existingTagNames;
    private final JTextField tagsField = new JTextField(TEXT_COLUMNS);
    private final JTextArea descriptionArea = new JTextArea(TEXT_ROWS, TEXT_COLUMNS);
    private final JLabel statusLabel = new JLabel(" ");
    private final DefaultListModel<String> suggestionModel = new DefaultListModel<>();
    private final JList<String> suggestionList = new JList<>(suggestionModel);

    /**
     * Creates the tag editing view and attaches the event handlers.
     */
    public TagTransactionView(Transaction transaction,
                              TagTransactionController controller,
                              TagTransactionViewModel viewModel,
                              List<String> existingTagNames) {
        Objects.requireNonNull(transaction);
        this.controller = Objects.requireNonNull(controller);
        Objects.requireNonNull(viewModel);
        this.existingTagNames = List.copyOf(existingTagNames);
        this.transactionId = transaction.getId();

        setLayout(new BorderLayout(GAP, GAP));
        add(new JLabel("Edit Transaction: " + transaction.getStoreName()), BorderLayout.NORTH);
        add(buildForm(transaction), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        configureSuggestionListeners();
        observeViewModel(viewModel);
        updateSuggestions();
    }

    /**
     * Keeps the description area flexible instead of making every row the same height.
     */
    private JPanel buildForm(Transaction transaction) {
        JPanel form = new JPanel(new BorderLayout(GAP, GAP));
        form.add(buildTagsSection(transaction), BorderLayout.NORTH);
        form.add(buildDescriptionSection(transaction), BorderLayout.CENTER);
        return form;
    }

    private JPanel buildTagsSection(Transaction transaction) {
        JPanel section = new JPanel(new BorderLayout(GAP, GAP));
        JPanel input = new JPanel(new BorderLayout(GAP, GAP));
        input.add(new JLabel("Tags (separate with commas):"), BorderLayout.NORTH);
        tagsField.setText(transaction.getTags().stream()
                .map(Tag::getName)
                .collect(Collectors.joining(", ")));
        input.add(tagsField, BorderLayout.CENTER);
        section.add(input, BorderLayout.NORTH);

        suggestionList.setVisibleRowCount(SUGGESTION_ROWS);
        suggestionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel suggestionRow = new JPanel(new BorderLayout(GAP, GAP));
        suggestionRow.add(new JScrollPane(suggestionList), BorderLayout.CENTER);
        JButton useSuggestion = new JButton("Use Selected Tag");
        useSuggestion.addActionListener(event -> useSelectedSuggestion());
        suggestionRow.add(useSuggestion, BorderLayout.EAST);

        JPanel suggestionSection = new JPanel(new BorderLayout(GAP, GAP));
        suggestionSection.add(new JLabel("Existing tag suggestions:"), BorderLayout.NORTH);
        suggestionSection.add(suggestionRow, BorderLayout.CENTER);
        section.add(suggestionSection, BorderLayout.CENTER);
        return section;
    }

    private JPanel buildDescriptionSection(Transaction transaction) {
        JPanel section = new JPanel(new BorderLayout(GAP, GAP));
        section.add(new JLabel("Description (max " + Transaction.MAX_DESCRIPTION_LENGTH
                + " characters):"), BorderLayout.NORTH);
        descriptionArea.setText(transaction.getDescription());
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        section.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
        return section;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(GAP, GAP));
        JButton saveButton = new JButton("Save Changes");
        saveButton.addActionListener(event -> saveChanges());
        footer.add(statusLabel, BorderLayout.CENTER);
        footer.add(saveButton, BorderLayout.EAST);
        return footer;
    }

    private void configureSuggestionListeners() {
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    useSelectedSuggestion();
                }
            }
        });
        tagsField.getDocument().addDocumentListener(new DocumentListener() {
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
    }

    private void observeViewModel(TagTransactionViewModel viewModel) {
        viewModel.addPropertyChangeListener(event -> {
            if (!TagTransactionViewModel.STATE_PROPERTY.equals(event.getPropertyName())) {
                return;
            }
            TagTransactionState state = viewModel.getState();
            if (state.isSuccess() && transactionId.equals(state.getTransactionId())) {
                tagsField.setText(String.join(", ", state.getTagNames()));
                descriptionArea.setText(state.getDescription());
                statusLabel.setText("Saved successfully!");
            } else if (state.getErrorMessage() != null) {
                statusLabel.setText("Error: " + state.getErrorMessage());
            }
        });
    }

    /**
     * Filters existing tags based on the token after the last comma.
     */
    private void updateSuggestions() {
        suggestionModel.clear();
        String text = tagsField.getText();
        int lastComma = text.lastIndexOf(',');
        String currentTag = text.substring(lastComma + 1).trim().toLowerCase(Locale.ROOT);
        if (currentTag.isEmpty()) {
            return;
        }
        for (String tagName : existingTagNames) {
            if (tagName.toLowerCase(Locale.ROOT).startsWith(currentTag)) {
                suggestionModel.addElement(tagName);
                if (suggestionModel.size() >= MAX_SUGGESTIONS) {
                    break;
                }
            }
        }
    }

    /**
     * Replaces the current tag token with the selected suggestion.
     */
    private void useSelectedSuggestion() {
        String selected = suggestionList.getSelectedValue();
        if (selected == null) {
            return;
        }
        String text = tagsField.getText();
        int lastComma = text.lastIndexOf(',');
        String prefix = lastComma < 0 ? "" : text.substring(0, lastComma + 1) + " ";
        tagsField.setText(prefix + selected);
        tagsField.requestFocusInWindow();
    }

    /**
     * Ignores blank tokens, including a trailing comma, before saving.
     */
    private void saveChanges() {
        List<String> tagNames = Arrays.stream(tagsField.getText().split(","))
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
        controller.execute(transactionId, tagNames, descriptionArea.getText());
    }
}
