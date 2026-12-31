package org.retromc.evolutions.core.voip.v3;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional fields, each {@code id (u8), length (u8), data}. This is how later revisions add to a packet: a reader
 * skips the IDs it doesn't know. IDs from {@link #FIRST_EXPERIMENTAL_ID} up are for experiments and are never
 * assigned. Immutable.
 */
public final class VoipExtensions {

    public static final int FIRST_EXPERIMENTAL_ID = 128;
    public static final int MAX_DATA_BYTES = 255;

    public static final VoipExtensions NONE = new VoipExtensions(new ArrayList<Entry>());

    private final List<Entry> entries;
    private final int size;

    private VoipExtensions(List<Entry> entries) {
        this.entries = entries;
        int total = 0;
        for (Entry entry : entries) {
            total += 2 + entry.data.length;
        }
        this.size = total;
    }

    /** A copy with one more extension at the end. */
    public VoipExtensions with(int id, byte[] data) {
        VoipProtocol.checkRange("Extension ID", id, 255);
        if (data == null || data.length > MAX_DATA_BYTES) {
            throw new IllegalArgumentException("Extension data is at most " + MAX_DATA_BYTES + " bytes");
        }
        List<Entry> copy = new ArrayList<Entry>(entries);
        copy.add(new Entry(id, data.clone()));
        return new VoipExtensions(copy);
    }

    /** The data of the first extension with this ID, or null if there is none. */
    public byte[] get(int id) {
        for (Entry entry : entries) {
            if (entry.id == id) {
                return entry.data.clone();
            }
        }
        return null;
    }

    /** Every ID present, known or not, in the order sent. */
    public List<Integer> ids() {
        List<Integer> ids = new ArrayList<Integer>();
        for (Entry entry : entries) {
            ids.add(entry.id);
        }
        return ids;
    }

    /** Encoded size in bytes. */
    public int size() {
        return size;
    }

    void write(ByteBuffer out) {
        for (Entry entry : entries) {
            out.put((byte) entry.id);
            out.put((byte) entry.data.length);
            out.put(entry.data);
        }
    }

    /** Reads exactly {@code length} bytes. Null if they run out in the middle of an extension. */
    static VoipExtensions read(ByteBuffer in, int length) {
        if (length > in.remaining()) {
            return null;
        }
        if (length == 0) {
            return NONE;
        }
        List<Entry> entries = new ArrayList<Entry>();
        int left = length;
        while (left > 0) {
            if (left < 2) {
                return null;
            }
            int id = in.get() & 0xFF;
            int dataLength = in.get() & 0xFF;
            left -= 2;
            if (dataLength > left) {
                return null;
            }
            byte[] data = new byte[dataLength];
            in.get(data);
            left -= dataLength;
            entries.add(new Entry(id, data));
        }
        return new VoipExtensions(entries);
    }

    private static final class Entry {
        private final int id;
        private final byte[] data;

        private Entry(int id, byte[] data) {
            this.id = id;
            this.data = data;
        }
    }
}
