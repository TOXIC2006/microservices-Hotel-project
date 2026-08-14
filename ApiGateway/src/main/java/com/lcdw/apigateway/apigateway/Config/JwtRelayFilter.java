package com.lcdw.apigateway.apigateway.Config;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

@Configuration
public class JwtRelayFilter {

    @Bean
    public GlobalFilter relayJwtForGoogleLogin(JwtTokenService jwtTokenService) {
        return (exchange, chain) -> exchange.getPrincipal()
                .cast(Object.class)
                .map(principal -> {
                    if (principal instanceof OAuth2AuthenticationToken authentication
                            && exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION) == null) {
                        String token = jwtTokenService.createToken(authentication);
                        return exchange.mutate()
                                .request(request -> request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .build();
                    }
                    return exchange;
                })
                .defaultIfEmpty(exchange)
                .flatMap(chain::filter);
    }
}
