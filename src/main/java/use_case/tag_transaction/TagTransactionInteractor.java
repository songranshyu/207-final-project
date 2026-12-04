package use_case.tag_transaction;

import entity.Tag;
import entity.Transaction;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Handles editing tags and descriptions of transactions.
 */
public final class TagTransactionInteractor implements TagTransactionInputBoundary {
    private final TagTransactionDataAccessInterface dataAccess;
    private final TagTransactionOutputBoundary outputBoundary;

    public TagTransactionInteractor(TagTransactionDataAccessInterface dataAccess,
                                    TagTransactionOutputBoundary outputBoundary) {
        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.outputBoundary = Objects.requireNonNull(outputBoundary);
    }

    @Override
    public void execute(TagTransactionInputData inputData) {
        if (inputData == null
                || inputData.getTransactionId() == null
                || inputData.getTransactionId().isBlank()) {
            outputBoundary.prepareFailView("Invalid transaction ID");
            return;
        }

        Transaction transaction = dataAccess.get(inputData.getTransactionId());
        if (transaction == null) {
            outputBoundary.prepareFailView("Transaction not found");
            return;
        }

        String description = inputData.getDescription() == null
                ? "" : inputData.getDescription();
        if (description.length() > Transaction.MAX_DESCRIPTION_LENGTH) {
            outputBoundary.prepareFailView("Description cannot exceed "
                    + Transaction.MAX_DESCRIPTION_LENGTH + " characters");
            return;
        }

        final Set<Tag> newTags;
        try {
            newTags = buildTags(inputData.getTagNames(), transaction);
        } catch (IllegalArgumentException exception) {
            outputBoundary.prepareFailView(exception.getMessage());
            return;
        }

        if (!saveWithRollback(transaction, newTags, description)) {
            return;
        }
        List<String> savedTagNames = transaction.getTags()
                .stream()
                .map(Tag::getName)
                .toList();
        outputBoundary.prepareSuccessView(new TagTransactionOutputData(
                transaction.getId(), savedTagNames, transaction.getDescription()));
    }

    /**
     * Restores in-memory changes if the repository reports a failed save.
     */
    private boolean saveWithRollback(Transaction transaction, Set<Tag> newTags, String description) {
        String previousDescription = transaction.getDescription();
        Set<Tag> previousTags = new LinkedHashSet<>(transaction.getTags());
        try {
            replaceTags(transaction, newTags);
            transaction.setDescription(description);
            dataAccess.save(transaction);
            return true;
        } catch (RuntimeException exception) {
            replaceTags(transaction, previousTags);
            transaction.setDescription(previousDescription);
            outputBoundary.prepareFailView("Unable to save transaction changes");
            return false;
        }
    }

    private void replaceTags(Transaction transaction, Set<Tag> tags) {
        for (Tag oldTag : transaction.getTags()) {
            transaction.removeTag(oldTag);
        }
        for (Tag tag : tags) {
            transaction.addTag(tag);
        }
    }

    /**
     * Validates tags and reuses existing display names.
     */
    private Set<Tag> buildTags(List<String> tagNames, Transaction transaction) {
        Map<String, Tag> knownTags = new LinkedHashMap<>();
        for (Tag tag : transaction.getTags()) {
            knownTags.putIfAbsent(tag.getNormalizedName(), tag);
        }
        for (Transaction existing : dataAccess.findAll()) {
            for (Tag tag : existing.getTags()) {
                knownTags.putIfAbsent(tag.getNormalizedName(), tag);
            }
        }

        Set<Tag> result = new LinkedHashSet<>();
        for (String name : tagNames) {
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Tag name cannot be empty");
            }
            Tag tag = new Tag(name);
            result.add(knownTags.getOrDefault(tag.getNormalizedName(), tag));
        }
        return result;
    }
}
