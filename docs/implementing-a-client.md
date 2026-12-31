# Implementing a client

[Back to the README](../README.md)

A client can be useful with very little. These are the steps to a working one, in any language.

1. Put 41 (`ConnectionType.EVOLUTIONS_PROTOCOL`) in the dimension byte of the login packet.
2. Read and write [packet 221](packets.md).
3. Wait for `HANDSHAKE_INITIATION`, and answer each one with a `HANDSHAKE_RESPONSE` that names your client and lists its
   [features](features.md). Behind a proxy there can be more than one in a connection.
4. Handle `CLIENT_PRIVILEGES` and `DISCONNECT`.
5. Add features one at a time, and list each one once you handle all of its events. An empty list is valid.

Ignore event types, fields and privileges you don't know. If no `HANDSHAKE_INITIATION` arrives, the server doesn't
support the protocol, so carry on as a plain client. Do the same if nothing follows your response: servers on core 1.0.x
only accept Beta Evolutions.

For voice, implement [version 3](voip.md). Versions 1 and 2 aren't documented here.

Two features rely on parts that aren't documented here yet: the evidence upload behind `core:lmbd`, and the server
command that starts a `core:logblock` lookup.

## A minimal handshake response

```json
{ "protocol": 1, "type": "HANDSHAKE_RESPONSE", "data": {
    "accepted": true,
    "clientType": "MY_CLIENT",
    "clientVersion": "1.4",
    "features": ["core:player_list", "core:ping"],
    "privileges": ["FLY", "FULLBRIGHT"]
} }
```

[Handshake and session](handshake.md) explains each field.

## Rules every client follows

- List a feature only if you handle every event in it.
- List `core:ping` only if you registered packet 222 and echo it.
- Never disconnect over an event type, field or privilege you don't know.
- Treat a missing field as normal and fall back to a default.
- List in `privileges` only the ones you actually enforce. One the server never sent has its
  [default](privileges.md#standard-privileges), which is denied for nearly all of them.
- Send events only for features the server listed, when it sent a list.
- Start from a clean state on every `HANDSHAKE_INITIATION`. It can mean a proxy moved the player to another server.
- Treat URLs and transfer targets from a server as untrusted input.

## Adding your own

- Pick a [namespace](features.md#feature-ids) nobody reserved. Name features `myclient:thing`, event types
  `myclient:THING_HAPPENED` and privileges `myclient:thing`. [Adding your own events](adding-your-own-events.md) has a
  full example.
- For traffic between copies of a mod you may not need events at all. [Mod channels](mod-channels.md) (experimental)
  relay any JSON between clients through the server.
