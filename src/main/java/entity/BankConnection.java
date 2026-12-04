package entity;

/**
 * The connection to the user's bank, and how far it has been synced. The MVP connects one bank.
 *
 * <p>The cursor marks where the last complete sync ended. It starts as null (never synced) and only moves forward
 * after a complete sync, so a sync that fails halfway never makes us skip transactions.
 */
public final class BankConnection {
    private final String accessToken;
    private String cursor;

    /**
     * Creates a connection that has never been synced.
     *
     * @param accessToken the bank's access token; treat it like a password
     * @throws IllegalArgumentException if the access token is null or blank
     */
    public BankConnection(String accessToken) {
        this.accessToken = requireText(accessToken, "Access token");
        this.cursor = null;
    }

    /**
     * Records where a complete sync ended. Call this only after every change from that sync has been saved.
     *
     * @param newCursor the cursor the bank returned at the end of the sync
     * @throws IllegalArgumentException if newCursor is null or blank (the old cursor is kept)
     */
    public void advanceCursor(String newCursor) {
        this.cursor = requireText(newCursor, "Cursor");
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    /**
     * Returns where the last complete sync ended.
     *
     * @return the cursor, or null if this connection has never been synced
     */
    public String getCursor() {
        return this.cursor;
    }

    /**
     * Leaves the access token out, so printing or logging this object never leaks it.
     */
    @Override
    public String toString() {
        return "BankConnection[cursor=%s, accessToken=(hidden)]".formatted(cursor);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value;
    }
}
