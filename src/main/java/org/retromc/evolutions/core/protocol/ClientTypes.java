package org.retromc.evolutions.core.protocol;

/**
 * Client type names sent in the handshake response. The field is a free string, so a client that isn't listed here
 * just sends its own name.
 */
public final class ClientTypes {

    /** The Beta Evolutions 2 client. Also assumed for a response that has betaEvolutionsVersion and no client type. */
    public static final String BETA_EVOLUTIONS = "BETA_EVOLUTIONS";

    private ClientTypes() {
    }
}
