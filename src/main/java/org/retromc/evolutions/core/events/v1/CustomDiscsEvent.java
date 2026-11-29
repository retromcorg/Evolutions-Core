package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

public class CustomDiscsEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "CUSTOM_DISCS";

    public List<Disc> discs = new ArrayList<>();

    public CustomDiscsEvent() {
    }

    public CustomDiscsEvent(List<Disc> discs) {
        this.discs = discs;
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
        JsonArray array = new JsonArray();

        for (Disc disc : discs) {
            JsonObject o = new JsonObject();
            o.addProperty("meta", disc.meta);
            o.addProperty("url", disc.url);
            if (disc.text != null) o.addProperty("text", disc.text);
            o.addProperty("version", disc.version);
            array.add(o);
        }

        data.add("discs", array);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        discs = new ArrayList<>();
        for (JsonElement element : data.getAsJsonArray("discs")) {
            JsonObject o = element.getAsJsonObject();
            String text = o.has("text") ? o.get("text").getAsString() : null;
            discs.add(new Disc(o.get("meta").getAsInt(), o.get("url").getAsString(), text, o.get("version").getAsInt()));
        }
    }

    public static class Disc {
        public int meta;
        public String url;
        public String text; // Optional
        public int version = 1;

        public Disc() {
        }

        public Disc(int meta, String url, String text, int version) {
            this.meta = meta;
            this.url = url;
            this.text = text;
            this.version = version;
        }
    }

}
