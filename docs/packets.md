# Packets

[Back to the README](../README.md)

The protocol adds two packet IDs to a vanilla Beta 1.7.3 connection and reuses one byte of the login packet. All numbers
are big-endian, as Java's `DataOutput` writes them.

## Login packet: the connection type

The client puts its connection type in the dimension byte of its login packet.

| Value | Meaning |
|---|---|
| `41` | This client speaks the Evolutions protocol. The server answers with a handshake. |
| `40` | Beta Evolutions 1. No longer supported. |
| other | A plain client. The server sends it nothing from this protocol. |

Servers and proxies: mask the byte with `0x7F` before comparing it. Poseidon uses the top bit for something else
(plugin messaging support).

## Packet 221 (0xDD): JSON event

| Part | Type | Contents |
|---|---|---|
| Packet ID | 1 byte | `0xDD` |
| Length | int32 | How many chars follow |
| Body | that many uint16 | The JSON, as UTF-16 code units |

- Sent in both directions, one event per packet.
- The length counts chars (UTF-16 code units), not bytes. The body is twice that many bytes.
- At most 256,000 chars. A longer or negative length is a protocol error.

### The event envelope

The JSON is always one object with three keys:

```json
{ "protocol": 1, "type": "CENTER_MESSAGE", "data": { "message": "hello", "durationMs": 2000 } }
```

| Key | Type | Meaning |
|---|---|---|
| `protocol` | integer | Always 1. It never changes, see [Changing the protocol](changing-the-protocol.md). |
| `type` | string | Which event this is, see [Events](events.md). |
| `data` | object | The event's own fields. Missing or not an object is read as empty. |

## Packet 222 (0xDE): ping

| Part | Type | Contents |
|---|---|---|
| Packet ID | 1 byte | `0xDE` |
| Time | int64 | The server's `System.nanoTime()` |

- The server sends its clock, the client echoes the same eight bytes back, and the server measures the round trip.
- Only sent to clients with the `core:ping` feature. An unknown packet ID ends a vanilla connection, so a client without
  the feature must never be sent it.
