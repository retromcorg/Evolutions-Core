package org.retromc.evolutions.core.privileges;

import org.junit.Test;
import org.retromc.evolutions.core.events.JsonEventRegistry;
import org.retromc.evolutions.core.events.v1.ClientPrivilegesEvent;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ClientPrivilegeManagerTest {

    @Test
    public void startsAtDefaults() {
        ClientPrivilegeManager manager = new ClientPrivilegeManager();
        for (ClientPrivilege privilege : ClientPrivilege.values()) {
            assertEquals(privilege.name(), privilege.isDefaultEnabled(), manager.isEnabled(privilege));
        }
    }

    @Test
    public void alwaysEnabledCannotBeTurnedOff() {
        ClientPrivilegeManager manager = new ClientPrivilegeManager();
        manager.set(ClientPrivilege.ALWAYS_ENABLED, false);
        assertTrue(manager.get(ClientPrivilege.ALWAYS_ENABLED));
    }

    @Test
    public void developerTurnsOnEverythingForGetButNotIsEnabled() {
        ClientPrivilegeManager manager = new ClientPrivilegeManager();
        assertFalse(manager.get(ClientPrivilege.FLY));

        manager.set(ClientPrivilege.DEVELOPER, true);
        assertTrue(manager.get(ClientPrivilege.FLY));
        assertFalse(manager.isEnabled(ClientPrivilege.FLY));
    }

    @Test
    public void localDeveloperUnlockIsRevocableButAServerGrantIsNot() {
        ClientPrivilegeManager manager = new ClientPrivilegeManager();
        manager.unlockDeveloperLocally();
        assertTrue(manager.isEnabled(ClientPrivilege.DEVELOPER));
        manager.revokeLocalDeveloperUnlock();
        assertFalse(manager.isEnabled(ClientPrivilege.DEVELOPER));

        manager.set(ClientPrivilege.DEVELOPER, true);
        manager.revokeLocalDeveloperUnlock();
        assertTrue(manager.isEnabled(ClientPrivilege.DEVELOPER));
    }

    @Test
    public void singleplayerCheatsResetWhenTurnedOff() {
        ClientPrivilegeManager manager = new ClientPrivilegeManager();
        manager.applySingleplayerCheats(true);
        assertTrue(manager.isEnabled(ClientPrivilege.FLY));
        manager.applySingleplayerCheats(false);
        assertFalse(manager.isEnabled(ClientPrivilege.FLY));
    }

    @Test
    public void privilegesTravelByNameThroughTheEvent() {
        ClientPrivilegeManager server = new ClientPrivilegeManager();
        server.set(ClientPrivilege.VOIP_DJ, true);
        server.set(ClientPrivilege.GLOBAL_STAFF_CHAT, true);

        ClientPrivilegesEvent decoded = (ClientPrivilegesEvent) JsonEventRegistry.decode(JsonEventRegistry.encode(server.toEvent()));
        ClientPrivilegeManager client = new ClientPrivilegeManager();
        client.applyEvent(decoded);

        assertEquals(server.getAll(), client.getAll());
        assertTrue(client.isEnabled(ClientPrivilege.VOIP_DJ));
    }

    @Test
    public void permissionNodesAreUniqueAndNamespaced() {
        Set<String> nodes = new HashSet<>();
        for (ClientPrivilege privilege : ClientPrivilege.values()) {
            assertTrue(privilege.name(), privilege.getPermissionNode().startsWith("evolutions.client."));
            assertTrue("duplicate node " + privilege.getPermissionNode(), nodes.add(privilege.getPermissionNode()));
        }
    }
}
