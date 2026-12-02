package hookedontyping.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hashes player passwords and the parent PIN with SHA-256.
 *
 * <p>The spec says we don't need real security (3.1.6), but our class diagram
 * stores passwordHash and parentPINHash instead of the plain text, so this
 * keeps the hashing in one place for PlayerAccount and ParentalControls.</p>
 *
 * @author Jawad Chams
 * @author Juvan Sheno Sulevani
 */
public final class PasswordHasher {

    /** Only has static methods, so no objects of this class are made. */
    private PasswordHasher() {
    }

    /**
     * Turns a password or PIN into its SHA-256 hash.
     *
     * <p>Claude / ChatGPT helped us understand how to turn a password or PIN into a hash and show it as a hex string.</p>
     *
     * @param raw the plain text password or PIN (can't be null)
     * @return the hash as a lowercase hex string
     * @throws IllegalArgumentException if raw is null
     */
    public static String hash(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Value to hash must not be null.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            // Java always ships with SHA-256, so this shouldn't ever happen.
            throw new IllegalStateException("SHA-256 is not available on this Java installation.", e);
        }
    }

    /**
     * Checks if what the user typed matches a hash we saved earlier.
     *
     * <p>Claude / ChatGPT helped us understand why we hash the entered value before comparing it with the saved hash.</p>
     *
     * @param raw        what the user typed
     * @param storedHash the saved hash from hash()
     * @return true if they match, false if they don't or if either one is null
     */
    public static boolean matches(String raw, String storedHash) {
        if (raw == null || storedHash == null) {
            return false;
        }
        byte[] expected = storedHash.getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(raw).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }
}
