# Voice, version 3

[Back to the README](../README.md)

The voice protocol shared by every client: Opus audio over UDP between a client and a voice relay. It is part of the
`core:voip` feature, offered through [`VOIP_OFFER`](events.md#voip_offer) with `compatabilityVersion` 3. Versions 1 and
2 are the older protocols of Beta Evolutions and Oxide, and don't work with it.

The Java classes are in `org.retromc.evolutions.core.voip.v3`. They cover the packets only. Sockets, audio and routing
are up to each client and server.

## Offers

```json
{
  "protocol": 1,
  "type": "VOIP_OFFER",
  "data": {
    "voipIP": "voice.example.com",
    "compatabilityVersion": 3,
    "voipPort": 24454,
    "token": "AAECAwQFBgcICQoLDA0ODw==",
    "maxBitrate": 64000,
    "keepaliveMs": 5000,
    "timeoutMs": 15000
  }
}
```

A server sends one offer for each version it runs, highest first. A client uses the highest it supports. It ignores a
lower one while it uses a higher one, and switches if a higher one arrives later. A new version 3 offer replaces the
current one.

`token` is 16 random bytes in base64, from a secure random generator and new for every offer. It identifies the player,
so there is no UUID in what a client sends. A token is valid until the server makes another for that player or the player
leaves the server. Never log it: anyone who has it can speak as that player.

## Session

1. The client sends `HELLO`, and again every second until it gets `HELLO_ACK`. It gives up after `timeoutMs`.
2. The relay answers every valid `HELLO` with `HELLO_ACK`. It sends voice only to clients that sent a `HELLO`.
3. The client sends `PING` every `keepaliveMs`, voice or not, and the relay answers each with `PONG`. Any valid packet
   counts as a sign of life. After `timeoutMs` without one, either side ends the session.
4. Whoever ends the session sends `BYE`. UDP may lose it, so the timeout still applies. After a `BYE` from the relay the
   client waits for a new offer. After its own, the client can start again with `HELLO` and the same token.

A session belongs to its token, not its address. When a valid packet comes from a new address, the relay sends to that
address from then on, so a changed NAT mapping doesn't end the call.

The relay never answers a packet without a valid token. The client drops packets that don't come from the relay's
address and port, or that don't carry its own token.

## Packets

Everything is big-endian and integers are unsigned unless noted. A packet is at most 1200 bytes. Voice from a client is at
most 1168, which leaves room for the 32 bytes the relay adds.

### Header, 20 bytes

| Offset | Field | Type | Notes |
|---|---|---|---|
| 0 | Magic | u8 | `0xBE`. Version 1 packets start with 0 or 1, so both can share a port. |
| 1 | Version | u8 | 3 |
| 2 | Type | u8 | See below |
| 3 | Flags | u8 | Send 0. Drop the packet if bit 0 is set, it is reserved for encryption. Ignore the rest. |
| 4 | Token | 16 bytes | The token of the client at this end, in both directions |

The relay must replace the speaker's token with the listener's own before it sends voice on.

### Types

| Type | Name | Direction | Payload |
|---|---|---|---|
| `0x01` | `HELLO` | client to relay | Extensions, to the end of the packet |
| `0x02` | `HELLO_ACK` | relay to client | Extensions, to the end of the packet |
| `0x03` | `PING` | both ways | 8 bytes, anything the sender likes |
| `0x04` | `PONG` | both ways | The 8 bytes of the `PING` |
| `0x05` | `BYE` | both ways | Reason (u8) |
| `0x10` | `VOICE` | both ways | See below |

`BYE` reasons: 0 unspecified, 1 leaving, 2 replaced by a newer session, 3 timeout, 4 relay shutting down, 5 not allowed.

### VOICE

Offsets are from the end of the header.

| Offset | Field | Type | Notes |
|---|---|---|---|
| 0 | Stream | u8 | 0 microphone, 1 music. A speaker can send both at once. |
| 1 | Codec | u8 | 0 Opus. 1 to 127 are reserved, 128 to 255 are for experiments. |
| 2 | Flags | u8 | Bit 0: the speaker goes quiet after this packet |
| 3 | Extension length | u8 | Bytes of extensions, 0 if none |
| 4 | Sequence | u32 | Up by one per packet of the stream |
| 8 | Timestamp | u32 | When the frame starts, in 1/48000 s |

From the relay to a client, these follow:

| Offset | Field | Type | Notes |
|---|---|---|---|
| 12 | Speaker | UUID, 16 bytes | |
| 28 | Mode | u8 | 0 positional, 1 direct |
| 29 | Category | u8 | 0 proximity, 1 party, 2 broadcast. For display only. |
| 30 | Range | u16 | How far the voice carries, in blocks, at least 1. 0 in direct mode. |
| 32 | X, Y, Z | 3 signed i32 | In 1/32 of a block. 0 in direct mode. |

Then the extensions, and then one codec frame that fills the rest of the packet. The frame can only be empty when flag
bit 0 is set, for a client that notices the end of speech after its last frame went out.

### Extensions

Each is an ID (u8), a length (u8) and that many bytes. Skip IDs you don't know. If an ID appears twice, the first counts. A
packet whose extensions don't add up to the given length is dropped. None are defined yet. IDs 0 to 127 are assigned
here, and 128 to 255 are for experiments. The relay passes the extensions of a voice packet on unchanged.

## Audio

Opus is mandatory, and the only codec a client may send by default. The relay doesn't convert audio, so another codec
would need a handshake feature of its own, and the relay would only send it to clients that list that feature.

The sample rate, frame size and bitrate are not in the packet because an Opus packet describes itself:

- **Sample rate**: each end picks its own from 8, 12, 16, 24 or 48 kHz. A decoder outputs at the rate it was created
  with, whatever the sender used. Opus has no 44.1 kHz, so resample first.
- **Frame size**: send 20, 40 or 60 ms, with 20 as the default. Shorter frames mean more packets for the relay to send.
  Accept any valid Opus packet up to 60 ms.
- **Channels**: send mono. Accept stereo, which a mono decoder mixes down.
- **Bitrate**: the sender's choice, up to `maxBitrate` for each stream, microphone and music alike. An offer without it
  sets no limit.

Everything else about capture and encoding is up to the client.

### Timing

- The sequence number goes up by one per packet sent, and stands still while the speaker is quiet.
- The timestamp goes up by the length of the audio, 960 for 20 ms, and keeps going up while the speaker is quiet.
- So a gap in the sequence is a lost packet, which the decoder should conceal. A jump in the timestamp without a gap in
  the sequence is a pause.
- Both may start anywhere and wrap from 2^32 - 1 to 0. Compare them by signed 32 bit difference.

Receivers keep a decoder, sequence and jitter buffer for each speaker and stream. Drop duplicates and packets too late
to play. Forget a stream after 2 seconds without packets, so that a speaker who reconnects can start from new numbers.

### Playback

How voice sounds is up to each client: the volume, how it fades with distance, and any panning or effects. The packet only
says what there is to work with.

- Positional: the voice comes from the given position. `range` is how far away the relay lets it be heard, so a client
  can fit its fade to that distance.
- Direct: the voice has no position, so distance doesn't apply.

## Relay rules

- The speaker, position, range, mode and category come from the server. A client never sends them. Refresh positions at
  least every few ticks, or voices lag behind players.
- Check that the player may speak on every voice packet (`VOIP_TALK`, and `VOIP_DJ` for stream 1). Drop streams other
  than 0 and 1.
- Enforce `maxBitrate`, since a client can ignore it. Measure the codec frames of each stream over about a second, allow
  some headroom because Opus varies from frame to frame, and drop what goes over.
- Drop Opus packets shorter than 20 ms or longer than 60 ms. The first two bytes give the length (`OpusToc`). The empty
  frame at the end of speech is not an Opus packet, so let it through.
- When a player would hear someone in two ways, such as a party member standing nearby, send the packet once.
- Use direct mode for parties. Never send the position of a player the listener shouldn't be able to locate.
- Don't send speakers their own voice.

## Compatibility

- Drop packets of an unknown type, codec or mode without an answer. Treat an unknown category as proximity, and an
  unknown `BYE` reason as unspecified.
- Ignore unknown flags, apart from bit 0 of the header, and bytes after the fixed fields of `PING`, `PONG` and `BYE`.
- New optional data is an extension or a field in the offer. A change to a fixed field needs a new version.

## Security

Packets are not encrypted. Someone who can read the traffic can listen, and can copy the token and speak as that player.
Someone who can't read it can't guess a token.

Encryption can come later without a new version: a handshake feature for clients that support it, a field in the offer,
and bit 0 of the header flags on encrypted packets.

## Test vectors

All use the token `000102030405060708090a0b0c0d0e0f`. Spaces are for reading only. The audio frame `480102` is not
real audio, but its first byte is that of a 20 ms mono frame.

`HELLO` and `HELLO_ACK` without extensions:

```
be030100 000102030405060708090a0b0c0d0e0f
be030200 000102030405060708090a0b0c0d0e0f
```

`PING` and `PONG` with `0102030405060708`, and `BYE` with reason 1:

```
be030300 000102030405060708090a0b0c0d0e0f 0102030405060708
be030400 000102030405060708090a0b0c0d0e0f 0102030405060708
be030500 000102030405060708090a0b0c0d0e0f 01
```

Client voice, stream 0, sequence 1, timestamp 960:

```
be031000 000102030405060708090a0b0c0d0e0f 00000000 00000001 000003c0 480102
```

Client voice, stream 1, end of speech, sequence 4294967295, timestamp 1920, extension 128 with `aabb`:

```
be031000 000102030405060708090a0b0c0d0e0f 01000104 ffffffff 00000780 8002aabb 480102
```

Client end of speech with an empty frame, stream 0, sequence 2, timestamp 1920:

```
be031000 000102030405060708090a0b0c0d0e0f 00000100 00000002 00000780
```

The first voice packet from the relay, from speaker `11111111-2222-3333-4444-555555555555`. Positional, proximity, range
128, at 1.5, 64, -2.5:

```
be031000 000102030405060708090a0b0c0d0e0f 00000000 00000001 000003c0
11111111222233334444555555555555 00 00 0080 00000030 00000800 ffffffb0 480102
```

The same, direct, party:

```
be031000 000102030405060708090a0b0c0d0e0f 00000000 00000001 000003c0
11111111222233334444555555555555 01 01 0000 00000000 00000000 00000000 480102
```
