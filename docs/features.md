# Features

[Back to the README](../README.md)

A feature is a named group of events. A client lists the features it implements, and the server only sends it events that
belong to those. This matters because released Beta Evolutions clients end the session when they get an event type they
don't know.

The handshake, `DISCONNECT` and `CLIENT_PRIVILEGES` events belong to no feature and every client has to handle them.
`HANDSHAKE_INITIATION` carries the server's own `features` list, the ones it has enabled, so a
client knows what it can ask for. A server that sends no list is an older one: assume the feature is there.

No list and an empty list are different. An empty list means the client implements nothing.

## Who gets which event

`FeatureGate.canSend` is the whole rule:

- The client sent `features`: an event goes out if its feature is in the list.
- A Beta Evolutions client that sent no list predates feature lists. It is gated by version, using the first version
  each feature shipped in (`Features.legacyMinVersion`).
- Any other client that sent no list gets only the always-allowed events.
- A namespaced event type that no feature covers is sent to nobody.

## Feature list

Since is the first Beta Evolutions version that had the feature. It only matters for clients that send no list. The
headings are for reading only and aren't part of any ID.

### Players and chat

| Feature ID | Since | Events |
|---|---|---|
| `core:player_list` | every 2.x | [`PLAYER_LIST`](events.md#player_list) |
| `core:typing` | 2.0.5 | [`PLAYER_TYPING`](events.md#player_typing) |
| `core:center_message` | 2.0.3 | [`CENTER_MESSAGE`](events.md#center_message) |
| `core:skin_override` | every 2.x | [`PLAYER_SKIN_OVERRIDE`](events.md#player_skin_override), [`PLAYER_CAPE_OVERRIDE`](events.md#player_cape_override) |
| `core:voip` | every 2.x | [`VOIP_OFFER`](events.md#voip_offer), [`VOIP_PARTY_UPDATE`](events.md#voip_party_update) |

### World

| Feature ID | Since | Events |
|---|---|---|
| `core:world_border` | 2.1.1 | [`WORLD_BORDER`](events.md#world_border) |
| `core:sound_from_url` | every 2.x | [`PLAY_SOUND_FROM_URL`](events.md#play_sound_from_url) |
| `core:custom_discs` | every 2.x | [`CUSTOM_DISCS`](events.md#custom_discs) |
| `core:painting_selector` | every 2.x | [`PAINTING_SELECT`](events.md#painting_select) |

### Connection

| Feature ID | Since | Events |
|---|---|---|
| `core:ping` | 2.0.3 | none, [packet 222](packets.md#packet-222-0xde-ping) only |
| `core:cookies` | 2.0.9 | [`COOKIE_STORE`](events.md#cookie_store), [`COOKIE_REQUEST`](events.md#cookie_request), [`COOKIE_RESPONSE`](events.md#cookie_response) |
| `core:transfer` | 2.0.9 | [`TRANSFER`](events.md#transfer) |
| `core:mod_channels` (experimental) | 2.0.9 | [`MOD_CHANNELS_AVAILABLE`](events.md#mod_channels_available), [`MOD_CHANNEL_REGISTER`](events.md#mod_channel_register), [`MOD_CHANNEL_PEERS`](events.md#mod_channel_peers), [`MOD_MESSAGE`](events.md#mod_message) |

### Staff tools

| Feature ID | Since | Events |
|---|---|---|
| `core:vanish` | every 2.x | [`VANISH_STATE`](events.md#vanish_state) |
| `core:staff_teleport` | every 2.x | [`STAFF_TELEPORT`](events.md#staff_teleport) |
| `core:quick_teleport` | every 2.x | [`QUICK_PLAYER_TELEPORT`](events.md#quick_player_teleport) |
| `core:logblock` | every 2.x | [`LOGBLOCK_LOOKUP_RESULT`](events.md#logblock_lookup_result) |
| `core:lmbd` | 2.0.1 | [`LMBD_TOKEN`](events.md#lmbd_token), [`LMBD_BAN`](events.md#lmbd_ban) |

### RetroMC (vendor)

| Feature ID | Since | Events |
|---|---|---|
| `rmc:achievements` | 2.0.6 | [`ACHIEVEMENT_UNLOCK`](events.md#achievement_unlock), [`ACHIEVEMENT_SYNC`](events.md#achievement_sync), [`ACHIEVEMENT_REMOVE`](events.md#achievement_remove) |
| `rmc:quests` | 2.0.7 | [`QUEST_DATA`](events.md#quest_data) |
| `rmc:village` | every 2.x | [`VILLAGE_CHANGE`](events.md#village_change) |

## Feature IDs

An ID is `namespace:name` in lowercase (`Features.ID_PATTERN`). There are two kinds of namespace:

- `core` holds every feature the standard defines. There are no sub-groups: whether a feature is a staff tool or
  something every player sees is documentation, not part of its ID, so it can be regrouped without renaming anything.
- Every other namespace belongs to a vendor: a client, server or plugin that defines features of its own. It says who
  defined the wire format and doesn't limit who implements it. Any client can list `rmc:quests` if it speaks that
  format.

| Namespace | For |
|---|---|
| `core` | The standard |
| `rmc` | RetroMC's services, a vendor namespace that ships with this library |

`core:mod_channels` is experimental. Its events may still change in ways the other features are not allowed to, so
don't build on it yet without expecting to follow along.

Those two namespaces are reserved for this library (`Features.isLibraryNamespace`). Three more are reserved for other
projects, which define their own features in them:

| Namespace | Reserved for |
|---|---|
| `betaevo` | The Beta Evolutions client, for anything it defines outside the standard |
| `oxide` | The Oxide client, developed by Old School Minecraft |
| `bmc` | BetaMC |

## Adding your own features

Any project can define features and events in its own namespace without a change to this library. See
[Adding your own events](adding-your-own-events.md).
