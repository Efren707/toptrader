# 0052 - Key IP rate limits on one trusted header, named in configuration

- Status: Accepted
- Date: 2026-12-26

## Context

ADR 0034 keys the limits on endpoints without a session (register, demo login, password reset, email verification) on the first `X-Forwarded-For` value. That was meant to be the real client, because CloudFront sits in front. But proxies *append* to that header, so its first value is whatever the client sent. Sending a new made-up value with each request got a fresh limit every time. Restricting the port to CloudFront doesn't help, because the forged value arrives through CloudFront too.

The backend is also moving to a home server behind a Cloudflare Tunnel, where the client's address comes in a different header, while an AWS restore (ADR 0051) stays possible.

## Options considered

- **Hard-code `CF-Connecting-IP`** - least code, but an AWS restore would need a code change to get working limits.
- **The last `X-Forwarded-For` value, or a fixed number of proxies from the end** - standard and needs no vendor header, but silently wrong as soon as the number of proxies changes.
- **Spring's `server.forward-headers-strategy`** - built in, but it also changes how the scheme, host and port are read, which is more than this needs.
- **One trusted header, named in configuration** - a few lines of code, and each deployment names the header its own proxy overwrites.

## Decision

`toptrader.client-ip-header` (environment variable `TOPTRADER_CLIENT_IP_HEADER`) names the only header that's trusted. Behind Cloudflare it's `CF-Connecting-IP`. If it's unset, or a request lacks it, the direct connection's address is used. `X-Forwarded-For` is no longer read. This supersedes the client IP lookup in ADR 0034; its limits and per-user keys are unchanged.

## Consequences

- A client can't pick its own rate-limit key, as long as the named header is one the proxy always overwrites and the app can't be reached around the proxy.
- Leaving it unset behind a proxy is safe but strict: all visitors share the proxy's address, so five sign-ups an hour in total.
- An AWS restore needs an extra step so CloudFront sends a clean client IP. It's in the [restore runbook](../guides/aws-pause-restore-runbook.md) and hasn't been tried.
- Limits are per exact address. Someone with a block of IPv6 addresses can still rotate through them.
