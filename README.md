# Evolutions-Core

Protocol code shared by the [Beta Evolutions V2](https://github.com/retromcorg/Beta-Evolutions-V2) client and the
[ECC2](https://github.com/retromcorg/ECC2) server plugin. Both used to carry their own copy of this package, and the
copies drifted. Now there is one, and both depend on it.

Plain Java 8. The only dependency is Gson, which the consumer provides.

## What's in it

Everything lives under `org.retromc.evolutions.core`.

| Package | Contents |
|---|---|
| `events` | `JsonEvent` (base class) and `JsonEventRegistry` (encode, decode, type lookup) |
| `events.v1` | Every protocol 1 event, client and server side |
| `privileges` | `ClientPrivilege` (the privileges and their permission nodes) and `ClientPrivilegeManager` |
| `cookies` | `CookieScope`, `CookieState`, and the key and value limits in `CookieRules` |
| `modchannels` | The channel ID rule in `ModChannelRules` |
| `protocol` | Packet 221 and 222 IDs and wire codecs, login connection type bytes, per-feature minimum client versions |
| `utils` | `SemVer` (version comparison) and `TagColor` (nametag colours) |

What stays out: anything that touches Minecraft, Bukkit or Poseidon classes. Each side keeps its own packet classes
(which delegate to the codecs here) and its own event handling.

## The protocol in short

Events travel in packet 221 in both directions: an int char count, then that many UTF-16 chars of JSON.

```json
{ "protocol": 1, "type": "HANDSHAKE_INITIATION", "data": { } }
```

`JsonEventRegistry.decode` returns `null` for a type it doesn't know. Clients older than the version a feature was
added in disconnect on that feature's events, so the server checks `FeatureVersions` with `SemVer` before sending.

## Using it

```xml
<dependency>
    <groupId>org.retromc</groupId>
    <artifactId>evolutions-core</artifactId>
    <version>1.0.0</version>
</dependency>
```

It is published to `https://repository.johnymuffin.com/repository/maven-public/`. The library isn't installed on
servers or shipped with the game, so shade it into your jar. Don't relocate it: other plugins (ECC2-RMC) use these
classes by name through ECC2.

## Changing it

Old clients and old servers stay in use for a long time, so changes have to work with both:

- Add fields as optional. Read them with a `has` check and a default, and never rename or remove one.
- Never change an event's `TYPE` string, a `ClientPrivilege` name, or a cookie enum name. They are sent by name.
- A new event needs a line in `JsonEventRegistry`, a sample in `JsonEventRoundTripTest`, and, if older clients
  shouldn't get it, a constant in `FeatureVersions`.
- A change old clients can't ignore needs a new protocol number and a new `events.v2` package.

## Building and releasing

```
mvn clean install
```

CI builds every push and pull request, and deploys to Nexus on a push to `main`: a `-SNAPSHOT` version goes to
`maven-snapshots`, anything else to `maven-releases`. Releases can't be overwritten, so to release, bump the version in
`pom.xml`, merge, then bump the version in the client and in ECC2.

## Licence

MIT, see [LICENSE](LICENSE).
