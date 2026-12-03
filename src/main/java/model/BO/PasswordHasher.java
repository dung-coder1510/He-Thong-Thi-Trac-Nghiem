package model.BO;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Băm và kiểm tra mật khẩu bằng PBKDF2-HMAC-SHA256.
 */
public final class PasswordHasher {

    private static final String SCHEME = "pbkdf2-sha256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt, ITERATIONS);
        Base64.Encoder encoder = Base64.getEncoder().withoutPadding();
        return SCHEME + "$" + ITERATIONS + "$" + encoder.encodeToString(salt) + "$"
                + encoder.encodeToString(derived);
    }

    public static boolean matches(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        try {
            String[] parts = storedHash.split("\\$", -1);
            if (parts.length == 4 && SCHEME.equals(parts[0])) {
                int iterations = Integer.parseInt(parts[1]);
                Base64.Decoder decoder = Base64.getDecoder();
                byte[] salt = decoder.decode(parts[2]);
                byte[] expected = decoder.decode(parts[3]);
                if (iterations >= 10_000 && iterations <= 2_000_000
                        && salt.length == SALT_BYTES && expected.length == HASH_BYTES) {
                    return MessageDigest.isEqual(expected, derive(password, salt, iterations));
                }
            }
        } catch (IllegalArgumentException ignored) {
            return false;
        }
        return false;
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, HASH_BYTES * Byte.SIZE);
        Arrays.fill(chars, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2WithHmacSHA256 không khả dụng.", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static void main(String[] args) {
        String raw = args.length > 0 ? args[0] : "123456";
        System.out.println(hash(raw));
    }
}
