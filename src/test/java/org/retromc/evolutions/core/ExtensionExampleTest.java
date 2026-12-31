package org.retromc.evolutions.core;

import com.google.gson.JsonObject;
import org.junit.Test;
import org.retromc.evolutions.core.events.JsonEvent;
import org.retromc.evolutions.core.events.JsonEventRegistry;
import org.retromc.evolutions.core.privileges.ClientPrivilegeManager;
import org.retromc.evolutions.core.privileges.Privileges;
import org.retromc.evolutions.core.protocol.ClientTypes;
import org.retromc.evolutions.core.protocol.FeatureGate;
import org.retromc.evolutions.core.protocol.Features;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The example in docs/adding-your-own-events.md, from registration to a client that receives the event. */
public class ExtensionExampleTest {

    private static final String FEATURE = "testplugin:emotes";

    public static class EmotePlayEvent extends JsonEvent {

        public static final String TYPE = "testplugin:EMOTE_PLAY";

        public String emote;    // both ways
        public String username; // server to client: who is playing it
        public String uuid;

        public EmotePlayEvent() { // decode needs a constructor without arguments
        }

        @Override
        public int getProtocol() {
            return 1;
        }

        @Override
        public String getType() {
            return TYPE;
        }

        @Override
        public JsonObject toData() {
            JsonObject data = new JsonObject();
            data.addProperty("emote", emote);
            data.addProperty("username", username);
            data.addProperty("uuid", uuid);
            return data;
        }

        @Override
        public void fromData(JsonObject data) {
            emote = getString(data, "emote");
            username = getString(data, "username");
            uuid = getString(data, "uuid");
        }

        private static String getString(JsonObject data, String key) {
            return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsString() : null;
        }
    }

    private static boolean canSend(String clientType, String version, List<String> features) {
        return FeatureGate.canSend(clientType, version, features, EmotePlayEvent.TYPE, null, true);
    }

    @Test
    public void aPluginAddsItsOwnEventWithoutChangingTheLibrary() {
        JsonEventRegistry.registerEventType(1, EmotePlayEvent.TYPE, EmotePlayEvent.class);
        Features.register(FEATURE, null, EmotePlayEvent.TYPE);

        EmotePlayEvent sent = new EmotePlayEvent();
        sent.emote = "wave";
        sent.username = "Notch";
        EmotePlayEvent received = (EmotePlayEvent) JsonEventRegistry.decode(JsonEventRegistry.encode(sent));
        assertEquals("wave", received.emote);
        assertEquals("Notch", received.username);
        assertNull(received.uuid);

        // Any client that lists the feature gets it, whichever client it is
        assertTrue(canSend("MY_CLIENT", null, Arrays.asList(Features.PLAYER_LIST, FEATURE)));
        assertTrue(canSend(ClientTypes.BETA_EVOLUTIONS, "2.2.0", Collections.singletonList(FEATURE)));
        // Nobody else does
        assertFalse(canSend("MY_CLIENT", null, Collections.singletonList(Features.PLAYER_LIST)));
        assertFalse(canSend("MY_CLIENT", null, null));
        assertFalse(canSend(ClientTypes.BETA_EVOLUTIONS, "2.1.1", null));
    }

    @Test
    public void aPluginAddsItsOwnPrivilege() {
        Privileges.register("testplugin:emotes", "Emotes", "Allows playing emotes.", "testplugin.emotes");
        ClientPrivilegeManager client = new ClientPrivilegeManager();
        assertFalse(client.get("testplugin:emotes"));

        ClientPrivilegeManager server = new ClientPrivilegeManager();
        server.set("testplugin:emotes", true);
        client.applyEvent(server.toEvent());
        assertTrue(client.get("testplugin:emotes"));
    }
}
