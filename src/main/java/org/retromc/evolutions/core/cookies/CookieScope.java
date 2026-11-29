package org.retromc.evolutions.core.cookies;

/** Which servers can read a cookie back, based on the address the player connected with. */
public enum CookieScope {
    /** Visible to the host it was set by and every host under the named domain, on any port. */
    DOMAIN,
    /** Visible to the exact host, on any port. */
    HOST,
    /** Visible to the exact host and port only. */
    HOST_PORT;

    public static CookieScope parse(String s) {
        if (s == null) {
            return HOST_PORT;
        }
        try {
            return valueOf(s.trim().toUpperCase());
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }
}
