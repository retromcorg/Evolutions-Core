package org.retromc.evolutions.core.protocol;

/**
 * The first client version that understands each feature's events. Older clients disconnect on an event type they
 * don't know, so the server checks these with {@link org.retromc.evolutions.core.utils.SemVer} before sending.
 */
public final class FeatureVersions {

    public static final String LMBD = "2.0.1";
    public static final String CENTER_MESSAGE = "2.0.3";
    public static final String PING = "2.0.3";
    public static final String TYPING = "2.0.5";
    public static final String COOKIES = "2.0.9";
    public static final String MOD_CHANNELS = "2.0.9";
    public static final String WORLD_BORDER = "2.1.1";

    private FeatureVersions() {
    }
}
