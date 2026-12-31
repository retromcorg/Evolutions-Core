package org.retromc.evolutions.core.privileges;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class PrivilegesTest {

    @Test
    public void everyClientPrivilegeIsRegisteredUnderItsName() {
        List<Privileges.Definition> all = Privileges.all();
        ClientPrivilege[] values = ClientPrivilege.values();
        for (int i = 0; i < values.length; i++) {
            Privileges.Definition definition = Privileges.get(values[i].name());
            assertNotNull(values[i].name(), definition);
            assertSame("the library's privileges come first, in enum order", definition, all.get(i));
            assertEquals(values[i].getPermissionNode(), definition.permissionNode);
            assertEquals(values[i].getDisplayName(), definition.displayName);
            assertEquals(values[i].isDefaultEnabled(), definition.defaultEnabled);
            assertSame(values[i], Privileges.builtIn(values[i].name()));
        }
    }

    @Test
    public void aPluginRegistersItsOwnUnderItsNamespace() {
        Privileges.register("testclient:minimap", "Minimap", "Allows the minimap.", "testclient.minimap");

        Privileges.Definition definition = Privileges.get("testclient:minimap");
        assertNotNull(definition);
        assertEquals("testclient.minimap", definition.permissionNode);
        assertFalse("a privilege from outside the library defaults to denied", definition.defaultEnabled);
        assertNull(Privileges.builtIn("testclient:minimap"));
        assertTrue(Privileges.all().contains(definition));

        // The same registration again is a plugin reload
        Privileges.register("testclient:minimap", "Minimap", "Allows the minimap.", "testclient.minimap");
        try {
            Privileges.register("testclient:minimap", "Minimap", "Someone else's.", "another.node");
            fail("a registered privilege was taken over");
        } catch (IllegalArgumentException expected) {
            assertEquals("testclient.minimap", Privileges.get("testclient:minimap").permissionNode);
        }
    }

    @Test
    public void badRegistrationsAreRejected() {
        String[][] bad = {
                {"MINIMAP", "node"},            // bare names are the library's
                {"core:minimap", "node"},       // so are its namespaces
                {"rmc:minimap", "node"},
                {"Bad:Id", "node"},
                {null, "node"},
                {"testclient:no_node", null},
                {"testclient:no_node", " "},
        };
        for (String[] entry : bad) {
            try {
                Privileges.register(entry[0], "name", "description", entry[1]);
                fail(entry[0] + " with node " + entry[1] + " was accepted");
            } catch (IllegalArgumentException expected) {
                // FLY is registered, the rest must not be
                assertNull(entry[0], Privileges.get(entry[0]));
            }
        }
    }

    @Test
    public void idsAreALibraryNameOrNamespaced() {
        assertTrue(Privileges.isValidId("FLY"));
        assertTrue(Privileges.isValidId("A_PRIVILEGE_FROM_A_NEWER_VERSION"));
        assertTrue(Privileges.isValidId("testclient:minimap"));
        for (String bad : new String[]{null, "", "fly", "Fly", "test client:minimap", "testclient:Minimap", "a:b:c"}) {
            assertFalse(String.valueOf(bad), Privileges.isValidId(bad));
        }
    }

    @Test
    public void aClientWithoutAListDeclaresNothing() {
        assertTrue(Privileges.declares(Arrays.asList("FLY", "testclient:minimap"), "testclient:minimap"));
        assertFalse(Privileges.declares(Collections.singletonList("FLY"), "XRAY"));
        assertFalse(Privileges.declares(null, "FLY"));
    }
}
