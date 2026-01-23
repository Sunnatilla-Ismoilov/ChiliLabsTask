# Chili Labs Task (Spring Boot 4 / Java 21)

**HOST:** http://localhost:3000

This API implements:

- Registration & login using an **identifier** (nickname OR email OR phone) + password
- Stateless authentication via **JWT**
- Avatar upload (multipart/form-data)
- WebSocket endpoint that pushes `avatar.changed` events when avatar changes
- User deletion (removes user + avatar and disconnects WebSockets)

All HTTP responses use **JSend**: `success | fail | error`.

---

## Group Auth

### Register a new user [POST /v1/auth/register]

You can register with **nickname**, **email**, or **phone** as the `identifier`.
No confirmation step is required.

**Request** (application/json)

```json
{
  "identifier": "john@example.com",
  "password": "Secret123!"
}
```

**Response 201** (application/json)

```json
{
  "status": "success",
  "data": {
    "user": {
      "id": "8ad8e0a0-2e2d-4dc4-9d9a-d7c702b29033",
      "nickname": null,
      "email": "john@example.com",
      "phone": null,
      "avatarUrl": null
    },
    "tokens": {
      "tokenType": "Bearer",
      "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "accessExpiresInSeconds": 900,
      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "refreshExpiresInSeconds": 2592000
    }
  }
}
```

**Response 409** (application/json)

```json
{
  "status": "fail",
  "data": {
    "message": "Identifier already in use",
    "identifier": "Already in use"
  }
}
```

### Login [POST /v1/auth/login]

**Request** (application/json)

```json
{
  "identifier": "john@example.com",
  "password": "Secret123!"
}
```

**Response 200** (application/json)

```json
{
  "status": "success",
  "data": {
    "user": { "id": "…", "nickname": null, "email": "john@example.com", "phone": null, "avatarUrl": null },
    "tokens": { "tokenType": "Bearer", "accessToken": "…", "accessExpiresInSeconds": 900, "refreshToken": "…", "refreshExpiresInSeconds": 2592000 }
  }
}
```

**Response 401** (application/json)

```json
{
  "status": "fail",
  "data": { "auth": "Invalid identifier or password" }
}
```

### Refresh tokens [POST /v1/auth/refresh]

**Request** (application/json)

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response 200** (application/json)

```json
{
  "status": "success",
  "data": {
    "user": { "id": "…", "nickname": null, "email": "john@example.com", "phone": null, "avatarUrl": null },
    "tokens": { "tokenType": "Bearer", "accessToken": "…", "accessExpiresInSeconds": 900, "refreshToken": "…", "refreshExpiresInSeconds": 2592000 }
  }
}
```

---

## Group Users

### Get current user [GET /v1/users/me]

Requires `Authorization: Bearer <accessToken>`.

**Request**

Headers:
```
Authorization: Bearer <accessToken>
```

**Response 200** (application/json)

```json
{
  "status": "success",
  "data": {
    "id": "8ad8e0a0-2e2d-4dc4-9d9a-d7c702b29033",
    "nickname": null,
    "email": "john@example.com",
    "phone": null,
    "avatarUrl": "http://localhost:3000/uploads/<userId>/<file>.jpg"
  }
}
```

### Upload avatar [POST /v1/users/me/avatar]

Requires `Authorization: Bearer <accessToken>`.
Field name: `avatar`

**Request** (multipart/form-data; boundary=---BOUNDARY)

Headers:
```
Authorization: Bearer <accessToken>
```

Body:
```
-----BOUNDARY
Content-Disposition: form-data; name="avatar"; filename="avatar.png"
Content-Type: image/png

<binary>
-----BOUNDARY--
```

**Response 200** (application/json)

```json
{
  "status": "success",
  "data": {
    "avatarUrl": "http://localhost:3000/uploads/<userId>/<file>.png"
  }
}
```

### Delete current user [DELETE /v1/users/me]

Deletes the user record and avatar file, and disconnects all WebSocket sessions for the user.

**Request**

Headers:
```
Authorization: Bearer <accessToken>
```

**Response 200** (application/json)

```json
{
  "status": "success",
  "data": { "deleted": true }
}
```

---

## Group WebSocket

### Connect (JWT required)

Endpoint:

- `ws://localhost:3000/ws?token=Bearer%20<accessToken>`
  - or send header `Authorization: Bearer <accessToken>` if your client supports it.

On successful connection the server sends:

```json
{
  "event": "connected",
  "data": { "userId": "<uuid>" }
}
```

When avatar changes, the server pushes:

```json
{
  "event": "avatar.changed",
  "data": { "avatarUrl": "http://localhost:3000/uploads/<userId>/<file>.jpg" }
}
```