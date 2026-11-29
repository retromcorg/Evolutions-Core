package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.UUID;

public class VoipOfferEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "VOIP_OFFER";

    private UUID sender;
    private String code; // Code that must be sent in all VOIP packets for authentication
    private String voipIP;
    private int voipPort;

    private int compatabilityVersion = 1; // For future use

    public VoipOfferEvent() {
    }

    public VoipOfferEvent(UUID sender, String code, String voipIP, int voipPort, int compatabilityVersion) {
        this.sender = sender;
        this.code = code;
        this.voipIP = voipIP;
        this.voipPort = voipPort;
        this.compatabilityVersion = compatabilityVersion;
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
}
