package model.bo;

import java.math.BigInteger;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import model.bean.AuthenticatedUser;
import model.bean.User;
import model.dao.UserDAO;

public class AuthBO {

    public enum RegistrationResult {
        CREATED, INVALID_NAME, INVALID_USERNAME, INVALID_PASSWORD, PASSWORD_MISMATCH, USERNAME_TAKEN
    }

    public enum LoginStatus {
        SUCCESS, INVALID_CREDENTIALS, TOO_MANY_ATTEMPTS
    }

    public static final class LoginResult {

        private final LoginStatus status;
        private final AuthenticatedUser user;

        private LoginResult(LoginStatus status, AuthenticatedUser user) {
            this.status = status;
            this.user = user;
        }

        public LoginStatus getStatus() {
            return status;
        }

        public AuthenticatedUser getUser() {
            return user;
        }
    }

    private static final Pattern USERNAME = Pattern.compile("[a-z0-9._-]{3,50}");
    private static final LoginThrottle LOGIN_THROTTLE = new LoginThrottle();
    private final UserDAO users = new UserDAO();

    public RegistrationResult register(String fullName, String username, String password,
            String confirmPassword) throws SQLException {
        String name = fullName == null ? "" : fullName.strip();
        if (name.isBlank() || name.codePointCount(0, name.length()) > 150
                || name.codePoints().anyMatch(Character::isISOControl)) {
            return RegistrationResult.INVALID_NAME;
        }

        String normalizedUsername = normalizeUsername(username);
        if (!USERNAME.matcher(normalizedUsername).matches()) {
            return RegistrationResult.INVALID_USERNAME;
        }

        String normalizedPassword = normalizePassword(password);
        if (normalizedPassword == null || normalizedPassword.isBlank()) {
            return RegistrationResult.INVALID_PASSWORD;
        }
        if (!normalizedPassword.equals(normalizePassword(confirmPassword))) {
            return RegistrationResult.PASSWORD_MISMATCH;
        }

        return users.insertStudent(normalizedUsername, name, PasswordHasher.hash(normalizedPassword))
                ? RegistrationResult.CREATED : RegistrationResult.USERNAME_TAKEN;
    }

    public LoginResult login(String username, String password, String remoteAddress) throws SQLException {
        String normalizedUsername = normalizeUsername(username);
        String normalizedPassword = normalizePassword(password);
        if (!USERNAME.matcher(normalizedUsername).matches() || normalizedPassword == null
                || normalizedPassword.isEmpty()) {
            return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null);
        }

        if (!LOGIN_THROTTLE.allow(normalizedUsername, remoteAddress)) {
            return new LoginResult(LoginStatus.TOO_MANY_ATTEMPTS, null);
        }

        User user = users.findByUsername(normalizedUsername);
        boolean passwordMatches = PasswordHasher.matches(normalizedPassword,
                user == null ? null : user.getPasswordHash());
        AuthenticatedUser authenticated = passwordMatches ? activeAccount(user) : null;
        if (authenticated == null) {
            return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null);
        }

        LOGIN_THROTTLE.clearUsername(normalizedUsername);
        return new LoginResult(LoginStatus.SUCCESS, authenticated);
    }

    public AuthenticatedUser findActiveAccount(BigInteger id) throws SQLException {
        return activeAccount(users.findById(id));
    }

    private static AuthenticatedUser activeAccount(User user) {
        if (user == null || !"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return null;
        }

        String role = user.getRole().toUpperCase(Locale.ROOT);
        if (!"ADMIN".equals(role) && !"STUDENT".equals(role)) {
            return null;
        }
        return new AuthenticatedUser(user.getId(), user.getUsername(), user.getFullName(), role);
    }

    private static String normalizeUsername(String username) {
        return username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
    }

    private static String normalizePassword(String password) {
        if (password == null || password.length() > 256) {
            return null;
        }
        String value = Normalizer.normalize(password, Normalizer.Form.NFC);
        return value.codePointCount(0, value.length()) <= 128 ? value : null;
    }
}
