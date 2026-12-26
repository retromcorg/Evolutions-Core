package org.retromc.evolutions.core.privileges;

import org.retromc.evolutions.core.events.v1.ClientPrivilegesEvent;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

public class ClientPrivilegeManager {
    private static final EnumSet<ClientPrivilege> SINGLEPLAYER_CHEAT_PRIVILEGES = EnumSet.of(
            ClientPrivilege.CHAT_COLOR,
            ClientPrivilege.CHAT_COLOR_RAINBOW,
            ClientPrivilege.CLIPBOARDTP,
            ClientPrivilege.FLY,
            ClientPrivilege.FULLBRIGHT,
            ClientPrivilege.FREECAM,
            ClientPrivilege.PLAYER_COLLISIONS,
            ClientPrivilege.SIGN_COLOR,
            ClientPrivilege.SIGN_COLOR_RAINBOW,
            ClientPrivilege.TRACERS,
            ClientPrivilege.VANISH,
            ClientPrivilege.WEATHER_CONTROL,
            ClientPrivilege.WORLD_EDIT,
            ClientPrivilege.TIME_CONTROL
    );

    private final EnumMap<ClientPrivilege, Boolean> states =
            new EnumMap<>(ClientPrivilege.class);
    private boolean localDeveloperUnlock;

    public ClientPrivilegeManager() {
        resetToDefaults();
    }

    public ClientPrivilegeManager(Map<ClientPrivilege, Boolean> initialStates) {
        resetToDefaults();
        setAll(initialStates);
    }

    public void set(ClientPrivilege priv, boolean value) {
        states.put(priv, value);
    }

    public boolean isEnabled(ClientPrivilege priv) {
        return states.getOrDefault(priv, false);
    }

    // Developer access unlocked on this machine (credits Konami code), as opposed to granted by a server
    public void unlockDeveloperLocally() {
        localDeveloperUnlock = true;
        states.put(ClientPrivilege.DEVELOPER, true);
    }

    // Only takes back what unlockDeveloperLocally gave, never a privilege a server granted
    public void revokeLocalDeveloperUnlock() {
        if (!localDeveloperUnlock) return;
        localDeveloperUnlock = false;
        states.put(ClientPrivilege.DEVELOPER, ClientPrivilege.DEVELOPER.isDefaultEnabled());
    }

    public void resetToDefaults() {
        localDeveloperUnlock = false;
        states.clear();
        for (ClientPrivilege p : ClientPrivilege.values()) {
            states.put(p, p.isDefaultEnabled());
        }
    }

    public void applySingleplayerCheats(boolean enabled) {
        resetToDefaults();
        if (enabled) {
            for (ClientPrivilege privilege : SINGLEPLAYER_CHEAT_PRIVILEGES) {
                set(privilege, true);
            }
        }
    }

    public void setAll(Map<ClientPrivilege, Boolean> newStates) {
        if (newStates == null) return;
        for (Map.Entry<ClientPrivilege, Boolean> entry : newStates.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                states.put(entry.getKey(), entry.getValue());
            }
        }
    }

    public boolean get(ClientPrivilege priv) {
        if (priv.equals(ClientPrivilege.ALWAYS_ENABLED)) {
            return true;
        }

        // Developer privilege overrides all other privileges, so if the developer privilege is enabled, return true for any other privilege.
        if (states.getOrDefault(ClientPrivilege.DEVELOPER, false)) {
            return true;
        }

        return states.getOrDefault(priv, false);
    }

    public Map<ClientPrivilege, Boolean> getAll() {
        return new EnumMap<>(states);
    }

    public void applyEvent(ClientPrivilegesEvent event) {
        if (event == null) return;
        setAll(event.getPrivileges());
    }

    public ClientPrivilegesEvent toEvent() {
        return new ClientPrivilegesEvent(getAll());
    }
}
