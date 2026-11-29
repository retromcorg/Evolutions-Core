package org.retromc.evolutions.core.protocol;

/**
 * Values the client puts in the dimension byte of its login packet to tell the server which client it is.
 */
public final class ConnectionType {

    /** Beta Evolutions 1. No longer supported. */
    public static final byte BETA_EVOLUTIONS_V1 = 40;

    /** Beta Evolutions 2. */
    public static final byte BETA_EVOLUTIONS_V2 = 41;

    private ConnectionType() {
    }
}
