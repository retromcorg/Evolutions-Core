package org.retromc.evolutions.core.protocol;

/**
 * Values the client puts in the dimension byte of its login packet to tell the server which client it is.
 */
public final class ConnectionType {

    /** Beta Evolutions 1. No longer supported. */
    public static final byte BETA_EVOLUTIONS_V1 = 40;

    /**
     * Beta Evolutions 2, and any other client that speaks the same protocol. The server answers this with a
     * handshake initiation, and the client says which client it is in its handshake response.
     */
    public static final byte BETA_EVOLUTIONS_V2 = 41;

    /** Same value as {@link #BETA_EVOLUTIONS_V2}, under the name a client that isn't Beta Evolutions would look for. */
    public static final byte EVOLUTIONS_PROTOCOL = BETA_EVOLUTIONS_V2;

    private ConnectionType() {
    }
}
