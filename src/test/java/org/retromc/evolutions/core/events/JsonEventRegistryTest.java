package org.retromc.evolutions.core.events;

import com.google.gson.JsonObject;
import org.junit.Test;
import org.retromc.evolutions.core.events.v1.TransferEvent;
import org.retromc.evolutions.core.events.v1.VillageChangeEvent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class JsonEventRegistryTest {

    public static class TradeEvent extends JsonEvent {
        public int getProtocol() {
            return 1;
        }

        public String getType() {
            return "regtest:TRADE_OFFER";
        }

        public JsonObject toData() {
            return new JsonObject();
        }

        public void fromData(JsonObject data) {
        }
    }

    public static class OtherTradeEvent extends TradeEvent {
    }

    /** What ECC2-RMC does: its own class for a type this library also has. */
    public static class OwnVillageEvent extends VillageChangeEvent {
    }

    @Test
    public void typesFromOutsideTheLibraryAreNamespaced() {
        assertTrue(JsonEventRegistry.isNamespacedType("myplugin:TRADE_OFFER"));
        assertTrue(JsonEventRegistry.isNamespacedType("my-plugin.x:TRADE_OFFER_V2"));
        assertEquals("myplugin", JsonEventRegistry.namespaceOfType("myplugin:TRADE_OFFER"));
        for (String bare : new String[]{null, "", TransferEvent.TYPE, "myplugin:trade_offer", "MyPlugin:TRADE", "a:B:C", ":TRADE", "myplugin:"}) {
            assertFalse(String.valueOf(bare), JsonEventRegistry.isNamespacedType(bare));
            assertNull(String.valueOf(bare), JsonEventRegistry.namespaceOfType(bare));
        }
    }

    @Test
    public void aTypeBelongsToWhoeverRegisteredItFirst() {
        JsonEventRegistry.registerEventType(1, "regtest:TRADE_OFFER", TradeEvent.class);
        // The same class again is a plugin reload
        JsonEventRegistry.registerEventType(1, "regtest:TRADE_OFFER", TradeEvent.class);

        try {
            JsonEventRegistry.registerEventType(1, "regtest:TRADE_OFFER", OtherTradeEvent.class);
            fail("another class took a registered type");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains(TradeEvent.class.getName()));
        }
        JsonEvent decoded = JsonEventRegistry.decode("{\"protocol\":1,\"type\":\"regtest:TRADE_OFFER\",\"data\":{}}");
        assertEquals(TradeEvent.class, decoded.getClass());
    }

    @Test
    public void aBareTypeFromAnOlderPluginStillRegistersButCannotBeTaken() {
        JsonEventRegistry.registerEventType(1, "REGTEST_LEGACY_EVENT", TradeEvent.class);
        try {
            JsonEventRegistry.registerEventType(1, "REGTEST_LEGACY_EVENT", OtherTradeEvent.class);
            fail("another class took a registered type");
        } catch (IllegalStateException expected) {
            // still the first one
        }
    }

    @Test
    public void aBuiltInTypeCanBeGivenAnotherClass() {
        String json = "{\"protocol\":1,\"type\":\"" + VillageChangeEvent.TYPE + "\",\"data\":{}}";
        try {
            JsonEventRegistry.registerEventType(1, VillageChangeEvent.TYPE, OwnVillageEvent.class);
            assertEquals(OwnVillageEvent.class, JsonEventRegistry.decode(json).getClass());
        } finally {
            JsonEventRegistry.registerEventType(1, VillageChangeEvent.TYPE, VillageChangeEvent.class);
        }
        assertEquals(VillageChangeEvent.class, JsonEventRegistry.decode(json).getClass());
    }
}
