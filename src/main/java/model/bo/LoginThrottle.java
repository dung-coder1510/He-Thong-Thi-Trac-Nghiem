package model.bo;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

final class LoginThrottle {

    private static final long WINDOW_MILLIS = Duration.ofMinutes(10).toMillis();
    private static final int USERNAME_LIMIT = 8;
    private static final int ADDRESS_LIMIT = 60;
    private static final int TRACKED_LIMIT = 10_000;

    private final Map<String, Window> usernames = new HashMap<>();
    private final Map<String, Window> addresses = new HashMap<>();
    private long nextCleanup;

    synchronized boolean allow(String username, String address) {
        long now = System.currentTimeMillis();
        cleanExpired(now);

        Window userWindow = currentWindow(usernames, username, now);
        Window addressWindow = currentWindow(addresses, address, now);
        if (userWindow == null || addressWindow == null
                || userWindow.requests >= USERNAME_LIMIT || addressWindow.requests >= ADDRESS_LIMIT) {
            return false;
        }

        userWindow.requests++;
        addressWindow.requests++;
        return true;
    }

    synchronized boolean allowUsernameOnly(String username) {
        long now = System.currentTimeMillis();
        cleanExpired(now);
        Window window = currentWindow(usernames, username, now);
        if (window == null || window.requests >= USERNAME_LIMIT) return false;
        window.requests++;
        return true;
    }

    private void cleanExpired(long now) {
        if (now >= nextCleanup) {
            usernames.values().removeIf(window -> window.expiresAt <= now);
            addresses.values().removeIf(window -> window.expiresAt <= now);
            nextCleanup = now + Duration.ofMinutes(1).toMillis();
        }
    }

    synchronized void clearUsername(String username) {
        usernames.remove(username);
    }

    private static Window currentWindow(Map<String, Window> windows, String key, long now) {
        Window window = windows.get(key);
        if (window != null && window.expiresAt > now) {
            return window;
        }
        if (window == null && windows.size() >= TRACKED_LIMIT) {
            return null;
        }

        window = new Window(now + WINDOW_MILLIS);
        windows.put(key, window);
        return window;
    }

    private static final class Window {

        private final long expiresAt;
        private int requests;

        private Window(long expiresAt) {
            this.expiresAt = expiresAt;
        }
    }
}
