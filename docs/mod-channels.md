# Mod channels

[Back to the README](../README.md)

A relay that lets a mod on one client talk to the same mod on other clients, without the server knowing anything about
the mod. It is the `core:mod_channels` feature.

**Experimental.** These events may still change in ways the rest of the standard is not allowed to, so expect to follow
along if you build on them.

## Flow

1. The server sends [`MOD_CHANNELS_AVAILABLE`](events.md#mod_channels_available) with its limits. Clients send nothing on channels before this.
2. The client sends [`MOD_CHANNEL_REGISTER`](events.md#mod_channel_register) with every channel it listens on. Each send replaces the last set.
3. The server sends [`MOD_CHANNEL_PEERS`](events.md#mod_channel_peers) for a channel: the other players registered on it.
4. A client sends [`MOD_MESSAGE`](events.md#mod_message) with a scope. The server relays it to matching peers and adds the sender. It never
   reads the payload.

## Scopes

| `scope.type` | Goes to peers |
|---|---|
| `ALL` | Everywhere on the server |
| `WORLD` | In the sender's world |
| `RADIUS` | Within `scope.radius` blocks of the sender |
| `PLAYERS` | Named in `scope.players` |

## Limits

| Thing | Rule |
|---|---|
| Channel ID | `^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,32})?$` |
| Channels per client | Announced by the server, 16 unless it says otherwise |
| Payload | Announced by the server, 32,768 chars unless it says otherwise |
