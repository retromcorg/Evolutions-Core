package org.retromc.evolutions.core.events.v1;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.retromc.evolutions.core.events.JsonEvent;

/**
 * Server to client. Stores, replaces or deletes a cookie on the client.
 * <p>
 * A null value, or an expiresAt in the past, deletes the cookie with this key in the chosen scope.
 * <ul>
 * <li>scope: DOMAIN, HOST or HOST_PORT (default HOST_PORT)</li>
 * <li>state: SESSION, PERSISTENT or TRANSFER (default SESSION)</li>
 * <li>domain: only used with DOMAIN scope. Must be the server's host or a parent of it. Never a public suffix. Defaults to the registrable domain of the host.</li>
 * <li>expiresAt: optional, epoch milliseconds</li>
 * </ul>
 */
public class CookieStoreEvent extends JsonEvent {

    public static final int PROTOCOL = 1;
    public static final String TYPE = "COOKIE_STORE";

    public String key;
    public String value;
    public String scope = "HOST_PORT";
    public String state = "SESSION";
    public String domain;
    public Long expiresAt;

    public CookieStoreEvent() {
    }

    public CookieStoreEvent(String key, String value, String scope, String state, String domain, Long expiresAt) {
        this.key = key;
        this.value = value;
        this.scope = scope;
        this.state = state;
        this.domain = domain;
        this.expiresAt = expiresAt;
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
        data.addProperty("key", key);
        data.addProperty("value", value);
        data.addProperty("scope", scope);
        data.addProperty("state", state);
        if (domain != null) {
            data.addProperty("domain", domain);
        }
        if (expiresAt != null) {
            data.addProperty("expiresAt", expiresAt);
        }
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        key = getString(data, "key", null);
        value = getString(data, "value", null);
        scope = getString(data, "scope", scope);
        state = getString(data, "state", state);
        domain = getString(data, "domain", null);
        JsonElement exp = data.get("expiresAt");
        expiresAt = exp != null && !exp.isJsonNull() ? exp.getAsLong() : null;
    }

    private static String getString(JsonObject data, String key, String fallback) {
        JsonElement el = data.get(key);
        return el != null && !el.isJsonNull() ? el.getAsString() : fallback;
    }
}
