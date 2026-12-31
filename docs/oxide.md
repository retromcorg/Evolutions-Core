# Oxide and Evolutions Core

[Back to the README](../README.md)

[Oxide](https://github.com/OldSchoolMinecraft/Oxide) is a Rust client by Old School Minecraft. It has a protocol of its
own, Hydra, which is planned to move to Evolutions Core. This page compares the two and lists what Oxide needs to change.
It is based on the source of Oxide 1.2.2. The Hydra server plugin wasn't available, so what it does comes from Oxide's
comments and docs.

## How Hydra works today

1. Oxide sends 5 in the dimension byte of its login packet.
2. A Hydra server answers with packet 252: a host, a port, a version and a token.
3. Oxide opens a second TCP connection there, and both sides exchange binary messages on it.

## What maps to what

| Oxide | Evolutions Core | Status |
|---|---|---|
| Packet 252, `HELLO`, `WELCOME`, client name and version | [Handshake](handshake.md) | Covered |
| `PLAYER_LIST`: name, display name, client flag, ping | `core:player_list` | Covered, except which players have voice on |
| `PING` | `core:ping` | Covered |
| `PERMISSIONS`: nodes starting with `oxide` | [Privileges](privileges.md) in the `oxide` namespace, such as `oxide:staff_flight` | Covered, once a plugin registers them |
| `VOICE_CONFIG`, `VOICE_STATE` and the audio | `core:voip` with voice version 2 | Offer covered, see [Voice](#voice) |
| `EMOTE_PLAY`, `EMOTE_STOP`, `EMOTE_DENIED` | None | Oxide's to define, such as `oxide:emotes` |
| `CLIENT_STATUS` and `PLAYER_STATUS` (pet, classic walk), `PET_STATE` | None | Oxide's to define, such as `oxide:pets` |

Emotes and pets don't need to be in this library. `oxide` is reserved for Oxide, and
[Adding your own events](adding-your-own-events.md) shows the whole path. Other clients never see events for features
they don't list. Oxide can still add its spec here so that other clients can support it, see
[Sharing your spec](adding-your-own-events.md#sharing-your-spec).

Oxide has no equivalent of these, and could pick them up: `core:world_border`, `core:cookies`, `core:transfer`,
`core:typing`, `core:center_message` and `core:sound_from_url`.

## What Oxide needs to do

**Read packets 221 and 222.** Oxide disconnects on any packet ID it doesn't know, so this comes first.

**Send 41 in the login byte, in place of 5.** Every client that supports this protocol sends 41, and the
[handshake](handshake.md) says which client it is. The Hydra server plugin stops sending packet 252 and uses the
handshake and packet 221 instead.

Oxide versions already released still send 5. A server must never treat 5 as support for this protocol, because those
versions would disconnect on packet 221.

**Shrink emotes.** Oxide sends the whole clip as JSON each time, up to 262,144 bytes, which is over the limit of one
event. Its largest bundled clip is 157,642 bytes. Sending a clip once and naming it by hash would fit, and Oxide already
computes a hash of each clip.

**Name players differently.** Hydra uses entity IDs. Evolutions events use usernames and UUIDs.

## Voice

At launch, Oxide keeps its own voice protocol and offers it through [`VOIP_OFFER`](events.md#voip_offer) with
`compatabilityVersion` 2. The offer's address, port and code take the place of the ones in packet 252. Beta Evolutions
uses version 1 and ignores version 2, so players on the two clients can't hear each other yet. They can once both
implement [version 3](voip.md), the shared protocol.

Both use Opus, in mono with 20 ms frames, and version 3 keeps that. The rest differs between versions 1 and 2:

| | Oxide | Beta Evolutions |
|---|---|---|
| Transport | TCP, on the Hydra connection today | UDP, to a separate relay |
| Speaker | Entity ID | UUID |
| Position | Not sent, the client uses the entity's | Sent with every packet |
| Order and end of speech | Sequence number and end flag | None |
| Range | Set by the server, 48 blocks by default | 128 blocks, fixed |
| Parties | No | Yes |

Hydra also tells the client the range, the highest bitrate, whether the player may speak, and who has voice on. Nothing
in `VOIP_OFFER` carries those. Version 2 can keep sending them on its own connection.
