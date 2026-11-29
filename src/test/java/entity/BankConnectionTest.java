package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BankConnectionTest {

    private static final String TOKEN = "access-sandbox-test-token";

    @Test
    void newConnectionStoresTheTokenAndHasNoCursor() {
        final BankConnection connection = new BankConnection(TOKEN);

        assertEquals(TOKEN, connection.getAccessToken());
        assertNull(connection.getCursor());
    }

    @Test
    void advanceCursorKeepsTheLatestCursor() {
        final BankConnection connection = new BankConnection(TOKEN);

        connection.advanceCursor("cursor-1");
        connection.advanceCursor("cursor-2");

        assertEquals("cursor-2", connection.getCursor());
    }

    @Test
    void emptyCursorIsRejectedAndTheOldCursorIsKept() {
        final BankConnection connection = new BankConnection(TOKEN);
        connection.advanceCursor("cursor-1");

        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor(null));
        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor(""));
        assertThrows(IllegalArgumentException.class, () -> connection.advanceCursor("   "));

        assertEquals("cursor-1", connection.getCursor());
    }

    @Test
    void blankAccessTokenIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new BankConnection(null));
        assertThrows(IllegalArgumentException.class, () -> new BankConnection(""));
        assertThrows(IllegalArgumentException.class, () -> new BankConnection("   "));
    }

    @Test
    void toStringShowsTheCursorButHidesTheAccessToken() {
        final BankConnection connection = new BankConnection(TOKEN);
        connection.advanceCursor("cursor-1");

        final String text = connection.toString();

        assertFalse(text.contains(TOKEN));
        assertTrue(text.contains("cursor-1"));
    }
}
