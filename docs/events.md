# Events

[Back to the README](../README.md)

Every event type the standard defines. The JSON travels in [packet 221](packets.md#packet-221-0xdd-json-event).

A path like `players[].username` is a field of each item in a list. A reader should treat every field as optional. A
sender must always include the ones marked Required, because the Java library drops the whole event without them.

| Event | Direction | Feature |
|---|---|---|
| [`HANDSHAKE_INITIATION`](#handshake_initiation) | server to client | none, every client handles it |
| [`HANDSHAKE_RESPONSE`](#handshake_response) | client to server | none, every client handles it |
| [`DISCONNECT`](#disconnect) | both ways | none, every client handles it |
| [`CLIENT_PRIVILEGES`](#client_privileges) | server to client | none, every client handles it |
| [`PLAYER_LIST`](#player_list) | both ways | `core:player_list` |
| [`CENTER_MESSAGE`](#center_message) | server to client | `core:center_message` |
| [`PLAYER_TYPING`](#player_typing) | both ways | `core:typing` |
| [`PLAYER_SKIN_OVERRIDE`](#player_skin_override) | server to client | `core:skin_override` |
| [`PLAYER_CAPE_OVERRIDE`](#player_cape_override) | server to client | `core:skin_override` |
| [`VOIP_OFFER`](#voip_offer) | server to client | `core:voip` |
| [`VOIP_PARTY_UPDATE`](#voip_party_update) | server to client | `core:voip` |
| [`PLAY_SOUND_FROM_URL`](#play_sound_from_url) | server to client | `core:sound_from_url` |
| [`WORLD_BORDER`](#world_border) | server to client | `core:world_border` |
| [`CUSTOM_DISCS`](#custom_discs) | server to client | `core:custom_discs` |
| [`PAINTING_SELECT`](#painting_select) | client to server | `core:painting_selector` |
| [`COOKIE_STORE`](#cookie_store) | server to client | `core:cookies` |
| [`COOKIE_REQUEST`](#cookie_request) | server to client | `core:cookies` |
| [`COOKIE_RESPONSE`](#cookie_response) | client to server | `core:cookies` |
| [`TRANSFER`](#transfer) | server to client | `core:transfer` |
| [`MOD_CHANNELS_AVAILABLE`](#mod_channels_available) | server to client | `core:mod_channels` |
| [`MOD_CHANNEL_REGISTER`](#mod_channel_register) | client to server | `core:mod_channels` |
| [`MOD_CHANNEL_PEERS`](#mod_channel_peers) | server to client | `core:mod_channels` |
| [`MOD_MESSAGE`](#mod_message) | both ways | `core:mod_channels` |
| [`STAFF_TELEPORT`](#staff_teleport) | both ways | `core:staff_teleport` |
| [`VANISH_STATE`](#vanish_state) | both ways | `core:vanish` |
| [`QUICK_PLAYER_TELEPORT`](#quick_player_teleport) | both ways | `core:quick_teleport` |
| [`LOGBLOCK_LOOKUP_RESULT`](#logblock_lookup_result) | server to client | `core:logblock` |
| [`LMBD_TOKEN`](#lmbd_token) | server to client | `core:lmbd` |
| [`LMBD_BAN`](#lmbd_ban) | server to client | `core:lmbd` |
| [`ACHIEVEMENT_UNLOCK`](#achievement_unlock) | server to client | `rmc:achievements` |
| [`ACHIEVEMENT_SYNC`](#achievement_sync) | both ways | `rmc:achievements` |
| [`ACHIEVEMENT_REMOVE`](#achievement_remove) | server to client | `rmc:achievements` |
| [`QUEST_DATA`](#quest_data) | server to client | `rmc:quests` |
| [`VILLAGE_CHANGE`](#village_change) | server to client | `rmc:village` |

## Session

### HANDSHAKE_INITIATION

Opens the session. Sent once the server sees connection type 41 in the login packet. Carries the server name, plugin name and version, tab list text, optional skin and cape URL templates, the player UUID and the features the server has enabled.

- Direction: server to client
- Feature: none, every client handles it

| Field | Type | Notes |
|---|---|---|
| `serverName` | string | Shown to the player. |
| `pluginName` | string | The server plugin that runs the handshake, such as ECC2. For display and logs only: use `features` to decide what the server supports. Older servers leave it out. |
| `pluginVersion` | string | The version of that plugin. |
| `tablistTopText` | string | Text above the tab list. |
| `tablistBottomText` | string | Text below the tab list. |
| `skinServerUrl` | string | URL template for skins. {username} is replaced with the player name. |
| `capeServerUrl` | string | URL template for capes, same placeholder. |
| `playerUuid` | UUID string | The player UUID as the server knows it. Older servers leave it out. |
| `features` | array of strings | The features the server has enabled. Older servers send no list: assume a feature is there. |

```json
{
  "protocol": 1,
  "type": "HANDSHAKE_INITIATION",
  "data": {
    "serverName": "RetroMC",
    "pluginName": "ECC2",
    "pluginVersion": "2.3.0",
    "tablistTopText": "top",
    "tablistBottomText": "bottom",
    "skinServerUrl": "https://skins.example",
    "capeServerUrl": "https://capes.example",
    "playerUuid": "11111111-2222-3333-4444-555555555555",
    "features": [
      "core:player_list",
      "core:mod_channels"
    ]
  }
}
```

### HANDSHAKE_RESPONSE

The client's answer. accepted false ends the exchange. Says which client this is, its version, the features it implements and the privileges it honours. Beta Evolutions also sends its version, Java, OS and a client hash.

- Direction: client to server
- Feature: none, every client handles it

| Field | Type | Notes |
|---|---|---|
| `betaEvolutionsVersion` | string | Beta Evolutions only. A response with this and no clientType counts as Beta Evolutions. |
| `javaVersion` | string | Beta Evolutions only. |
| `architectingSystem` | string | CPU architecture. The key is misspelt and frozen. |
| `operatingSystem` | string | Beta Evolutions only. |
| `clientHash` | string | Hash of the client build. |
| `hardwareID` | array of strings | Removed. Beta Evolutions sends an empty list because older servers need the key. Never read it, and other clients leave it out. |
| `accepted` | boolean | false means the client will not speak the protocol, and nothing more is sent. |
| `clientType` | string | Which client this is. A free string. |
| `clientVersion` | string | The client version in any format. The server never compares it. |
| `features` | array of strings | Feature IDs the client implements. No list at all is different from an empty list. |
| `privileges` | array of strings | Privilege IDs the client honours. New in 1.1.0. |

```json
{
  "protocol": 1,
  "type": "HANDSHAKE_RESPONSE",
  "data": {
    "betaEvolutionsVersion": "2.1.0",
    "javaVersion": "1.8.0_402",
    "architectingSystem": "amd64",
    "operatingSystem": "Windows 11",
    "clientHash": "hash",
    "hardwareID": [],
    "accepted": true,
    "clientType": "BETA_EVOLUTIONS",
    "clientVersion": "2.1.0",
    "features": [
      "core:player_list",
      "core:typing",
      "core:ping"
    ],
    "privileges": [
      "FLY",
      "FULLBRIGHT",
      "QUICK_MINE"
    ]
  }
}
```

### DISCONNECT

Ends the protocol session with a reason a person can read. The server then treats the player as a plain client.

- Direction: both ways
- Feature: none, every client handles it

| Field | Type | Notes |
|---|---|---|
| `reason` | string | Text a person can read. |

```json
{
  "protocol": 1,
  "type": "DISCONNECT",
  "data": {
    "reason": "bye"
  }
}
```

### CLIENT_PRIVILEGES

What this player may do on the client, by privilege ID. Merges into the state the client holds.

- Direction: server to client
- Feature: none, every client handles it

| Field | Type | Notes |
|---|---|---|
| `privileges` | object | Map of privilege ID to true or false. Keys the receiver does not know are ignored. |

```json
{
  "protocol": 1,
  "type": "CLIENT_PRIVILEGES",
  "data": {
    "privileges": {
      "FLY": true,
      "XRAY": false,
      "VOIP_DJ": true,
      "myclient:minimap": true
    }
  }
}
```

## Players and chat

### PLAYER_LIST

The online players for the tab list: names, groups, prefix, country, ping, nametag colour, vanish and staff flags. A client sends one to ask for a fresh copy.

- Direction: both ways
- Feature: `core:player_list`

| Field | Type | Notes |
|---|---|---|
| `players` | array of objects | Empty when a client sends this to ask for the list. |
| `players[].uuid` | UUID string | Required. |
| `players[].username` | string | Required. |
| `players[].displayName` | string |  |
| `players[].groups` | array of strings | Permission groups. |
| `players[].prefix` | string |  |
| `players[].suffix` | string |  |
| `players[].country` | string | For the flag in the tab list. |
| `players[].isEvo` | boolean | Whether that player's client speaks the Evolutions protocol. Older servers leave it out: use isBetaEvo. |
| `players[].clientType` | string | Which client that player is on, from its handshake. Missing when unknown. |
| `players[].isBetaEvo` | boolean | Deprecated: use isEvo and clientType. Whether that player is on Beta Evolutions. Servers still send it, because released clients need it. |
| `players[].ping` | integer | Required. Milliseconds. |
| `players[].tagColor` | string | A Minecraft colour name, such as DARK_RED. |
| `players[].isVanished` | boolean |  |
| `players[].isStaff` | boolean |  |

```json
{
  "protocol": 1,
  "type": "PLAYER_LIST",
  "data": {
    "players": [
      {
        "uuid": "11111111-2222-3333-4444-555555555555",
        "username": "Notch",
        "displayName": "Notch",
        "groups": [
          "admin"
        ],
        "prefix": "[Admin]",
        "suffix": "",
        "country": "SE",
        "isEvo": true,
        "clientType": "BETA_EVOLUTIONS",
        "isBetaEvo": true,
        "ping": 42,
        "tagColor": "DARK_RED",
        "isVanished": false,
        "isStaff": true
      }
    ]
  }
}
```

### CENTER_MESSAGE

Show a message in the centre of the screen for a set time.

- Direction: server to client
- Feature: `core:center_message`
- Since: Beta Evolutions 2.0.3

| Field | Type | Notes |
|---|---|---|
| `message` | string |  |
| `durationMs` | integer | How long to show it. |

```json
{
  "protocol": 1,
  "type": "CENTER_MESSAGE",
  "data": {
    "message": "hello",
    "durationMs": 2000
  }
}
```

### PLAYER_TYPING

Client: this player started or stopped typing. Server: everyone who is typing right now.

- Direction: both ways
- Feature: `core:typing`
- Since: Beta Evolutions 2.0.5

| Field | Type | Notes |
|---|---|---|
| `typing` | boolean | Client to server. true when the player starts typing, false when they stop. |
| `players` | array of objects | Server to client. Everyone typing right now. |
| `players[].username` | string |  |
| `players[].uuid` | UUID string |  |

Client to server:

```json
{
  "protocol": 1,
  "type": "PLAYER_TYPING",
  "data": {
    "typing": true
  }
}
```

Server to client:

```json
{
  "protocol": 1,
  "type": "PLAYER_TYPING",
  "data": {
    "players": [
      {
        "username": "Notch",
        "uuid": "11111111-2222-3333-4444-555555555555"
      }
    ]
  }
}
```

### PLAYER_SKIN_OVERRIDE

Use this skin URL for a player.

- Direction: server to client
- Feature: `core:skin_override`

| Field | Type | Notes |
|---|---|---|
| `username` | string |  |
| `skinUrl` | string |  |

```json
{
  "protocol": 1,
  "type": "PLAYER_SKIN_OVERRIDE",
  "data": {
    "username": "Notch",
    "skinUrl": "https://example.com/skin.png"
  }
}
```

### PLAYER_CAPE_OVERRIDE

Use this cape URL for a player.

- Direction: server to client
- Feature: `core:skin_override`

| Field | Type | Notes |
|---|---|---|
| `username` | string |  |
| `capeUrl` | string |  |

```json
{
  "protocol": 1,
  "type": "PLAYER_CAPE_OVERRIDE",
  "data": {
    "username": "Notch",
    "capeUrl": "https://example.com/cape.png"
  }
}
```

### VOIP_OFFER

Where the voice relay is and how to authenticate to it.

- Direction: server to client
- Feature: `core:voip`

| Field | Type | Notes |
|---|---|---|
| `sender` | UUID string | The player. Not in version 3. |
| `code` | string | Authenticates the client to the relay. Not in version 3. |
| `voipIP` | string |  |
| `compatabilityVersion` | integer | Which voice protocol the relay speaks, see below. The key is misspelt and frozen. |
| `voipPort` | integer |  |
| `token` | string | Version 3 only: 16 bytes in base64 that authenticate the client to the relay. Never log it. |
| `maxBitrate` | integer | Version 3 only, optional: the most bits per second to send per stream. |
| `keepaliveMs` | integer | Version 3 only, optional: how often to ping the relay. 5000 if left out. |
| `timeoutMs` | integer | Version 3 only, optional: how long to wait before giving up on the relay. 15000 if left out. |

| Version | Voice protocol | Used by |
|---|---|---|
| 1 | Beta Evolutions: UDP | Beta Evolutions |
| 2 | Oxide: TCP | Oxide, from the release that supports Evolutions Core |
| 3 | [Shared by every client](voip.md): UDP | None yet |

A client ignores an offer with a version it doesn't support, and keeps any voice connection it already has. The versions
don't work with each other. A server that runs more than one relay sends one offer for each version, highest first, and a
client uses the highest it supports. New clients should implement version 3.

```json
{
  "protocol": 1,
  "type": "VOIP_OFFER",
  "data": {
    "sender": "11111111-2222-3333-4444-555555555555",
    "code": "code",
    "voipIP": "127.0.0.1",
    "compatabilityVersion": 1,
    "voipPort": 24454
  }
}
```

### VOIP_PARTY_UPDATE

The members of the player's voice party.

- Direction: server to client
- Feature: `core:voip`

| Field | Type | Notes |
|---|---|---|
| `members` | array of objects |  |
| `members[].uuid` | UUID string |  |
| `members[].username` | string |  |

```json
{
  "protocol": 1,
  "type": "VOIP_PARTY_UPDATE",
  "data": {
    "members": [
      {
        "uuid": "11111111-2222-3333-4444-555555555555",
        "username": "Notch"
      }
    ]
  }
}
```

## World

### PLAY_SOUND_FROM_URL

Play audio from a URL as music or a sound effect, optionally at a position in the world.

- Direction: server to client
- Feature: `core:sound_from_url`

| Field | Type | Notes |
|---|---|---|
| `url` | string | Required. |
| `volume` | number | Default 1.0. |
| `pitch` | number | Default 1.0. |
| `soundType` | string | MUSIC or SFX. Default SFX. |
| `location` | object | Optional. Plays at this position in the world. |
| `location.x` | number |  |
| `location.y` | number |  |
| `location.z` | number |  |
| `overrideCurrentMusic` | boolean | Music only. |

```json
{
  "protocol": 1,
  "type": "PLAY_SOUND_FROM_URL",
  "data": {
    "url": "https://example.com/a.ogg",
    "volume": 0.5,
    "pitch": 1.5,
    "soundType": "MUSIC",
    "location": {
      "x": 1.0,
      "y": 64.0,
      "z": -3.5
    },
    "overrideCurrentMusic": true
  }
}
```

### WORLD_BORDER

Where the border of the current world runs, as circles and rectangles. Sent after every world change. An event with no shapes removes the border.

- Direction: server to client
- Feature: `core:world_border`
- Since: Beta Evolutions 2.1.1

| Field | Type | Notes |
|---|---|---|
| `shapes` | array of objects | Players may be anywhere inside the union. Empty removes the border. |
| `shapes[].type` | string | circle or rectangle. A client keeps types it cannot read. |
| `shapes[].x` | number | Circle centre. |
| `shapes[].z` | number | Circle centre. |
| `shapes[].radius` | number | Circles only. |
| `shapes[].minX` | number |  |
| `shapes[].maxX` | number |  |
| `shapes[].minZ` | number |  |
| `shapes[].maxZ` | number |  |

```json
{
  "protocol": 1,
  "type": "WORLD_BORDER",
  "data": {
    "shapes": [
      {
        "type": "circle",
        "x": 78.25,
        "z": -361.5,
        "radius": 30000.0
      },
      {
        "type": "rectangle",
        "minX": 30368.0,
        "maxX": 50528.0,
        "minZ": -10592.0,
        "maxZ": 9568.0
      }
    ]
  }
}
```

### CUSTOM_DISCS

Music discs that play audio from a URL, keyed by item metadata.

- Direction: server to client
- Feature: `core:custom_discs`

| Field | Type | Notes |
|---|---|---|
| `discs` | array of objects | Required. |
| `discs[].meta` | integer | Required. |
| `discs[].url` | string | Required. |
| `discs[].text` | string | Optional. |
| `discs[].version` | integer | Required. |

```json
{
  "protocol": 1,
  "type": "CUSTOM_DISCS",
  "data": {
    "discs": [
      {
        "meta": 1,
        "url": "https://example.com/disc.ogg",
        "text": "Example - Track",
        "version": 1
      }
    ]
  }
}
```

### PAINTING_SELECT

Which painting the player wants placed next, in place of a random one.

- Direction: client to server
- Feature: `core:painting_selector`

| Field | Type | Notes |
|---|---|---|
| `art` | string | The painting name. |

```json
{
  "protocol": 1,
  "type": "PAINTING_SELECT",
  "data": {
    "art": "Kebab"
  }
}
```

## Connection

### COOKIE_STORE

Store, replace or delete a cookie on the client. A null value or a past expiresAt deletes it.

- Direction: server to client
- Feature: `core:cookies`
- Since: Beta Evolutions 2.0.9

| Field | Type | Notes |
|---|---|---|
| `key` | string | name or namespace:name. |
| `value` | string | Up to 5,120 chars. null deletes the cookie. |
| `scope` | string | DOMAIN, HOST or HOST_PORT. Default HOST_PORT. |
| `state` | string | SESSION, PERSISTENT or TRANSFER. Default SESSION. |
| `expiresAt` | integer | Epoch milliseconds. A time in the past deletes the cookie. |
| `domain` | string | `DOMAIN` scope only, see [Cookies and transfer](cookies-and-transfer.md#scope-who-can-read-it-back). |

```json
{
  "protocol": 1,
  "type": "COOKIE_STORE",
  "data": {
    "key": "mymod:session",
    "value": "value",
    "scope": "HOST",
    "state": "PERSISTENT",
    "expiresAt": 1234567890
  }
}
```

### COOKIE_REQUEST

Ask for one cookie this server is allowed to see. The client always answers.

- Direction: server to client
- Feature: `core:cookies`
- Since: Beta Evolutions 2.0.9

| Field | Type | Notes |
|---|---|---|
| `requestId` | integer | Echoed in the response. |
| `key` | string |  |

```json
{
  "protocol": 1,
  "type": "COOKIE_REQUEST",
  "data": {
    "requestId": 7,
    "key": "mymod:session"
  }
}
```

### COOKIE_RESPONSE

Answer to COOKIE_REQUEST with the same requestId. value is null when the cookie is missing, expired or not visible to this server.

- Direction: client to server
- Feature: `core:cookies`
- Since: Beta Evolutions 2.0.9

| Field | Type | Notes |
|---|---|---|
| `requestId` | integer | The ID from the request. |
| `key` | string |  |
| `value` | string | null when the cookie is missing, expired or not visible to this server. |

```json
{
  "protocol": 1,
  "type": "COOKIE_RESPONSE",
  "data": {
    "requestId": 7,
    "key": "mymod:session",
    "value": "value"
  }
}
```

### TRANSFER

Disconnect and join another server. Cookies in the TRANSFER state go with the player.

- Direction: server to client
- Feature: `core:transfer`
- Since: Beta Evolutions 2.0.9

| Field | Type | Notes |
|---|---|---|
| `host` | string |  |
| `port` | integer | Default 25565. |

```json
{
  "protocol": 1,
  "type": "TRANSFER",
  "data": {
    "host": "play.example.com",
    "port": 25566
  }
}
```

### MOD_CHANNELS_AVAILABLE

The server runs the mod channel relay, with these limits. Clients register channels only after this.

- Direction: server to client
- Feature: `core:mod_channels`
- Since: Beta Evolutions 2.0.9
- Experimental: may still change, see [Mod channels](mod-channels.md)

| Field | Type | Notes |
|---|---|---|
| `maxChannels` | integer | Most channels one client may register. Default 16. |
| `maxPayloadChars` | integer | Longest payload the relay accepts. Default 32,768. |

```json
{
  "protocol": 1,
  "type": "MOD_CHANNELS_AVAILABLE",
  "data": {
    "maxChannels": 16,
    "maxPayloadChars": 4096
  }
}
```

### MOD_CHANNEL_REGISTER

The full set of mod channels the client listens on. Each send replaces the last.

- Direction: client to server
- Feature: `core:mod_channels`
- Since: Beta Evolutions 2.0.9
- Experimental: may still change, see [Mod channels](mod-channels.md)

| Field | Type | Notes |
|---|---|---|
| `channels` | array of objects | The full set. Each send replaces the last. |
| `channels[].id` | string | name or namespace:name, lowercase. |
| `channels[].version` | string | The mod version, shown to peers. |

```json
{
  "protocol": 1,
  "type": "MOD_CHANNEL_REGISTER",
  "data": {
    "channels": [
      {
        "id": "mymod:main",
        "version": "1.2.0"
      }
    ]
  }
}
```

### MOD_CHANNEL_PEERS

The other players registered on one channel.

- Direction: server to client
- Feature: `core:mod_channels`
- Since: Beta Evolutions 2.0.9
- Experimental: may still change, see [Mod channels](mod-channels.md)

| Field | Type | Notes |
|---|---|---|
| `channel` | string |  |
| `peers` | array of objects | The receiver is not included. |
| `peers[].username` | string |  |
| `peers[].uuid` | UUID string |  |
| `peers[].version` | string |  |

```json
{
  "protocol": 1,
  "type": "MOD_CHANNEL_PEERS",
  "data": {
    "channel": "mymod:main",
    "peers": [
      {
        "username": "Notch",
        "uuid": "11111111-2222-3333-4444-555555555555",
        "version": "1.2.0"
      }
    ]
  }
}
```

### MOD_MESSAGE

A mod-to-mod message relayed by the server, which never reads the payload. The client sends a scope (ALL, WORLD, RADIUS or PLAYERS). The server adds the sender.

- Direction: both ways
- Feature: `core:mod_channels`
- Since: Beta Evolutions 2.0.9
- Experimental: may still change, see [Mod channels](mod-channels.md)

| Field | Type | Notes |
|---|---|---|
| `channel` | string |  |
| `scope` | object | Client to server only. |
| `scope.type` | string | ALL, WORLD, RADIUS or PLAYERS. |
| `scope.radius` | number | With RADIUS. |
| `payload` | object | Any JSON object. The server never reads it. |
| `sender` | object | Server to client only. Always set by the server. |
| `sender.username` | string |  |
| `sender.uuid` | UUID string |  |
| `scope.players` | array of strings | With PLAYERS. |

Client to server:

```json
{
  "protocol": 1,
  "type": "MOD_MESSAGE",
  "data": {
    "channel": "mymod:main",
    "scope": {
      "type": "RADIUS",
      "radius": 64.0
    },
    "payload": {
      "hello": "world"
    }
  }
}
```

Server to client:

```json
{
  "protocol": 1,
  "type": "MOD_MESSAGE",
  "data": {
    "channel": "mymod:main",
    "sender": {
      "username": "Notch",
      "uuid": "11111111-2222-3333-4444-555555555555"
    },
    "payload": {
      "hello": "world"
    }
  }
}
```

## Staff tools

### STAFF_TELEPORT

The client asks to be moved to coordinates. The server checks the permission, teleports the player and echoes the event back.

- Direction: both ways
- Feature: `core:staff_teleport`

| Field | Type | Notes |
|---|---|---|
| `x` | number |  |
| `y` | number |  |
| `z` | number |  |
| `yaw` | number |  |
| `pitch` | number |  |

```json
{
  "protocol": 1,
  "type": "STAFF_TELEPORT",
  "data": {
    "x": 1.5,
    "y": 64.0,
    "z": -2.5,
    "yaw": 90.0,
    "pitch": 10.0
  }
}
```

### VANISH_STATE

The client asks to vanish or reappear. The server replies with the state the player is actually in.

- Direction: both ways
- Feature: `core:vanish`

| Field | Type | Notes |
|---|---|---|
| `state` | boolean | Requested by the client, confirmed by the server. |

```json
{
  "protocol": 1,
  "type": "VANISH_STATE",
  "data": {
    "state": true
  }
}
```

### QUICK_PLAYER_TELEPORT

The client names a player to teleport to. The server replies with whether it worked.

- Direction: both ways
- Feature: `core:quick_teleport`

| Field | Type | Notes |
|---|---|---|
| `username` | string | The player to teleport to. |
| `success` | boolean | Set by the server in its reply. |

```json
{
  "protocol": 1,
  "type": "QUICK_PLAYER_TELEPORT",
  "data": {
    "username": "Notch",
    "success": true
  }
}
```

### LOGBLOCK_LOOKUP_RESULT

One page of LogBlock results for a lookup. hasMore says whether more pages follow. action 0 is a break, 1 a place.

- Direction: server to client
- Feature: `core:logblock`

| Field | Type | Notes |
|---|---|---|
| `lookupId` | string | Required. Ties the pages of one lookup together. |
| `world` | string | Required. |
| `hasMore` | boolean | Required. true while more pages are coming. |
| `totalEntries` | integer | Required. Across all pages. |
| `entries` | array of objects | Required. |
| `entries[].time` | integer | Required. |
| `entries[].action` | integer | Required. 0 is a break, 1 is a place. |
| `entries[].username` | string | Required. |
| `entries[].x` | integer | Required. |
| `entries[].y` | integer | Required. |
| `entries[].z` | integer | Required. |
| `entries[].blockId` | integer | Required. |
| `entries[].blockData` | integer | Required. |
| `entries[].replacedBlockId` | integer | Optional. |
| `entries[].replacedBlockData` | integer | Optional. |

```json
{
  "protocol": 1,
  "type": "LOGBLOCK_LOOKUP_RESULT",
  "data": {
    "lookupId": "lookup-1",
    "world": "world",
    "hasMore": false,
    "totalEntries": 1,
    "entries": [
      {
        "time": 1767139200000,
        "action": 0,
        "username": "Notch",
        "x": 120,
        "y": 64,
        "z": -38,
        "blockId": 0,
        "blockData": 0,
        "replacedBlockId": 1,
        "replacedBlockData": 0
      }
    ]
  }
}
```

### LMBD_TOKEN

A token for uploading ban evidence to the Legacy Minecraft Ban Database.

- Direction: server to client
- Feature: `core:lmbd`
- Since: Beta Evolutions 2.0.1

| Field | Type | Notes |
|---|---|---|
| `token` | string |  |

```json
{
  "protocol": 1,
  "type": "LMBD_TOKEN",
  "data": {
    "token": "token"
  }
}
```

### LMBD_BAN

A ban was issued: target, admin, reason, duration and ban ID.

- Direction: server to client
- Feature: `core:lmbd`
- Since: Beta Evolutions 2.0.1

| Field | Type | Notes |
|---|---|---|
| `target` | UUID string | Required. |
| `targetUsername` | string | Required. |
| `admin` | UUID string | Required. |
| `adminUsername` | string | Required. |
| `banReason` | string | Required. |
| `banDuration` | integer |  |
| `banId` | string | Required. |

```json
{
  "protocol": 1,
  "type": "LMBD_BAN",
  "data": {
    "target": "11111111-2222-3333-4444-555555555555",
    "targetUsername": "Target",
    "admin": "66666666-7777-8888-9999-000000000000",
    "adminUsername": "Admin",
    "banReason": "griefing",
    "banDuration": 3600,
    "banId": "1234"
  }
}
```

## RetroMC (vendor)

### ACHIEVEMENT_UNLOCK

The player unlocked an achievement.

- Direction: server to client
- Feature: `rmc:achievements`
- Since: Beta Evolutions 2.0.6

| Field | Type | Notes |
|---|---|---|
| `achievementId` | string |  |
| `icon` | string |  |

```json
{
  "protocol": 1,
  "type": "ACHIEVEMENT_UNLOCK",
  "data": {
    "achievementId": "12",
    "icon": "icon"
  }
}
```

### ACHIEVEMENT_SYNC

The full list of unlocked achievement IDs. The client sends its own list so the server can reconcile.

- Direction: both ways
- Feature: `rmc:achievements`
- Since: Beta Evolutions 2.0.6

| Field | Type | Notes |
|---|---|---|
| `achievementIds` | array of strings |  |

```json
{
  "protocol": 1,
  "type": "ACHIEVEMENT_SYNC",
  "data": {
    "achievementIds": [
      "1",
      "2"
    ]
  }
}
```

### ACHIEVEMENT_REMOVE

Revoke an achievement.

- Direction: server to client
- Feature: `rmc:achievements`
- Since: Beta Evolutions 2.0.6

| Field | Type | Notes |
|---|---|---|
| `achievementId` | string |  |

```json
{
  "protocol": 1,
  "type": "ACHIEVEMENT_REMOVE",
  "data": {
    "achievementId": "3"
  }
}
```

### QUEST_DATA

Coins, daily streak and the daily and weekly quests with progress.

- Direction: server to client
- Feature: `rmc:quests`
- Since: Beta Evolutions 2.0.7

| Field | Type | Notes |
|---|---|---|
| `coins` | integer |  |
| `dailyStreak` | integer |  |
| `lastDailyCompletion` | integer |  |
| `last7Days` | array of booleans |  |
| `dailyQuests` | array of objects |  |
| `dailyQuests[].id` | string |  |
| `dailyQuests[].name` | string |  |
| `dailyQuests[].description` | string |  |
| `dailyQuests[].difficulty` | string |  |
| `dailyQuests[].questTypeName` | string |  |
| `dailyQuests[].category` | string |  |
| `dailyQuests[].rewardCoins` | integer |  |
| `dailyQuests[].progress` | integer |  |
| `dailyQuests[].targetAmount` | integer |  |
| `dailyQuests[].completed` | boolean |  |
| `dailyQuests[].material` | string |  |
| `dailyQuests[].creatureType` | string | Optional, like `material`. |
| `weeklyQuests` | array of objects | Same fields as `dailyQuests`. |

```json
{
  "protocol": 1,
  "type": "QUEST_DATA",
  "data": {
    "coins": 12,
    "dailyStreak": 3,
    "lastDailyCompletion": 99,
    "last7Days": [
      true,
      false,
      true,
      false,
      false,
      false,
      true
    ],
    "dailyQuests": [
      {
        "id": "q1",
        "name": "Mine",
        "description": "Mine stone",
        "difficulty": "EASY",
        "questTypeName": "MINE",
        "category": "DAILY",
        "rewardCoins": 5,
        "progress": 5,
        "targetAmount": 10,
        "completed": false,
        "material": "STONE"
      }
    ],
    "weeklyQuests": []
  }
}
```

### VILLAGE_CHANGE

The zone the player walked into: a region or a village, and whether they are a member.

- Direction: server to client
- Feature: `rmc:village`

| Field | Type | Notes |
|---|---|---|
| `zoneType` | string | REGION or VILLAGE. |
| `zoneName` | string |  |
| `villageID` | UUID string | Villages only. |
| `isMember` | boolean | Villages only. |

```json
{
  "protocol": 1,
  "type": "VILLAGE_CHANGE",
  "data": {
    "zoneType": "VILLAGE",
    "zoneName": "Spawn Town",
    "villageID": "66666666-7777-8888-9999-000000000000",
    "isMember": true
  }
}
```
