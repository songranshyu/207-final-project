package entity;

/**
 * A connection to one bank account, and how far it has been synced.
 *
 * <p>The cursor marks where the last complete sync ended. It starts as null (never synced) and only moves forward
 * after a complete sync, so a sync that fails halfway never makes us skip transactions.
 */
public final class BankConnection {
    private final String accessToken;
    private final String bankName;
    private String cursor;

    /**
     * Creates a connection that has never been synced.
     *
     * @param accessToken the bank's access token; treat it like a password
     * @param bankName the bank's name, e.g. "First Platypus Bank"
     * @throws IllegalArgumentException if either is null or blank
     */
    public BankConnection(String accessToken, String bankName) {
        this.accessToken = requireText(accessToken, "Access token");
        this.bankName = requireText(bankName, "Bank name");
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

    public String getBankName() {
        return this.bankName;
    }

    /**
     * Returns where the last complete sync ended.
     *
     * @return the cursor, or null if this connection has never been synced
     */
    public String getCursor() {
        return this.cursor;
    }

    /** Leaves the access token out, so printing or logging this object never leaks it. */
    @Override
    public String toString() {
        return "BankConnection[bank=%s, cursor=%s, accessToken=(hidden)]".formatted(bankName, cursor);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
        return value;
    }
}
