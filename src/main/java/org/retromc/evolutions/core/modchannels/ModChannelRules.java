package org.retromc.evolutions.core.modchannels;

import java.util.regex.Pattern;

/** Rules for mod channel IDs. The client and the server both enforce them. */
public final class ModChannelRules {

    /** A channel ID: {@code name} or {@code namespace:name}, lowercase. */
    public static final Pattern CHANNEL_ID_PATTERN = Pattern.compile("^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,32})?$");

    private ModChannelRules() {
    }

    public static boolean isValidChannelId(String channelId) {
        return channelId != null && CHANNEL_ID_PATTERN.matcher(channelId).matches();
    }
}
