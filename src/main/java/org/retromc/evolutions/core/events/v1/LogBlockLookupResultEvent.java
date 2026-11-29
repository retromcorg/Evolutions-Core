package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

import java.util.ArrayList;
import java.util.List;

public class LogBlockLookupResultEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "LOGBLOCK_LOOKUP_RESULT";

    // A unique identifier for the lookup request used to corroborate response packets
    public String lookupId;

    public String world;

    // The total number of entries that are going to be returned over multiple events
    public int totalEntries;

    // Whether there are more results still to come from the server or the server is still sending events
    public boolean hasMore;

    // The actual LogBlock entries
    public List<Entry> entries = new ArrayList<>();

    public LogBlockLookupResultEvent() {
    }

    public LogBlockLookupResultEvent(
            String lookupId,
            String world,
            boolean hasMore,
            List<Entry> entries,
            int totalEntries
    ) {
        this.lookupId = lookupId;
        this.world = world;
        this.hasMore = hasMore;
        if (entries != null) this.entries = entries;
        this.totalEntries = totalEntries;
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

        data.addProperty("lookupId", this.lookupId);
        data.addProperty("world", this.world);
        data.addProperty("hasMore", this.hasMore);

        JsonArray arr = new JsonArray();
        for (Entry e : this.entries) {
            arr.add(e.toJson());
        }
        data.add("entries", arr);

        data.addProperty("totalEntries", this.totalEntries);

        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        this.lookupId = data.get("lookupId").getAsString();
        this.world = data.get("world").getAsString();
        this.hasMore = data.get("hasMore").getAsBoolean();

        this.entries = new ArrayList<>();
        JsonArray arr = data.getAsJsonArray("entries");
        for (JsonElement el : arr) {
            this.entries.add(Entry.fromJson(el.getAsJsonObject()));
        }

        this.totalEntries = data.get("totalEntries").getAsInt();
    }


    // Block change entry
    public static class Entry {
        public long time;

        // "BREAK" = 0, "PLACE" = 1
        public int action;

        public String username;

        public int x, y, z;

        public int blockId;
        public int blockData;

        public Integer replacedBlockId;
        public Integer replacedBlockData;

        public Entry() {
        }

        public Entry(
                long time,
                int action,
                String username,
                int x, int y, int z,
                int blockId, int blockData,
                Integer replacedBlockId, Integer replacedBlockData
        ) {
            this.time = time;
            this.action = action;
            this.username = username;
            this.x = x;
            this.y = y;
            this.z = z;
            this.blockId = blockId;
            this.blockData = blockData;
            this.replacedBlockId = replacedBlockId;
            this.replacedBlockData = replacedBlockData;
        }

        public JsonObject toJson() {
            JsonObject o = new JsonObject();

            o.addProperty("time", this.time);
            o.addProperty("action", this.action);

            o.addProperty("username", this.username);

            o.addProperty("x", this.x);
            o.addProperty("y", this.y);
            o.addProperty("z", this.z);

            o.addProperty("blockId", this.blockId);
            o.addProperty("blockData", this.blockData);

            if (this.replacedBlockId != null) o.addProperty("replacedBlockId", this.replacedBlockId);
            else o.add("replacedBlockId", JsonNull.INSTANCE);

            if (this.replacedBlockData != null) o.addProperty("replacedBlockData", this.replacedBlockData);
            else o.add("replacedBlockData", JsonNull.INSTANCE);

            return o;
        }

        public static Entry fromJson(JsonObject o) {
            Entry e = new Entry();

            e.time = o.get("time").getAsLong();
            e.action = o.get("action").getAsInt();

            e.username = o.get("username").getAsString();

            e.x = o.get("x").getAsInt();
            e.y = o.get("y").getAsInt();
            e.z = o.get("z").getAsInt();

            e.blockId = o.get("blockId").getAsInt();
            e.blockData = o.get("blockData").getAsInt();

            e.replacedBlockId = o.has("replacedBlockId") && !o.get("replacedBlockId").isJsonNull()
                    ? o.get("replacedBlockId").getAsInt()
                    : null;

            e.replacedBlockData = o.has("replacedBlockData") && !o.get("replacedBlockData").isJsonNull()
                    ? o.get("replacedBlockData").getAsInt()
                    : null;

            return e;
        }
    }
}