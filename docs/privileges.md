# Privileges

[Back to the README](../README.md)

A privilege is something the server allows a client to do: fly, see through walls, use the minimap. The server sends
`CLIENT_PRIVILEGES`, which every client has to handle:

```json
{ "protocol": 1, "type": "CLIENT_PRIVILEGES", "data": { "privileges": {
    "FLY": true,
    "XRAY": false,
    "myclient:minimap": true
} } }
```

| ID | Defined by |
|---|---|
| `FLY`, no namespace | This library. These are the `ClientPrivilege` values and nobody else adds to them. |
| `myclient:minimap` | Another client or plugin, in a namespace of its own, same shape as a feature ID. |

## Rules

- An event merges into the state the client holds. A privilege that isn't in the event stays as it was.
- A privilege the server never sent has its default. For this library's that is `ClientPrivilege.isDefaultEnabled`.
  A namespaced privilege is denied until the server grants it.
- Ignore IDs you don't implement. An unknown ID is never an error.
- `DEVELOPER` grants every privilege this library defines, and no namespaced one.

`ClientPrivilegeManager` does all of this, and takes IDs as well as enum values.

A client says which privileges it honours in the `privileges` list of its handshake response. Privileges are
cooperative: the server can't check that a client enforces one. The list is the client's word that it does, so a
server can turn away a client that leaves out one it cares about (`Privileges.declares`), and
`ClientPrivilegesEvent.restrictedTo` cuts an event down to what the client listed. A client that sends no list is
sent everything, which is what released Beta Evolutions clients expect.

## Standard privileges

### Staff

| ID | Permission node | Default | What it does |
|---|---|---|---|
| `FLY` | `evolutions.client.fly` | off | Allows flight and setting flight speed. |
| `FULLBRIGHT` | `evolutions.client.fullbright` | off | Allows overriding client-side light levels. |
| `XRAY` | `evolutions.client.xray` | off | Allows seeing blocks and ores through walls. |
| `FREECAM` | `evolutions.client.freecam` | off | Allows client-side clipping through walls and flight. |
| `WORLD_EDIT` | `evolutions.client.world_edit` | off | Allows client-side world edit features. |
| `VANISH` | `evolutions.client.vanish` | off | Allows going invisible in-game. |
| `PLAYER_COLLISIONS` | `evolutions.client.player_collisions` | off | Allows disabling player collisions. |
| `TRACERS` | `evolutions.client.tracers` | off | Allows drawing lines to specific entities. |
| `CLIPBOARDTP` | `evolutions.client.clipboardtp` | off | Allows copying tppos clipboard commands automatically. |
| `QUICK_PLAYER_TELEPORT` | `evolutions.client.quick_player_teleport` | off | Allows teleporting directly to random players. |
| `LOGBLOCK_QUERY` | `evolutions.client.logblock_query` | off | Allows bulk client-side log block highlighting. |
| `LOGBLOCK_GHOST_BLOCKS` | `evolutions.client.logblock_ghost_blocks` | off | Allows creating client-side ghost blocks from log block. |
| `LOGBLOCK_ROLLBACK` | `evolutions.client.logblock_rollback` | off | Allows client-side log block rollback features. |
| `LMBD_EVIDENCE_UPLOAD` | `evolutions.client.lmbd.evidence_upload` | off | Allows uploading evidence directly to the LMBD system. |
| `GRIEF_ALERT_HANDLER` | `evolutions.client.grief_alert_handler` | off | Allows querying, teleporting, and updating grief alerts. |
| `STAFF_TELEPORT` | `evolutions.client.staff_teleport` | off | Allows teleporting to any specific coordinates. |
| `GLOBAL_STAFF_CHAT` | `evolutions.client.global_staff_chat` | off | Allows sending and receiving staff chat over Global Communications. |
| `WORLD_DOWNLOAD` | `evolutions.client.world_download` | off | Allows saving the server world the client loads to a singleplayer save. |

### Developer

| ID | Permission node | Default | What it does |
|---|---|---|---|
| `DEVELOPER` | `evolutions.client.developer` | off | Allows access to debug feature. |

### Special rank

| ID | Permission node | Default | What it does |
|---|---|---|---|
| `TIME_CONTROL` | `evolutions.client.time_control` | off | Allows overriding client-side world time. |
| `WEATHER_CONTROL` | `evolutions.client.weather_control` | off | Allows overriding client-side weather. |
| `CHAT_COLOR` | `evolutions.client.chat_color` | off | Allows real-time chat input coloring. |
| `CHAT_COLOR_RAINBOW` | `evolutions.client.chat_color.rainbow` | off | Allows sending rainbow (&r) chat messages. |
| `SIGN_COLOR` | `evolutions.client.sign_color` | off | Allows real-time sign input coloring. |
| `SIGN_COLOR_RAINBOW` | `evolutions.client.sign_color.rainbow` | off | Allows rainbow (&r) text on signs. |
| `CLIENT_WORLD_EDIT` | `evolutions.client.client_world_edit` | off | Allows making client-side world edit changes. |
| `LOGBLOCK_TOOL` | `evolutions.client.logblock_tool` | off | Allows single client-side log block highlighting. |

### All players

| ID | Permission node | Default | What it does |
|---|---|---|---|
| `PLAYER_LIST` | `evolutions.client.player_list` | off | Allows viewing the list of players online. |
| `PLAYER_LIST_COUNTRY` | `evolutions.client.player_list.country` | off | Allows viewing country flags on the tab list. |
| `VOIP_CONNECT` | `evolutions.client.voip.connect` | off | Allows connecting to the VOIP relay. This requires ECC2-RMC. |
| `VOIP_TALK` | `evolutions.client.voip.talk` | off | Allows transmitting voice audio. This requires ECC2-RMC. |
| `VOIP_DJ` | `evolutions.client.voip.dj` | off | Allows broadcasting an audio file over VOIP. This requires ECC2-RMC. |
| `QUICK_MINE` | `evolutions.client.quick_mine` | on | Allows faster mining by skipping the 'block hit delay'. |
| `PAINTING_SELECTOR` | `evolutions.client.painting_selector` | off | Allows choosing which painting is placed instead of a random one. |

### Fixed

| ID | Permission node | Default | What it does |
|---|---|---|---|
| `ALWAYS_ENABLED` | `evolutions.client.always_enabled` | on | This privilege is always enabled and cannot be disabled. |

On ECC2, a player who is op or has `evolutions.client.admin` is granted every privilege, except that `PAINTING_SELECTOR`
stays off on a server that can't change paintings.

## Adding your own privileges

A server plugin calls `Privileges.register("myclient:minimap", "Minimap", "Allows the minimap.", "myclient.minimap")`.
The last argument is the permission node that grants it. `Privileges.all()` then lists it next to this library's, so
a server can work out every player's privileges the same way, whoever defined them.
