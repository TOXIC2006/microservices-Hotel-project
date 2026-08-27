# Postman Testing Guide: API Gateway Google Login And JWT

## Important

Do not commit your Google client secret into Git.

Because the secret was shared in chat, rotate it in Google Cloud Console before using this in a real project.

Use environment variables:

```powershell
$env:GOOGLE_CLIENT_ID="875714441752-t10vmiq5uab93udiru79m3ihdn9rhf42.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="your-rotated-google-client-secret"
$env:JWT_SECRET="your-very-long-secure-jwt-secret-at-least-32-characters"
```

## Google Console Redirect URI

In Google Cloud Console, add this redirect URI:

```text
http://localhost:8084/login/oauth2/code/google
```

## Start Services

Start services in this order:

```text
1. service registery
2. configServer
3. demo / USER-SERVICE
4. hotel service / HOTELSERVICE
5. Rating service / RATING-SERVICE
6. ApiGateway
```

API Gateway runs on:

```text
http://localhost:8084
```

## Login With Google

Open this URL in your browser, not Postman:

```text
http://localhost:8084/oauth2/authorization/google
```

Login with Google.

After login succeeds, the browser should return to the API Gateway.

## Get JWT Token

In the same browser session, open:

```text
http://localhost:8084/auth/token
```

You should get a response like:

```json
{
  "tokenType": "Bearer",
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "your-email@gmail.com",
  "name": "Your Name"
}
```

Copy the `token` value.

## Test In Postman

In Postman, create a new request.

Go to the `Authorization` tab:

```text
Type: Bearer Token
Token: paste-your-jwt-token-here
```

Or add this header manually:

```text
Authorization: Bearer paste-your-jwt-token-here
```

## Test User Service Through API Gateway

```http
GET http://localhost:8084/users
Authorization: Bearer <token>
```

Expected:

```text
200 OK
```

Without token:

```text
401 Unauthorized
```

## Test Hotel Service Through API Gateway

```http
GET http://localhost:8084/Hotel
Authorization: Bearer <token>
```

If your controller uses a different route, use that exact route, for example:

```http
GET http://localhost:8084/Hotel/all
Authorization: Bearer <token>
```

Expected:

```text
200 OK
```

Without token:

```text
401 Unauthorized
```

## Test Rating Service Through API Gateway

```http
GET http://localhost:8084/Rating
Authorization: Bearer <token>
```

If your controller uses a specific route, use that route, for example:

```http
GET http://localhost:8084/Rating/getRatingbyuserid/usr_12345
Authorization: Bearer <token>
```

Expected:

```text
200 OK
```

Without token:

```text
401 Unauthorized
```

## Check Logged-In User

Use this endpoint to verify the token:

```http
GET http://localhost:8084/auth/me
Authorization: Bearer <token>
```

Expected response:

```json
{
  "subject": "...",
  "email": "your-email@gmail.com",
  "name": "Your Name"
}
```

## Common Problems

### 401 Unauthorized

The request is missing a valid JWT.

Fix:

```text
Authorization: Bearer <token>
```

### Google Redirect Error

Your redirect URI in Google Cloud Console is wrong.

Use exactly:

```text
http://localhost:8084/login/oauth2/code/google
```

### Invalid JWT

The services and API Gateway are not using the same `JWT_SECRET`.

Fix:

```text
Use the same JWT_SECRET for ApiGateway, User Service, Hotel Service, and Rating Service.
```

### Postman Cannot Login With Google Directly

For this project, login in the browser first, then copy the JWT from:

```text
http://localhost:8084/auth/token
```

Use that JWT in Postman.
