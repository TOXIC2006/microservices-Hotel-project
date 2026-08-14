# Hotel Microservices Security Plan

## Goal

Add centralized authentication at the API Gateway using Google Login, then protect downstream services like Hotel Service so requests should pass through the gateway.

## Planned Architecture

1. API Gateway handles user login with Google OAuth2.
2. Users access services through API Gateway routes.
3. API Gateway authenticates the user session.
4. API Gateway forwards authenticated requests to services like Hotel Service, User Service, and Rating Service.
5. Downstream services trust only authenticated requests from the gateway.

## API Gateway Changes

Add these dependencies to `ApiGateway/pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>
```

Add Google OAuth2 config to `ApiGateway/src/main/resources/application.yml`:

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
```

Create a WebFlux security config in API Gateway:

```java
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/", "/actuator/health", "/login/**", "/oauth2/**").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2Login(oauth2 -> {
                })
                .build();
    }
}
```

## Hotel Service Changes

Add this dependency to `hotel service/pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Hotel Service can then be protected so direct unauthenticated calls are rejected. A simple first step is to require a gateway authentication header, but the stronger production approach is JWT validation.

## Recommended Production Approach

Use Google login at the gateway, then issue or forward a JWT to backend services.

Backend services should validate JWTs using:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

This is better than trusting plain headers because services can verify the token signature.

## Google Console Setup

Create OAuth credentials in Google Cloud Console:

- Application type: Web application
- Authorized redirect URI:

```text
http://localhost:8084/login/oauth2/code/google
```

Set these environment variables before running API Gateway:

```text
GOOGLE_CLIENT_ID=your-client-id
GOOGLE_CLIENT_SECRET=your-client-secret
```

## Current Status

No security implementation is currently applied by this plan file. The previous code/config changes were reverted.
