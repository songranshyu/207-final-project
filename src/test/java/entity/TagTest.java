package entity;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Tag entity.
 */
class TagTest {

    @Test
    void testConstructorAndGetters() {
        Tag tag = new Tag("Groceries");

        assertEquals("Groceries", tag.getName());
        assertEquals("groceries", tag.getNormalizedName());
    }

    @Test
    void testTrimAndNormalization() {
        Tag tag = new Tag("  GROCERIES  ");

        assertEquals("GROCERIES", tag.getName());
        assertEquals("groceries", tag.getNormalizedName());
    }

    @Test
    void testEmptyTagRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Tag(""));

        assertThrows(IllegalArgumentException.class,
                () -> new Tag("   "));
    }

    @Test
    void testNullTagRejected() {
        assertThrows(NullPointerException.class,
                () -> new Tag(null));
    }

    @Test
    void testEqualsSameTag() {
        Tag first = new Tag("Groceries");
        Tag second = new Tag("groceries ");

        assertEquals(first, second);
        assertTrue(first.equals(first));
    }

    @Test
    void testEqualsDifferentTag() {
        Tag groceries = new Tag("Groceries");
        Tag shopping = new Tag("Shopping");

        assertNotEquals(groceries, shopping);
    }

    @Test
    void testEqualsOtherObjects() {
        Tag tag = new Tag("Groceries");

        assertFalse(tag.equals(null));
        assertFalse(tag.equals("Groceries"));
    }

    @Test
    void testHashCode() {
        Tag first = new Tag("Groceries");
        Tag second = new Tag("groceries ");

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void testHashSetDuplicates() {
        Set<Tag> tags = new HashSet<>();

        tags.add(new Tag("Groceries"));
        tags.add(new Tag("groceries "));
        tags.add(new Tag("GROCERIES"));
        tags.add(new Tag("Shopping"));

        assertEquals(2, tags.size());
    }

    @Test
    void testToString() {
        Tag tag = new Tag("Groceries");

        assertEquals("Groceries", tag.toString());
    }
}
