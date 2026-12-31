# Changing the protocol

[Back to the README](../README.md)

Old clients and old servers stay in use for a long time, so changes have to work with both:

- Add fields as optional. Read them with a `has` check and a default, and never rename or remove one.
- Never change an event's `TYPE` string, a privilege ID (a `ClientPrivilege` name included), or a cookie enum name.
  They are sent by name.
- `core:mod_channels` is the exception while it is experimental.
- A new event needs a line in `JsonEventRegistry`, a sample in `JsonEventRoundTripTest`, and a feature in `Features`:
  either add its type to an existing feature or register a new one, with the first Beta Evolutions version that
  handles it, or `null` if only clients that list it do. Never rename a feature ID. They are sent by name.
- Update these docs with it: [Events](events.md) and [Features](features.md), or [Privileges](privileges.md).
- A plugin with its own events registers its own feature with `Features.register`.
- Anyone can propose a `core:` feature in a pull request, and it becomes standard when the pull request is accepted.
  Anything that only suits one client or server belongs in that project's own namespace.
- A client can keep its own spec to itself or add it here. Once it is here, this repository is the source of truth for
  it, and changes to it are made here. See [Sharing your spec](adding-your-own-events.md#sharing-your-spec).
- The limit on one packet 221 stays, and Core has no splitting or reassembly. An event with large content sends it once
  and refers to it by hash after that.
- The protocol number is 1 and stays 1. A feature that ever needs a complete rework, one that existing clients and
  servers can't ignore, becomes a new feature with a `.v2` suffix (`core:cookies.v2`) and new event types
  (`COOKIE_STORE_V2`). The old feature and its events stay as they are. A client that has both lists both, and the
  server uses the newest one it shares with the client. This should be rare: nearly every change fits in an optional
  field.

## Name shapes

| Thing | Pattern | Example |
|---|---|---|
| Feature ID | `^[a-z0-9_.-]{1,32}:[a-z0-9_.-]{1,32}$` | `core:player_list` |
| Event type, standard | Upper case, no namespace | `PLAYER_LIST` |
| Event type, third party | `^[a-z0-9_.-]{1,32}:[A-Z0-9_]{1,64}$`, same namespace as its feature | `myplugin:TRADE_OFFER` |
| Privilege ID, standard | `^[A-Z0-9_]{1,64}$` | `FLY` |
| Privilege ID, third party | Same as a feature ID | `myclient:minimap` |
| Mod channel ID | `^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,32})?$` | `mymod:main` |
| Cookie key | `^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,64})?$` | `mymod:session` |

## Size limits

| Thing | Limit |
|---|---|
| JSON in one packet 221 | 256,000 chars |
| Privileges read from one event | 512 |
| Cookie value | 5,120 chars |
| Mod channels per client | 16 by default |
| Mod message payload | 32,768 chars by default |

## Frozen quirks

Released versions depend on these, or might, so they stay.

| Key | Event | Quirk |
|---|---|---|
| `hardwareID` | `HANDSHAKE_RESPONSE` | Removed, but Beta Evolutions still sends an empty list because older servers need the key. Never read it. |
| `isBetaEvo` | `PLAYER_LIST` | Deprecated for `isEvo` and `clientType`. Still sent, because released clients need it. |
| `architectingSystem` | `HANDSHAKE_RESPONSE` | Means the CPU architecture. |
| `compatabilityVersion` | `VOIP_OFFER` | Misspelt. A new voice protocol takes the next number, listed under [`VOIP_OFFER`](events.md#voip_offer). [Version 3](voip.md) is the shared one. |
