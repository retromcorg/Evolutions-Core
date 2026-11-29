package org.retromc.evolutions.core.cookies;

import java.util.regex.Pattern;

/** Limits on server cookies. The client and the server both enforce them. */
public final class CookieRules {

    /** A cookie key: {@code name} or {@code namespace:name}, lowercase. */
    public static final Pattern KEY_PATTERN = Pattern.compile("^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,64})?$");

    /** Longest allowed cookie value, in chars. */
    public static final int MAX_VALUE_CHARS = 5120;

    private CookieRules() {
    }

    public static boolean isValidKey(String key) {
        return key != null && KEY_PATTERN.matcher(key).matches();
    }

    public static boolean isValidValue(String value) {
        return value != null && value.length() <= MAX_VALUE_CHARS;
    }
}
