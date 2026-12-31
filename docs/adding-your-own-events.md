# Adding your own events

[Back to the README](../README.md)

A client or plugin can add its own features, events and privileges without a change to Evolutions Core. Clients that
don't know them never see them. This page adds an emote feature for a made-up project, `myplugin`.

## 1. Pick the names

| Thing | Example |
|---|---|
| Namespace | `myplugin`, one that nobody has [reserved](features.md#feature-ids) |
| Feature | `myplugin:emotes` |
| Event type | `myplugin:EMOTE_PLAY`, in the same namespace as its feature |
| Privilege | `myplugin:emotes` |

Names are sent on the wire, so never change one after release. Type names without a namespace are reserved for this
library.

## 2. The client

This works in any language. The client doesn't have to register anything.

1. List `myplugin:emotes` in `features` in the [handshake response](handshake.md#the-response).
2. Handle the event when it arrives in packet 221, and send your own the same way:

```json
{ "protocol": 1, "type": "myplugin:EMOTE_PLAY", "data": { "emote": "wave" } }
```

Send it only if the server listed the feature too, or sent no list.

## 3. The server plugin

Write a class for the event:

```java
public class EmotePlayEvent extends JsonEvent {

    public static final String TYPE = "myplugin:EMOTE_PLAY";

    public String emote;    // both ways
    public String username; // server to client: who is playing it
    public String uuid;

    public EmotePlayEvent() { // decode needs a constructor without arguments
    }

    @Override
    public int getProtocol() {
        return 1;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public JsonObject toData() {
        JsonObject data = new JsonObject();
        data.addProperty("emote", emote);
        data.addProperty("username", username);
        data.addProperty("uuid", uuid);
        return data;
    }

    @Override
    public void fromData(JsonObject data) {
        emote = getString(data, "emote");
        username = getString(data, "username");
        uuid = getString(data, "uuid");
    }

    private static String getString(JsonObject data, String key) {
        return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsString() : null;
    }
}
```

Register it once, when the plugin starts:

```java
JsonEventRegistry.registerEventType(1, EmotePlayEvent.TYPE, EmotePlayEvent.class);
Features.register("myplugin:emotes", null, EmotePlayEvent.TYPE);
```

The second argument of `Features.register` is the first Beta Evolutions version that handles the events, for clients that
send no feature list. Leave it `null`: those clients then never get the event, and a released one would end the session
over it.

**Sending.** Ask the gate first, with what the client said in its handshake:

```java
HandshakeResponseEvent client = ...; // kept from the player's handshake
if (FeatureGate.canSend(client.getEffectiveClientType(), client.betaEvolutionsVersion, client.features,
        EmotePlayEvent.TYPE, null, false)) {
    // send JsonEventRegistry.encode(event) in packet 221
}
```

**Receiving.** Pass the JSON of an incoming packet 221 to `JsonEventRegistry.decode` and check for your class. Treat
what is in it as untrusted: set `username` and `uuid` yourself when passing an event on to other players.

The server also has to list `myplugin:emotes` in `HANDSHAKE_INITIATION`. That list belongs to whichever plugin runs the
handshake.

## 4. A privilege, if you need one

```java
Privileges.register("myplugin:emotes", "Emotes", "Allows playing emotes.", "myplugin.emotes");
```

The last argument is the permission node that grants it. It reaches the client in `CLIENT_PRIVILEGES`, and is denied
until then. See [Privileges](privileges.md).

## Rules the library enforces

- `core` and `rmc` are closed. Registering a feature or privilege in them throws.
- A feature keeps the minimum version it was first registered with. Registering it again with another one throws.
  Registering it again with the same one adds event types.
- An event type can belong to one feature, and a feature of yours can only own types in its own namespace.
  Registering anything else throws.
- A type belongs to whoever registered it first. `registerEventType` throws if another class already has it, so two
  plugins that pick the same name find out at startup. The types this library registers are the exception: a plugin
  can still replace the class for one of those.
- A type without a namespace that belongs to no feature is only ever sent to Beta Evolutions clients. That covers
  plugins from before 1.1.0: they keep working as they did, and need a namespaced type and a feature to reach any
  other client.


## Design advice

- Name players by username and UUID, as the standard events do. Entity IDs only mean something while the client is
  tracking that entity.
- One event holds at most 256,000 chars of JSON, and each char is two bytes on the wire. Send something large, such as a
  model or an animation, once, and refer to it by ID or hash after that.
- Limit how often you send. Something that moves needs a few updates a second at most, only when it changed, and only to
  players nearby.
- Players who join late or come into range missed the earlier events, so decide how they catch up.
- Add fields as optional later on. See [Changing the protocol](changing-the-protocol.md).
- For messages between copies of a client mod, [mod channels](mod-channels.md) (experimental) need no server plugin.

## Sharing your spec

You don't have to add your features to this library. A feature for one client or one server can live entirely in that
client and its plugin.

Major clients are encouraged to add theirs by pull request, in their own namespace. Other clients may want to support
the same features, and then they have one definition to work from. A pull request needs:

- the feature ID in `Features` and the event classes in `JsonEventRegistry`
- a sample of each event in `JsonEventRoundTripTest`
- the feature in [Features](features.md) and its events in [Events](events.md)

**Once your spec is here, this repository is the source of truth for it.** Other clients may be built against it, so:

- Change the spec here first, or together with the release that uses it. Don't ship a change that isn't here.
- If your client and this repository disagree, that is a bug. Correct whichever is wrong without breaking
  released clients.
- The rules in [Changing the protocol](changing-the-protocol.md) apply to it, the same as to `core`.

Adding a spec here doesn't oblige any other client to support it.
