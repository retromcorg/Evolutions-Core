package org.retromc.evolutions.core.privileges;

import org.retromc.evolutions.core.protocol.Features;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Every privilege a server can grant a client, by ID. A privilege is sent by ID in CLIENT_PRIVILEGES, and a client
 * lists the IDs it honours in its handshake response.
 * <p>
 * An ID without a namespace ({@code FLY}) is one of this library's, and those are exactly the {@link ClientPrivilege}
 * values. Any other client or plugin defines its own as {@code namespace:name} ({@code myclient:minimap}), the same
 * shape as a feature ID, and registers it with {@link #register} so the server knows which permission node grants it.
 * <p>
 * A privilege the server hasn't sent keeps its default, and a namespaced one always defaults to denied.
 * Privileges are cooperative: the server can't check that a client enforces them.
 */
public final class Privileges {

    /** One of this library's privilege IDs: a {@link ClientPrivilege} name, or one a newer version added. */
    public static final Pattern BUILT_IN_ID_PATTERN = Pattern.compile("^[A-Z0-9_]{1,64}$");

    /** What a server needs to know to grant a privilege. */
    public static final class Definition {
        public final String id;
        public final String displayName;
        public final String description;
        public final String permissionNode;
        public final boolean defaultEnabled;

        Definition(String id, String displayName, String description, String permissionNode, boolean defaultEnabled) {
            this.id = id;
            this.displayName = displayName;
            this.description = description;
            this.permissionNode = permissionNode;
            this.defaultEnabled = defaultEnabled;
        }
    }

    private static final Map<String, Definition> DEFINITIONS = Collections.synchronizedMap(new LinkedHashMap<String, Definition>());
    private static final Map<String, ClientPrivilege> BUILT_IN = new HashMap<String, ClientPrivilege>();

    private Privileges() {
    }

    static {
        for (ClientPrivilege privilege : ClientPrivilege.values()) {
            BUILT_IN.put(privilege.name(), privilege);
            DEFINITIONS.put(privilege.name(), new Definition(privilege.name(), privilege.getDisplayName(),
                    privilege.getDescription(), privilege.getPermissionNode(), privilege.isDefaultEnabled()));
        }
    }

    /**
     * Register a privilege defined outside this library. It defaults to denied.
     *
     * @param id             {@code namespace:name} in a namespace this library doesn't reserve. Never change one once
     *                       released.
     * @param permissionNode the permission node that grants it
     * @throws IllegalArgumentException if the ID isn't namespaced, is in one of this library's namespaces, or is
     *                                  already registered with another permission node
     */
    public static void register(String id, String displayName, String description, String permissionNode) {
        if (!Features.isValidId(id)) {
            throw new IllegalArgumentException("Privilege ID must be namespace:name in lowercase, got: " + id);
        }
        if (Features.isLibraryNamespace(Features.namespaceOf(id))) {
            throw new IllegalArgumentException("Namespace " + Features.namespaceOf(id) + " is reserved, got: " + id);
        }
        if (permissionNode == null || permissionNode.trim().isEmpty()) {
            throw new IllegalArgumentException("Privilege " + id + " needs a permission node");
        }
        synchronized (DEFINITIONS) {
            Definition existing = DEFINITIONS.get(id);
            if (existing != null && !existing.permissionNode.equals(permissionNode)) {
                throw new IllegalArgumentException("Privilege " + id + " is already registered with permission node "
                        + existing.permissionNode);
            }
            DEFINITIONS.put(id, new Definition(id, displayName, description, permissionNode, false));
        }
    }

    /** True for an ID of either kind, registered or not. */
    public static boolean isValidId(String id) {
        return id != null && (BUILT_IN_ID_PATTERN.matcher(id).matches() || Features.isValidId(id));
    }

    /** The definition for an ID, or null if it isn't registered. */
    public static Definition get(String id) {
        return id == null ? null : DEFINITIONS.get(id);
    }

    /** The enum value for one of this library's IDs, or null for any other ID. */
    public static ClientPrivilege builtIn(String id) {
        return id == null ? null : BUILT_IN.get(id);
    }

    /** Every registered privilege, this library's first, in registration order. */
    public static List<Definition> all() {
        synchronized (DEFINITIONS) {
            return new ArrayList<Definition>(DEFINITIONS.values());
        }
    }

    /**
     * Whether a client said it honours a privilege.
     *
     * @param declared the privileges list from the client's handshake response, or null if it sent none
     * @return false when the client sent no list, since it then said nothing either way
     */
    public static boolean declares(Collection<String> declared, String id) {
        return declared != null && declared.contains(id);
    }
}
