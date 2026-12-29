# User Auth architecture

## Boundaries

The browser is a plain static client served by Spring Boot. It never stores the access token in localStorage or sessionStorage. The API is the authorization boundary: the protected profile endpoint validates the JWT, the server-side session and the user subject before returning data.

## State

- `users`: synthetic user identity and BCrypt password hash.
- `auth_sessions`: refresh-token hash, expiry and revocation timestamp.
- Browser memory: current access JWT only.
- HttpOnly cookie: current refresh JWT, scoped to `/api/auth`, SameSite=Strict.

## Request sequence

```text
register/login -> access JWT + refresh cookie
dashboard API  -> bearer access JWT -> session/user checks -> own profile
reload         -> refresh cookie -> rotate hash + new access JWT
logout         -> revoke session + expire cookie
old refresh    -> reject and revoke session on reuse
```

CSRF is required for state-changing endpoints, while the read-only profile endpoint uses bearer authorization. No permissive CORS policy is configured; the local UI is same-origin with the API. Production deployment must use HTTPS and a production secret supplied outside source control.

## Deliberate limitation

Refresh rotation is single-use. Two simultaneous requests with the same refresh cookie can race; the observed behavior is `[200, 401]`, followed by session revocation. This preserves replay protection but can log out a multi-tab session. A grace-window or idempotent-rotation design would be a separate architectural change and is intentionally not part of this release.
