package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Tests turning Plaid's category codes into readable starting tags.
 */
class PlaidCategoryTagMapTest {

    @Test
    void knownCodeGetsItsReadableName() {
        assertEquals("Food and drink", PlaidCategoryTagMap.toTagName("FOOD_AND_DRINK"));
    }

    @Test
    void someCodesGetFriendlierNamesThanTheCode() {
        assertEquals("Shopping", PlaidCategoryTagMap.toTagName("GENERAL_MERCHANDISE"));
        assertEquals("Services", PlaidCategoryTagMap.toTagName("GENERAL_SERVICES"));
        assertEquals("Loans received", PlaidCategoryTagMap.toTagName("LOAN_DISBURSEMENTS"));
    }

    @Test
    void unknownCodeIsMadeReadable() {
        assertEquals("Pet care", PlaidCategoryTagMap.toTagName("PET_CARE"));
        assertEquals("Crypto", PlaidCategoryTagMap.toTagName("CRYPTO"));
        assertEquals("Pet care", PlaidCategoryTagMap.toTagName("PET__CARE_"));
    }

    @Test
    void codeIsMatchedWhateverItsCaseOrSurroundingSpaces() {
        assertEquals("Food and drink", PlaidCategoryTagMap.toTagName("  food_and_drink "));
    }

    @Test
    void noCodeMeansNoTag() {
        assertNull(PlaidCategoryTagMap.toTagName(null));
        assertNull(PlaidCategoryTagMap.toTagName(""));
        assertNull(PlaidCategoryTagMap.toTagName("   "));
        assertNull(PlaidCategoryTagMap.toTagName("___"));
    }

    @Test
    void mapHasExactlyPlaidsVersionTwoPrimaryCategories() {
        // From https://plaid.com/documents/pfc-taxonomy-all.csv (the "PFCv2 Primary" column).
        final Set<String> plaidV2Primaries = Set.of(
                "INCOME", "LOAN_DISBURSEMENTS", "LOAN_PAYMENTS", "TRANSFER_IN", "TRANSFER_OUT", "BANK_FEES",
                "ENTERTAINMENT", "FOOD_AND_DRINK", "GENERAL_MERCHANDISE", "HOME_IMPROVEMENT", "MEDICAL",
                "PERSONAL_CARE", "GENERAL_SERVICES", "GOVERNMENT_AND_NON_PROFIT", "TRANSPORTATION", "TRAVEL",
                "RENT_AND_UTILITIES", "OTHER");

        assertEquals(plaidV2Primaries, PlaidCategoryTagMap.TAG_NAMES.keySet());
    }
}
