package org.retromc.evolutions.core.protocol;

import org.retromc.evolutions.core.events.JsonEventRegistry;
import org.retromc.evolutions.core.utils.SemVer;

import java.util.Collection;

/**
 * Decides whether a client can be sent an event or supports a feature. Servers and proxies share this so the rule
 * is the same everywhere.
 * <p>
 * A client that sent a feature list is judged by that list. A Beta Evolutions client that sent none predates
 * feature lists and is judged by its version, the way servers did before. Any other client without a list gets
 * only the events every client must handle.
 * <p>
 * A namespaced event type that no feature covers is sent to nobody: no released client is known to handle it, and a
 * Beta Evolutions client ends the session over an event type it doesn't know.
 */
public final class FeatureGate {

    private FeatureGate() {
    }

    /**
     * @param clientType         the client's type, see {@link ClientTypes}
     * @param betaEvoVersion     the client's version if it is a Beta Evolutions client, otherwise ignored
     * @param declaredFeatures   the feature list from the client's handshake, or null if it sent none
     * @param eventType          the event's {@code TYPE} string
     * @param explicitMinVersion a minimum Beta Evolutions version given by the caller, used for clients without a
     *                           feature list and for event types no feature covers. Null to use the feature's own.
     * @param sendToUnknown      what to do when a version can't be compared (local development builds)
     */
    public static boolean canSend(String clientType, String betaEvoVersion, Collection<String> declaredFeatures,
                                  String eventType, String explicitMinVersion, boolean sendToUnknown) {
        if (Features.isAlwaysAllowed(eventType)) {
            return true;
        }

        String feature = Features.forEventType(eventType);
        if (feature == null && JsonEventRegistry.isNamespacedType(eventType)) {
            return false; // The plugin has to register a feature for it first
        }
        if (declaredFeatures != null && feature != null) {
            return declaredFeatures.contains(feature);
        }

        // Left over: clients with no feature list, and bare event types no feature covers (plugins from before 1.1.0).
        // Only a Beta Evolutions client has a version that means anything here.
        if (!ClientTypes.BETA_EVOLUTIONS.equals(clientType)) {
            return false;
        }

        String minVersion = explicitMinVersion;
        if (minVersion == null) {
            minVersion = feature == null ? Features.ALL_VERSIONS : Features.legacyMinVersion(feature);
        }
        return versionAllows(betaEvoVersion, minVersion, sendToUnknown);
    }

    /**
     * Whether the client supports a feature. For checks that aren't about one event, such as the packet 222 ping.
     * Parameters as in {@link #canSend}.
     */
    public static boolean supports(String clientType, String betaEvoVersion, Collection<String> declaredFeatures, String feature) {
        if (declaredFeatures != null) {
            return declaredFeatures.contains(feature);
        }
        if (!ClientTypes.BETA_EVOLUTIONS.equals(clientType)) {
            return false;
        }
        return versionAllows(betaEvoVersion, Features.legacyMinVersion(feature), true);
    }

    /** @param minVersion as in {@link Features#legacyMinVersion}: null allows no version */
    private static boolean versionAllows(String version, String minVersion, boolean allowUnknown) {
        if (minVersion == null) {
            return false;
        }
        if (Features.ALL_VERSIONS.equals(minVersion)) {
            return true;
        }
        SemVer.Result result = SemVer.compare(version, minVersion);
        if (result == SemVer.Result.UNKNOWN) {
            return allowUnknown;
        }
        return result != SemVer.Result.OLDER;
    }
}
