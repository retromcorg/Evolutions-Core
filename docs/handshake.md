# Handshake and session

[Back to the README](../README.md)

The handshake is the only fixed order in the protocol. After it, either side sends events whenever it has something to
say.

| Step | From | What | Notes |
|---|---|---|---|
| 1 | Client | Login packet | [Connection type](packets.md#login-packet-the-connection-type) 41 in the dimension byte |
| 2 | Server | [`HANDSHAKE_INITIATION`](events.md#handshake_initiation) | Server name, tab list text, skin and cape URLs, the player's UUID, the server's features |
| 3 | Client | [`HANDSHAKE_RESPONSE`](events.md#handshake_response) | Which client it is, its features and its privileges |
| 4 | Server | [`CLIENT_PRIVILEGES`](events.md#client_privileges) | What this player may do on the client |
| 5 | Both | [Feature events](events.md) | Limited to the client's feature list |
| 6 | Both | [Ping](packets.md#packet-222-0xde-ping) | Repeats through the session, for clients with `core:ping` |
| 7 | Either | [`DISCONNECT`](events.md#disconnect) | Ends the protocol session with a reason. The player stays connected as a plain client |

A client can get more than one `HANDSHAKE_INITIATION` in a connection. A proxy may run its own handshake before the
server behind it does, and moving to another server starts a new one. Answer each one, and drop the state from the
session before it.

## The response

A client introduces itself in `HANDSHAKE_RESPONSE`:

```json
{ "protocol": 1, "type": "HANDSHAKE_RESPONSE", "data": {
    "accepted": true,
    "clientType": "MY_CLIENT",
    "clientVersion": "1.4",
    "features": ["core:player_list", "core:mod_channels", "core:ping", "myclient:thing"],
    "privileges": ["FLY", "FULLBRIGHT", "myclient:minimap"]
} }
```

| Field | Meaning |
|---|---|
| `clientType` | Which client this is. A free string; `ClientTypes` has the known ones. |
| `clientVersion` | The client's own version, in any format. The server never compares it. |
| `features` | The [feature IDs](features.md) the client implements. The server sends only events that belong to these. |
| `privileges` | The privilege IDs the client honours, see [Privileges](privileges.md). |
| `betaEvolutionsVersion` | Beta Evolutions clients only. A response with this and no `clientType` is a Beta Evolutions client. |

`accepted` false means the client won't speak the protocol, and nothing more is sent.

Every field is optional. A server without feature lists still accepts a Beta Evolutions client that sends them, and a
server with them still accepts a client that doesn't.

## Identifying the client

| The response has | The server treats it as |
|---|---|
| `clientType` | That client |
| `betaEvolutionsVersion` and no `clientType` | Beta Evolutions, which is what every released version sends |
| neither | An unknown client. It gets session events only, unless it sent a feature list |

Client type, version and hash are self-reported. Nothing in the protocol proves them, so don't treat them as
authentication.
