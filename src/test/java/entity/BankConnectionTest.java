package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BankConnectionTest {

    private static final String TOKEN = "access-sandbox-test-token";
    private static final String BANK = "First Platypus Bank";

    @Test
    void newConnectionStoresDetailsAndHasNoCursor() {
        final BankConnection connection = new BankConnection(TOKEN, BANK);

        assertEquals(TOKEN, connection.getAccessToken());
        assertEquals(BANK, connection.getBankName());
        assertNull(connection.getCursor());
    }

    @Test
    void advanceCursorKeepsTheLatestCursor() {
        final BankConnection connection = new BankConnection(TOKEN, BANK);

        connection.advanceCursor("cursor-1");
        connection.advanceCursor("cursor-2");

        assertEquals("cursor-2", connection.getCursor());
    }

    @Test
    void emptyCursorIsRejectedAndTheOldCursorIsKept() {
        final BankConnection connection = new BankConnection(TOKEN, BANK);
        connection.advanceCursor("cursor-1");

        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor(null));
        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor(""));
        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor("   "));

        assertEquals("cursor-1", connection.getCursor());
    }

    @Test
    void blankAccessTokenOrBankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new BankConnection(null, BANK));
        assertThrows(IllegalArgumentException.class, () -> new BankConnection("   ", BANK));
        assertThrows(IllegalArgumentException.class, () -> new BankConnection(TOKEN, ""));
    }

    @Test
    void toStringShowsBankAndCursorButHidesTheAccessToken() {
        final BankConnection connection = new BankConnection(TOKEN, BANK);
        connection.advanceCursor("cursor-1");

        final String text = connection.toString();

        assertFalse(text.contains(TOKEN));
        assertTrue(text.contains(BANK));
        assertTrue(text.contains("cursor-1"));
    }
}
