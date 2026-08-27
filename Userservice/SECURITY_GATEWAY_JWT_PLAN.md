# API Gateway Security With Google Login And JWT

## Goal

Secure the hotel microservices project so users login once with Google through the API Gateway, then access all backend services using JWT-based authentication.

The API Gateway will be the public entry point. Services such as User Service, Hotel Service, Rating Service, Config Server, and Service Registry should not be directly accessed by normal users.

## Security Flow

1. User opens the API Gateway.
2. API Gateway redirects the user to Google Login.
3. Google authenticates the user.
4. API Gateway receives the authenticated Google user details.
5. API Gateway creates a JWT for that user.
6. Client sends the JWT in every request:

```text
Authorization: Bearer <jwt-token>
```

7. API Gateway validates the JWT.
8. API Gateway forwards the request to the correct microservice.
9. Each backend service also validates the JWT before allowing access.

## Why Use API Gateway Security

API Gateway security keeps authentication centralized.

Instead of adding Google Login separately in every microservice, only the API Gateway handles login. Backend services only validate JWT tokens.

This gives:

- One login system
- One public entry point
- Protected backend services
- Better control over routing
- Easier future role-based access

## API Gateway Dependencies

Add these dependencies in `ApiGateway/pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
```

## API Gateway Google Login YML

Add this in `ApiGateway/src/main/resources/application.yml`:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope:
              - openid
              - profile
              - email

jwt:
  secret: ${JWT_SECRET}
  expiration-ms: 86400000
```

## Google Console Setup

In Google Cloud Console, create OAuth credentials:

```text
Application type: Web application
Redirect URI: http://localhost:8084/login/oauth2/code/google
```

Set environment variables:

```text
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret
JWT_SECRET=your-long-secure-jwt-secret
```

## API Gateway Security Rules

The API Gateway should allow:

- `/login/**`
- `/oauth2/**`
- `/actuator/health`
- Public test endpoints if needed

The API Gateway should protect:

- `/users/**`
- `/Hotel/**`
- `/staff/**`
- `/Rating/**`

Example behavior:

```text
GET /Hotel/all
```

Without JWT:

```text
401 Unauthorized
```

With valid JWT:

```text
200 OK
```

## Backend Service Dependencies

Add this dependency to every protected microservice:

- User Service
- Hotel Service
- Rating Service

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

## Backend Service JWT YML

Each service should have JWT validation config.

Example:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          secret-key: ${JWT_SECRET}
```

All services must use the same `JWT_SECRET` if using symmetric JWT signing.

## Recommended Service Security Rule

Every backend service should:

- Permit `/actuator/health`
- Require JWT authentication for all API endpoints
- Avoid direct public access where possible

Example:

```java
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/actuator/health").permitAll()
                    .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> {
            }))
            .build();
}
```

## Service Access Design

Users should access services only through API Gateway:

```text
Client -> API Gateway -> User Service
Client -> API Gateway -> Hotel Service
Client -> API Gateway -> Rating Service
```

Avoid this:

```text
Client -> Hotel Service directly
Client -> Rating Service directly
Client -> User Service directly
```

## API Gateway Routes

The gateway routes stay responsible for forwarding traffic:

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: USER-SERVICE
              uri: lb://USER-SERVICE
              predicates:
                - Path=/users/**

            - id: RATING-SERVICE
              uri: lb://RATING-SERVICE
              predicates:
                - Path=/Rating/**

            - id: HOTELSERVICE
              uri: lb://HOTELSERVICE
              predicates:
                - Path=/Hotel/**,/staff/**
```

## Login And Token Response

After Google login succeeds, API Gateway should return or expose a JWT to the frontend.

Example response:

```json
{
  "token": "jwt-token-here",
  "email": "user@gmail.com",
  "name": "Google User"
}
```

Then the frontend stores the JWT and sends it with future requests:

```text
Authorization: Bearer jwt-token-here
```

## Best Practice

For learning and local development, using one shared `JWT_SECRET` across services is acceptable.

For production, prefer one of these:

- Use an authorization server
- Use asymmetric JWT signing with public/private keys
- Use Spring Authorization Server
- Use Keycloak/Auth0/Okta

## Final Target

After implementation:

- Google Login works from API Gateway
- API Gateway creates JWT
- API Gateway validates JWT for protected routes
- User Service validates JWT
- Hotel Service validates JWT
- Rating Service validates JWT
- Direct unauthenticated access is blocked
- All service access happens securely through API Gateway
