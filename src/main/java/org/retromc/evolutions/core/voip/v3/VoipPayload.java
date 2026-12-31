package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;

/** What follows the header: a {@link VoipControl}, {@link VoipVoiceUp} or {@link VoipVoiceDown}. */
public abstract class VoipPayload {

    VoipPayload() {
    }

    /** One of the {@code TYPE_} constants in {@link VoipProtocol}. */
    public abstract int getType();

    /** Encoded size without the header. */
    abstract int size();

    /** Largest datagram, header included, this payload may be sent in. */
    int maxDatagram() {
        return VoipProtocol.MAX_DATAGRAM_BYTES;
    }

    abstract void write(ByteBuffer out);
}
