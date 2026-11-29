package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Packet sent by the server to tell the client to play audio from a URL.
 * <p>
 * Depending on {@link #soundType}, the client should call either:
 * - playGameMusicFromURL(url, volume, pitch) for MUSIC
 * - playSoundEffectFromURL(url, volume, pitch) for SFX
 */
public class SoundFromURLEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "PLAY_SOUND_FROM_URL";

    public String url;
    public float volume;
    public float pitch;
    public SoundType soundType;
    public SoundLocation location; // optional, if null play without positional audio

    // Music only settings
    public boolean overrideCurrentMusic = false; // if true, stop any current music before playing this

    public SoundFromURLEvent() {
    }

    public SoundFromURLEvent(String url, float volume, float pitch, SoundType soundType) {
        this.url = url;
        this.volume = volume;
        this.pitch = pitch;
        this.soundType = soundType == null ? SoundType.SFX : soundType;
    }

    public SoundFromURLEvent(String url, float volume, float pitch, SoundType soundType, SoundLocation location) {
        this.url = url;
        this.volume = volume;
        this.pitch = pitch;
        this.soundType = soundType == null ? SoundType.SFX : soundType;
        this.location = location;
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

        data.addProperty("url", url);
        data.addProperty("volume", volume);
        data.addProperty("pitch", pitch);

        if (soundType != null) {
            data.addProperty("soundType", soundType.name()); // "MUSIC" or "SFX"
        }

        if (location != null) {
            data.add("location", location.toData());
        }

        data.addProperty("overrideCurrentMusic", overrideCurrentMusic);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        // URL (required)
        if (data.has("url") && !data.get("url").isJsonNull()) {
            this.url = data.get("url").getAsString();
        }
        else {
            this.url = null;
        }

        // Volume (optional, default 1.0)
        if (data.has("volume") && !data.get("volume").isJsonNull()) {
            try {
                this.volume = data.get("volume").getAsFloat();
            }
            catch (NumberFormatException | ClassCastException e) {
                this.volume = 1.0F;
            }
        }
        else {
            this.volume = 1.0F;
        }

        // Pitch (optional, default 1.0)
        if (data.has("pitch") && !data.get("pitch").isJsonNull()) {
            try {
                this.pitch = data.get("pitch").getAsFloat();
            }
            catch (NumberFormatException | ClassCastException e) {
                this.pitch = 1.0F;
            }
        }
        else {
            this.pitch = 1.0F;
        }

        // Sound type (optional, default SFX)
        this.soundType = SoundType.SFX;
        if (data.has("soundType") && !data.get("soundType").isJsonNull()) {
            String typeStr = data.get("soundType").getAsString();
            if (typeStr != null) {
                try {
                    this.soundType = SoundType.valueOf(typeStr.toUpperCase());
                }
                catch (IllegalArgumentException ignored) {
                    // leave default SFX
                    this.soundType = SoundType.SFX;
                }
            }
        }

        // Location (optional)
        if (data.has("location") && !data.get("location").isJsonNull()) {
            this.location = new SoundLocation(data.getAsJsonObject("location"));
        }

        if (data.has("overrideCurrentMusic") && !data.get("overrideCurrentMusic").isJsonNull()) {
            this.overrideCurrentMusic = data.get("overrideCurrentMusic").getAsBoolean();
        }
    }

    public static class SoundLocation {
        public double x;
        public double y;
        public double z;

        public SoundLocation() {
        }

        public SoundLocation(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public SoundLocation(JsonObject data) {
            if (data.has("x") && !data.get("x").isJsonNull()) {
                this.x = data.get("x").getAsDouble();
            }
            if (data.has("y") && !data.get("y").isJsonNull()) {
                this.y = data.get("y").getAsDouble();
            }
            if (data.has("z") && !data.get("z").isJsonNull()) {
                this.z = data.get("z").getAsDouble();
            }
        }

        public JsonObject toData() {
            JsonObject data = new JsonObject();
            data.addProperty("x", x);
            data.addProperty("y", y);
            data.addProperty("z", z);
            return data;
        }


    }

    public enum SoundType {
        MUSIC,
        SFX
    }


    // Helper constructors
    public static SoundFromURLEvent music(String url, float volume, float pitch, boolean overrideCurrentMusic) {
        SoundFromURLEvent event = new SoundFromURLEvent(url, volume, pitch, SoundType.MUSIC);
        event.overrideCurrentMusic = overrideCurrentMusic;
        return event;
    }

    public static SoundFromURLEvent sfx(String url, float volume, float pitch) {
        return new SoundFromURLEvent(url, volume, pitch, SoundType.SFX);
    }

    public static SoundFromURLEvent positionalSfx(String url, float volume, float pitch, double x, double y, double z) {
        SoundFromURLEvent event = new SoundFromURLEvent(url, volume, pitch, SoundType.SFX,
                new SoundLocation(x, y, z));
        return event;
    }

    public static SoundFromURLEvent positionalMusic(String url, float volume, float pitch, double x, double y, double z, boolean overrideCurrentMusic) {
        SoundFromURLEvent event = new SoundFromURLEvent(url, volume, pitch, SoundType.MUSIC,
                new SoundLocation(x, y, z));
        event.overrideCurrentMusic = overrideCurrentMusic;
        return event;
    }

}
