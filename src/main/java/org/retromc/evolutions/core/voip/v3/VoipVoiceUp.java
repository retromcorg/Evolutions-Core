package org.retromc.evolutions.core.voip.v3;

/**
 * Voice from a client to the relay. It says nothing about who or where the speaker is: the relay knows the player
 * from the token and the position from the server. Immutable.
 */
public final class VoipVoiceUp extends VoipVoice {

    public VoipVoiceUp(int stream, int codec, int flags, long sequence, long timestamp, VoipExtensions extensions, byte[] frame) {
        super(stream, codec, flags, sequence, timestamp, extensions, frame);
    }

    /** One Opus packet without extensions. */
    public static VoipVoiceUp opus(int stream, long sequence, long timestamp, boolean end, byte[] frame) {
        return new VoipVoiceUp(stream, VoipProtocol.CODEC_OPUS, end ? VoipProtocol.VOICE_FLAG_END : 0, sequence, timestamp,
                VoipExtensions.NONE, frame);
    }

    @Override
    int maxDatagram() {
        return VoipProtocol.MAX_CLIENT_VOICE_BYTES;
    }
}
