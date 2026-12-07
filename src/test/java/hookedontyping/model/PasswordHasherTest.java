package hookedontyping.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests hashing and password comparisons.
 *
 * @author Arnav Gandhi
 */
class PasswordHasherTest {

    /** Checks against the known SHA-256 hash of abc. */
    @Test
    void testHash() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223"
                + "b00361a396177a9cb410ff61f20015ad", PasswordHasher.hash("abc"));
    }

    /** Null is not a valid input to hash(). */
    @Test
    void testNullHash() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }

    /** The original password matches its hash. */
    @Test
    void testMatchingPassword() {
        assertTrue(PasswordHasher.matches("fish123", PasswordHasher.hash("fish123")));
    }

    /** Passwords are case sensitive. */
    @Test
    void testWrongPassword() {
        assertFalse(PasswordHasher.matches("Fish123", PasswordHasher.hash("fish123")));
    }

    /** A missing password does not match. */
    @Test
    void testNullPassword() {
        assertFalse(PasswordHasher.matches(null, PasswordHasher.hash("fish123")));
    }

    /** A missing hash does not match. */
    @Test
    void testNullStoredHash() {
        assertFalse(PasswordHasher.matches("fish123", null));
    }
}
