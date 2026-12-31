package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.voip.v3.VoipProtocol;

import java.util.UUID;

/**
 * Tells the client where a voice relay is and how to authenticate to it. {@code compatabilityVersion} says which voice
 * protocol the relay speaks. A server sends one offer for each version it runs, highest first. A client uses the
 * highest it supports, and ignores a lower one while it uses a higher one.
 */
public class VoipOfferEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "VOIP_OFFER";

    /** Beta Evolutions' own protocol, over UDP. */
    public static final int VERSION_BETA_EVOLUTIONS = 1;
    /** Oxide's own protocol, over TCP. */
    public static final int VERSION_OXIDE = 2;
    /** The protocol shared by every client, see {@link VoipProtocol}. */
    public static final int VERSION_UNIFIED = 3;

    private UUID sender;
    private String code; // Code that must be sent in all VOIP packets for authentication
    private String voipIP;
    private int voipPort;

    private int compatabilityVersion = 1; // Which voice protocol the relay speaks

    // Version 3 only. Null or 0 when the offer doesn't have them.
    private String token;
    private int maxBitrate;
    private int keepaliveMs;
    private int timeoutMs;

    public VoipOfferEvent() {
    }

    public VoipOfferEvent(UUID sender, String code, String voipIP, int voipPort, int compatabilityVersion) {
        this.sender = sender;
        this.code = code;
        this.voipIP = voipIP;
        this.voipPort = voipPort;
        this.compatabilityVersion = compatabilityVersion;
    }

    /**
     * An offer for a version 3 relay.
     *
     * @param token       the player's session token, see {@link VoipProtocol#newToken()}
     * @param maxBitrate  the most bits per second a client may send per stream, or 0 to leave it out
     * @param keepaliveMs how often the client pings, or 0 for the default
     * @param timeoutMs   how long either side waits before it gives up on the other, or 0 for the default
     */
    public static VoipOfferEvent v3(String host, int port, byte[] token, int maxBitrate, int keepaliveMs, int timeoutMs) {
        VoipOfferEvent event = new VoipOfferEvent(null, null, host, port, VERSION_UNIFIED);
        event.token = VoipProtocol.tokenToString(token);
        event.maxBitrate = maxBitrate;
        event.keepaliveMs = keepaliveMs;
        event.timeoutMs = timeoutMs;
        return event;
    }

    @Override
    public int getProtocol() {
        return PROTOCOL;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();

        if (sender != null) {
            data.addProperty("sender", sender.toString());
        }

        if (code != null) {
            data.addProperty("code", code);
        }

        if (voipIP != null) {
            data.addProperty("voipIP", voipIP);
        }

        if (compatabilityVersion != 0) {
            data.addProperty("compatabilityVersion", compatabilityVersion);
        }

        data.addProperty("voipPort", voipPort);

        if (token != null) {
            data.addProperty("token", token);
        }
        addPositive(data, "maxBitrate", maxBitrate);
        addPositive(data, "keepaliveMs", keepaliveMs);
        addPositive(data, "timeoutMs", timeoutMs);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        // Sender (optional)
        if (data.has("sender") && !data.get("sender").isJsonNull()) {
            String uuidStr = data.get("sender").getAsString();
            try {
                this.sender = UUID.fromString(uuidStr);
            }
            catch (IllegalArgumentException e) {
                this.sender = null;
            }
        }
        else {
            this.sender = null;
        }

        // Code (required for auth, but handle missing gracefully)
        if (data.has("code") && !data.get("code").isJsonNull()) {
            this.code = data.get("code").getAsString();
        }
        else {
            this.code = null;
        }

        // VOIP IP/host (required)
        if (data.has("voipIP") && !data.get("voipIP").isJsonNull()) {
            this.voipIP = data.get("voipIP").getAsString();
        }
        else {
            this.voipIP = null;
        }

        // VOIP port (required, default 0 if invalid)
        if (data.has("voipPort") && !data.get("voipPort").isJsonNull()) {
            try {
                this.voipPort = data.get("voipPort").getAsInt();
            }
            catch (NumberFormatException | ClassCastException e) {
                this.voipPort = 0;
            }
        }
        else {
            this.voipPort = 0;
        }

        // Compatability version (optional)
        if (data.has("compatabilityVersion") && !data.get("compatabilityVersion").
                isJsonNull()) {
            try {
                this.compatabilityVersion = data.get("compatabilityVersion").getAsInt();
            }
            catch (NumberFormatException | ClassCastException e) {
                this.compatabilityVersion = 0; // 0 Is never compatible
            }
        }
        else {
            this.compatabilityVersion = 0; // 0 Is never compatible
        }

        // Version 3 (optional)
        this.token = null;
        if (data.has("token") && data.get("token").isJsonPrimitive()) {
            String value = data.get("token").getAsString();
            this.token = VoipProtocol.tokenFromString(value) == null ? null : value;
        }
        this.maxBitrate = positiveInt(data, "maxBitrate");
        this.keepaliveMs = positiveInt(data, "keepaliveMs");
        this.timeoutMs = positiveInt(data, "timeoutMs");
    }

    private static void addPositive(JsonObject data, String key, int value) {
        if (value > 0) {
            data.addProperty(key, value);
        }
    }

    /** 0 if the field is missing or isn't a whole number from 1 up. */
    private static int positiveInt(JsonObject data, String key) {
        if (!data.has(key) || !data.get(key).isJsonPrimitive() || !data.getAsJsonPrimitive(key).isNumber()) {
            return 0;
        }
        double value = data.get(key).getAsDouble();
        return value >= 1 && value <= Integer.MAX_VALUE && value == Math.rint(value) ? (int) value : 0;
    }

    public UUID getSender() {
        return sender;
    }

    public String getCode() {
        return code;
    }

    public String getVoipIP() {
        return voipIP;
    }

    public int getVoipPort() {
        return voipPort;
    }

    public int getCompatabilityVersion() {
        return compatabilityVersion;
    }

    /** The version 3 session token, or null if the offer has none or it is malformed. */
    public byte[] getToken() {
        return VoipProtocol.tokenFromString(token);
    }

    /** Bits per second, or 0 if the offer sets no limit. */
    public int getMaxBitrate() {
        return maxBitrate;
    }

    public int getKeepaliveMs() {
        return keepaliveMs > 0 ? keepaliveMs : VoipProtocol.DEFAULT_KEEPALIVE_MS;
    }

    public int getTimeoutMs() {
        return timeoutMs > 0 ? timeoutMs : VoipProtocol.DEFAULT_TIMEOUT_MS;
    }
}
