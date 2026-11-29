package org.retromc.evolutions.core.events;

import com.google.gson.JsonObject;

public abstract class JsonEvent {


    public abstract int getProtocol();

    /**
     * Event type name, e.g. "SERVER_LIST", "NAMETAG", "FLY".
     * Used as the key for dispatch/registry.
     */
    public abstract String getType();

    /**
     * Serialize this event’s payload into the "data" JSON object.
     */
    public abstract JsonObject toData();


    /**
     * Populate this event from the "data" JSON object.
     */
    public abstract void fromData(JsonObject data);

}
