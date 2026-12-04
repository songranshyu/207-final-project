package data_access;

import java.util.Locale;
import java.util.Map;

/**
 * Turns Plaid's spending category codes into readable starting tags, for example {@code FOOD_AND_DRINK} into
 * "Food and drink".
 *
 * <p>The map holds Plaid's 18 primary categories from version 2 of its category list, the version
 * {@link PlaidBankGateway} asks for (full list: https://plaid.com/documents/pfc-taxonomy-all.csv). Plaid publishes
 * this list and rarely changes it, so it lives here in code rather than in a separate file. A code that isn't in
 * the map, such as one Plaid adds later, is still made readable: "PET_CARE" becomes "Pet care".
 *
 * <p>The codes are Plaid's, so this class lives in {@code data_access}; the sync use case only ever sees the
 * readable name.
 */
public final class PlaidCategoryTagMap {

    /** Plaid's category code to our tag name. Package-private so the test can check that every code is here. */
    static final Map<String, String> TAG_NAMES = Map.ofEntries(
            Map.entry("INCOME", "Income"),
            Map.entry("LOAN_DISBURSEMENTS", "Loans received"),
            Map.entry("LOAN_PAYMENTS", "Loan payments"),
            Map.entry("TRANSFER_IN", "Transfers in"),
            Map.entry("TRANSFER_OUT", "Transfers out"),
            Map.entry("BANK_FEES", "Bank fees"),
            Map.entry("ENTERTAINMENT", "Entertainment"),
            Map.entry("FOOD_AND_DRINK", "Food and drink"),
            Map.entry("GENERAL_MERCHANDISE", "Shopping"),
            Map.entry("HOME_IMPROVEMENT", "Home improvement"),
            Map.entry("MEDICAL", "Medical"),
            Map.entry("PERSONAL_CARE", "Personal care"),
            Map.entry("GENERAL_SERVICES", "Services"),
            Map.entry("GOVERNMENT_AND_NON_PROFIT", "Government and non-profit"),
            Map.entry("TRANSPORTATION", "Transportation"),
            Map.entry("TRAVEL", "Travel"),
            Map.entry("RENT_AND_UTILITIES", "Rent and utilities"),
            Map.entry("OTHER", "Other"));

    private PlaidCategoryTagMap() {
    }

    /**
     * Returns the readable tag name for one of Plaid's category codes.
     *
     * @param categoryCode Plaid's primary category code, e.g. "FOOD_AND_DRINK"; may be null
     * @return the tag name from the map (e.g. "Food and drink"); for a code that isn't in the map, the code made
     *     readable (e.g. "Pet care"); or null if there is no code, so the transaction gets no starting tag
     */
    public static String toTagName(String categoryCode) {
        if (categoryCode == null || categoryCode.isBlank()) {
            return null;
        }

        final String code = categoryCode.trim().toUpperCase(Locale.ROOT);
        final String tagName = TAG_NAMES.get(code);
        if (tagName != null) {
            return tagName;
        }
        return autoFormat(code);
    }

    /**
     * Makes a code readable: underscores become single spaces, and only the first letter stays upper case.
     *
     * @param code an upper-case code such as "PET_CARE"
     * @return the readable name, e.g. "Pet care", or null if the code has no letters (e.g. "___")
     */
    private static String autoFormat(String code) {
        final String words = code.replace('_', ' ').trim().replaceAll(" +", " ").toLowerCase(Locale.ROOT);
        if (words.isEmpty()) {
            return null;
        }
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }
}
