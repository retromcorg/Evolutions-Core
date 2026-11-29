package org.retromc.evolutions.core.cookies;

/** How long the client keeps a cookie. */
public enum CookieState {
    /** Memory only. Cleared when the connection ends. */
    SESSION,
    /** Saved to disk. Kept until it expires or the server deletes it. */
    PERSISTENT,
    /** Memory only. Carried over one server transfer, then cleared when the destination connection ends. */
    TRANSFER;

    public static CookieState parse(String s) {
        if (s == null) {
            return SESSION;
        }
        try {
            return valueOf(s.trim().toUpperCase());
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }
}
