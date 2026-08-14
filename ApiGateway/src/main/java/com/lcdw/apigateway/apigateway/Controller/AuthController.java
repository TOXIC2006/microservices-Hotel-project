package com.lcdw.apigateway.apigateway.Controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.lcdw.apigateway.apigateway.Config.JwtTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class AuthController {

    private final JwtTokenService jwtTokenService;

    public AuthController(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @GetMapping("/")
    public Mono<Map<String, String>> home() {
        return Mono.just(Map.of(
                "login", "/oauth2/authorization/google",
                "token", "/auth/token",
                "me", "/auth/me"
        ));
    }

    @GetMapping("/auth/token")
    public Mono<ResponseEntity<Map<String, Object>>> token(Authentication authentication) {
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String token = jwtTokenService.createToken(authentication);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("tokenType", "Bearer");
            response.put("token", token);
            response.put("email", attributes.get("email"));
            response.put("name", attributes.get("name"));

            return Mono.just(ResponseEntity.ok(response));
        }

        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Login with Google first to create a JWT")));
    }

    @GetMapping("/auth/me")
    public Mono<ResponseEntity<Map<String, Object>>> me(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            Jwt jwt = jwtAuthentication.getToken();
            return Mono.just(ResponseEntity.ok(Map.of(
                    "subject", jwt.getSubject(),
                    "email", jwt.getClaimAsString("email"),
                    "name", jwt.getClaimAsString("name")
            )));
        }

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            return Mono.just(ResponseEntity.ok(oauthToken.getPrincipal().getAttributes()));
        }

        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthenticated")));
    }
}
