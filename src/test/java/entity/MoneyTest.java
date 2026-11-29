package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Money entity.
 */
class MoneyTest {

    @Test
    void testConstructorAndGetters() {
        Money money = new Money(1234, " cad ");

        assertEquals(1234L, money.getCents());
        assertEquals("CAD", money.getCurrency());
        assertEquals("$12.34", money.toString());
    }

    @Test
    void testMoneyAddition() {
        Money first = new Money(1000, "CAD");
        Money second = new Money(500, "CAD");

        Money result = first.add(second);

        assertEquals(1500L, result.getCents());
        assertEquals("CAD", result.getCurrency());

        // Money is immutable.
        assertEquals(1000L, first.getCents());
    }

    @Test
    void testMoneySubtraction() {
        Money first = new Money(1000, "CAD");
        Money second = new Money(300, "CAD");

        Money result = first.subtract(second);

        assertEquals(700L, result.getCents());
    }

    @Test
    void testDifferentCurrencies() {
        Money cad = new Money(1000, "CAD");
        Money usd = new Money(500, "USD");

        assertThrows(IllegalArgumentException.class,
                () -> cad.add(usd));

        assertThrows(IllegalArgumentException.class,
                () -> cad.subtract(usd));
    }

    @Test
    void testNullMoney() {
        Money money = new Money(1000, "CAD");

        assertThrows(NullPointerException.class,
                () -> money.add(null));

        assertThrows(NullPointerException.class,
                () -> money.subtract(null));
    }

    @Test
    void testInvalidCurrency() {
        assertThrows(NullPointerException.class,
                () -> new Money(100, null));

        assertThrows(IllegalArgumentException.class,
                () -> new Money(100, "INVALID"));
    }

    @Test
    void testPositiveAndNegativeFormatting() {
        Money positive = new Money(1234, "CAD");
        Money negative = new Money(-1234, "CAD");
        Money usd = new Money(1234, "USD");
        Money negativeUsd = new Money(-5, "USD");

        assertEquals("$12.34", positive.toString());
        assertEquals("-$12.34", negative.toString());
        assertEquals("USD 12.34", usd.toString());
        assertEquals("-USD 0.05", negativeUsd.toString());
    }

    @Test
    void testEquals() {
        Money first = new Money(1000, "CAD");
        Money same = new Money(1000, "CAD");
        Money differentAmount = new Money(2000, "CAD");
        Money differentCurrency = new Money(1000, "USD");

        assertTrue(first.equals(first));
        assertEquals(first, same);
        assertNotEquals(first, differentAmount);
        assertNotEquals(first, differentCurrency);
        assertFalse(first.equals(null));
        assertFalse(first.equals("Not Money"));
    }

    @Test
    void testHashCode() {
        Money first = new Money(1000, "CAD");
        Money second = new Money(1000, "CAD");

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void testAdditionOverflow() {
        Money maximum = new Money(Long.MAX_VALUE, "CAD");
        Money oneCent = new Money(1, "CAD");

        assertThrows(ArithmeticException.class,
                () -> maximum.add(oneCent));
    }

    @Test
    void testSubtractionOverflow() {
        Money minimum = new Money(Long.MIN_VALUE, "CAD");
        Money oneCent = new Money(1, "CAD");

        assertThrows(ArithmeticException.class,
                () -> minimum.subtract(oneCent));
    }
}
