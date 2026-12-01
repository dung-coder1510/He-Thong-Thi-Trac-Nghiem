package model.bo;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class PasswordHasher {

    private static final String SCHEME = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getDecoder();

    private PasswordHasher() {
    }

    static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt, ITERATIONS);
        return SCHEME + "$" + ITERATIONS + "$" + ENCODER.encodeToString(salt) + "$"
                + ENCODER.encodeToString(derived);
    }

    static boolean matches(String password, String storedHash) {
        if (storedHash != null) {
            try {
                String[] parts = storedHash.split("\\$", -1);
                if (parts.length == 4 && SCHEME.equals(parts[0])) {
                    int iterations = Integer.parseInt(parts[1]);
                    byte[] salt = DECODER.decode(parts[2]);
                    byte[] expected = DECODER.decode(parts[3]);
                    if (iterations >= ITERATIONS && iterations <= 2_000_000
                            && salt.length == SALT_BYTES && expected.length == HASH_BYTES) {
                        return MessageDigest.isEqual(expected, derive(password, salt, iterations));
                    }
                }
            } catch (IllegalArgumentException e) {
                // Treat an unsupported or malformed stored hash as invalid credentials.
            }
        }

        // An unknown account takes the same password derivation path as a known account.
        derive(password, new byte[SALT_BYTES], ITERATIONS);
        return false;
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        char[] characters = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(characters, salt, iterations, HASH_BYTES * Byte.SIZE);
        Arrays.fill(characters, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2WithHmacSHA256 is unavailable.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
