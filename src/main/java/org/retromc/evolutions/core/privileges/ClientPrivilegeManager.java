package org.retromc.evolutions.core.privileges;

import org.retromc.evolutions.core.events.v1.ClientPrivilegesEvent;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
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
    // Privileges this library doesn't define, by ID. See Privileges.
    private final Map<String, Boolean> otherStates = new LinkedHashMap<String, Boolean>();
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
        otherStates.clear();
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

    /**
     * Set a privilege by ID. A {@link ClientPrivilege} name sets that privilege, any other valid ID is kept as it is.
     *
     * @throws IllegalArgumentException if the ID is neither a {@link ClientPrivilege} name nor {@code namespace:name}
     */
    public void set(String id, boolean value) {
        ClientPrivilege builtIn = Privileges.builtIn(id);
        if (builtIn != null) {
            set(builtIn, value);
            return;
        }
        if (!Privileges.isValidId(id)) {
            throw new IllegalArgumentException("Not a privilege ID: " + id);
        }
        otherStates.put(id, value);
    }

    /**
     * Whether a privilege is granted, by ID. A {@link ClientPrivilege} name answers as {@link #get(ClientPrivilege)}
     * does. Any other ID is granted only if it was set: the developer privilege doesn't cover privileges this
     * library doesn't define.
     */
    public boolean get(String id) {
        ClientPrivilege builtIn = Privileges.builtIn(id);
        if (builtIn != null) {
            return get(builtIn);
        }
        return id != null && otherStates.getOrDefault(id, false);
    }

    /** Every stored state by ID: the {@link ClientPrivilege} values first, then the rest. */
    public Map<String, Boolean> getAllById() {
        Map<String, Boolean> all = new LinkedHashMap<String, Boolean>();
        for (Map.Entry<ClientPrivilege, Boolean> entry : states.entrySet()) {
            all.put(entry.getKey().name(), entry.getValue());
        }
        all.putAll(otherStates);
        return all;
    }

    /** Merges the event into the current state. Privileges the event doesn't mention are left alone. */
    public void applyEvent(ClientPrivilegesEvent event) {
        if (event == null) return;
        for (Map.Entry<String, Boolean> entry : event.getAllById().entrySet()) {
            set(entry.getKey(), entry.getValue());
        }
    }

    public ClientPrivilegesEvent toEvent() {
        ClientPrivilegesEvent event = new ClientPrivilegesEvent(getAll());
        for (Map.Entry<String, Boolean> entry : otherStates.entrySet()) {
            event.setPrivilege(entry.getKey(), entry.getValue());
        }
        return event;
    }
}
