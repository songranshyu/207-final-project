package app;

import java.time.LocalDate;

import data_access.JsonTransactionRepository;
import entity.Money;
import entity.Tag;
import entity.Transaction;

/** Fills an empty repository with the team's demo transactions. */
public final class SampleData {
    private static final String CURRENCY = "CAD";
    private static final long GROCERY_CENTS = 12000;
    private static final long COFFEE_CENTS = 1499;

    private SampleData() {
    }

    /**
     * Adds the demo transactions, but only when the repository has none yet.
     *
     * @param repository the repository to fill
     */
    public static void seedIfEmpty(JsonTransactionRepository repository) {
        if (!repository.findAll().isEmpty()) {
            return;
        }
        final Transaction grocery = new Transaction("demo-1", LocalDate.now().minusDays(2),
                "Superstore", new Money(GROCERY_CENTS, CURRENCY));
        grocery.addTag(new Tag("Groceries"));
        grocery.setDescription("Weekly groceries");
        repository.save(grocery);

        repository.save(new Transaction("demo-2", LocalDate.now().minusDays(1),
                "Coffee Shop", new Money(COFFEE_CENTS, CURRENCY)));
    }
}
