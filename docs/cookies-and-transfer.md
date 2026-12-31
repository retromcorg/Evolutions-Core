# Cookies and transfer

[Back to the README](../README.md)

A server can keep small values on the client and read them back later, and can send a player to another server.

Cookies are the `core:cookies` feature: [`COOKIE_STORE`](events.md#cookie_store), [`COOKIE_REQUEST`](events.md#cookie_request), [`COOKIE_RESPONSE`](events.md#cookie_response).
Transfer is `core:transfer`: [`TRANSFER`](events.md#transfer).

- The server deletes a cookie by storing a null or missing value, or an `expiresAt` in the past.
- The client always answers a `COOKIE_REQUEST`, with a null or missing value when it has nothing to give.

## Limits

| Thing | Rule |
|---|---|
| Key | `^[a-z0-9_.-]{1,32}(:[a-z0-9_.-]{1,64})?$`, which is `name` or `namespace:name` |
| Value | At most 5,120 chars |

## Scope: who can read it back

| Scope | Visible to |
|---|---|
| `HOST_PORT` | The same host and port. The default. |
| `HOST` | Any port on the same host. |
| `DOMAIN` | Every host under `domain`, on any port. |

The rules for `domain`:

- It must be the server's own host or a parent of it. The client rejects the cookie otherwise.
- A parent can't be a public suffix such as `co.uk`. Check against the [Public Suffix List](https://publicsuffix.org),
  or unrelated servers could read each other's cookies.
- Left out, it is the registrable domain of the host: `example.co.uk` for `play.example.co.uk`.
- A server joined by IP address has no domain, so `DOMAIN` works like `HOST`.

## State: how long it lives

| State | Lifetime |
|---|---|
| `SESSION` | In memory until the connection ends. The default. |
| `PERSISTENT` | Saved to disk until it expires or is deleted. |
| `TRANSFER` | In memory, carried over one transfer, then cleared when the connection to the target ends. |
