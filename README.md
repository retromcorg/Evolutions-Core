# Evolutions Core

A common communication framework for Minecraft Beta 1.7.3 clients and servers. It gives them a shared way to do what the
vanilla protocol can't: a fuller tab list, voice chat, cookies, server transfers, world borders, client permissions and
more. Any client can implement it, in full or in part, and any server can support it.

It began as the private link between the [Beta Evolutions V2](https://github.com/retromcorg/Beta-Evolutions-V2) client
and the [ECC2](https://github.com/retromcorg/ECC2) server plugin. It is now defined on its own, and Beta Evolutions is
one client among those that can speak it. Some names and compatibility rules still show where it came from, because
released versions depend on them.

This repository holds two things:

- **The protocol**: a handshake, a list of named features, and JSON events. The
  [documentation](#documentation) covers all of it.
- **A Java library** that implements it: plain Java 8, with Gson as the only dependency. Using it is optional. A client
  in any language can work from the documentation.

## The protocol in short

Events travel in packet 221 in both directions: an int char count, then that many UTF-16 chars of JSON.

```json
{ "protocol": 1, "type": "HANDSHAKE_INITIATION", "data": { } }
```

Events are grouped into named features. A client says which features it implements, and the server only sends it events
that belong to those.

A session starts like this:

1. The client logs in with 41 in the dimension byte of its login packet.
2. The server sends `HANDSHAKE_INITIATION`.
3. The client answers with `HANDSHAKE_RESPONSE`: which client it is, and which features and privileges it supports.
4. The server sends `CLIENT_PRIVILEGES`, then events for the features they share.

## Documentation

| Document | What it covers |
|---|---|
| [Implementing a client](docs/implementing-a-client.md) | Start here to add support to a client: the steps and the rules |
| [Packets](docs/packets.md) | The login byte, packets 221 and 222, and the event envelope |
| [Handshake and session](docs/handshake.md) | The order of a session and how a client identifies itself |
| [Features](docs/features.md) | Every feature, who gets which event, and namespaces |
| [Events](docs/events.md) | Every event, with its fields and a sample |
| [Privileges](docs/privileges.md) | What a server can allow a client to do, and adding your own |
| [Cookies and transfer](docs/cookies-and-transfer.md) | Cookie scopes, lifetimes and limits, and moving players between servers |
| [Voice](docs/voip.md) | The voice protocol shared by every client: packets, audio, relay rules and test vectors |
| [Mod channels](docs/mod-channels.md) | Relaying messages between mods on different clients (experimental) |
| [Adding your own events](docs/adding-your-own-events.md) | A worked example of a feature, event and privilege in your own namespace |
| [Changing the protocol](docs/changing-the-protocol.md) | Compatibility rules, name shapes, limits and frozen quirks |
| [Oxide](docs/oxide.md) | How the Oxide client's own protocol compares, and what it needs to change to move to this one |

## The Java library

The library has the events, the packet codecs and the gating rules, for clients, server plugins and proxies alike.

```xml
<dependency>
    <groupId>org.retromc</groupId>
    <artifactId>evolutions-core</artifactId>
    <version>1.1.0</version>
</dependency>
```

It is published to `https://repository.johnymuffin.com/repository/maven-public/`. The library isn't installed on
servers or shipped with the game, so shade it into your jar. Don't relocate it: other plugins (ECC2-RMC) use these
classes by name through ECC2.

### What's in it

Everything lives under `org.retromc.evolutions.core`.

| Package | Contents |
|---|---|
| `events` | `JsonEvent` (base class) and `JsonEventRegistry` (encode, decode, type lookup) |
| `events.v1` | Every protocol 1 event, client and server side |
| `privileges` | `ClientPrivilege` (this library's privileges and their permission nodes), `Privileges` (every privilege by ID, including ones other projects register) and `ClientPrivilegeManager` |
| `cookies` | `CookieScope`, `CookieState`, and the key and value limits in `CookieRules` |
| `modchannels` | The channel ID rule in `ModChannelRules` |
| `protocol` | Packet 221 and 222 IDs and wire codecs, login connection type bytes, the feature list (`Features`) and the rule for who gets which event (`FeatureGate`) |
| `voip.v3` | The packets of voice protocol version 3 (`VoipPacketCodec`) and the header of an Opus packet (`OpusToc`) |
| `utils` | `SemVer` (version comparison) and `TagColor` (nametag colours) |

What stays out: anything that touches Minecraft, Bukkit or Poseidon classes. Each client and server keeps its own packet classes
(which delegate to the codecs here) and its own event handling.

## Building and releasing

```
mvn clean install
```

CI builds every push and pull request, and deploys to Nexus on a push to `main`: a `-SNAPSHOT` version goes to
`maven-snapshots`, anything else to `maven-releases`. Releases can't be overwritten, so to release, bump the version in
`pom.xml`, merge, then bump the version in the clients and servers that use it.

## Licence

MIT, see [LICENSE](LICENSE).
