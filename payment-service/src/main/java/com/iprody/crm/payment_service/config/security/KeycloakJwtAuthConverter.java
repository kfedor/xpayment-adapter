package com.iprody.crm.payment_service.config.security;

import com.iprody.crm.payment_service.config.ApplicationPropertiesConfig;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class KeycloakJwtAuthConverter implements
        Converter<Jwt, AbstractAuthenticationToken> {

    private final ApplicationPropertiesConfig propertiesConfig;

    public KeycloakJwtAuthConverter(
            final ApplicationPropertiesConfig propertiesConfig
    ) {
        this.propertiesConfig = propertiesConfig;
    }

    @Override
    public AbstractAuthenticationToken convert(@NonNull final Jwt jwt) {
        Collection<? extends GrantedAuthority> jwtAuthorities =
                new JwtGrantedAuthoritiesConverter().convert(jwt);

        return new JwtAuthenticationToken(
                jwt,
                Stream.concat(
                        jwtAuthorities.stream(),
                        extractResourceRoles(jwt).stream()
                ).collect(Collectors.toSet())
        );
    }

    private Collection<? extends GrantedAuthority> extractResourceRoles(
            final Jwt jwt
    ) {
        Object resourceAccessObj =
                jwt.getClaim(
                        propertiesConfig.getJwt().getResourceAccessLabel()
                );
        if (!(resourceAccessObj instanceof Map<?, ?> resourceAccess)) {
            return Set.of();
        }

        Object clientAccessObj =
                resourceAccess.get(propertiesConfig.getService().getName());
        if (!(clientAccessObj instanceof Map<?, ?> clientAccess)) {
            return Set.of();
        }

        Object rolesObj =
                clientAccess.get(propertiesConfig.getJwt().getRolesLabel());
        if (!(rolesObj instanceof List<?> roles)) {
            return Set.of();
        }

        return roles.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .map(role -> new SimpleGrantedAuthority(
                        "ROLE_" + role.replace("-", "_")))
                .collect(Collectors.toSet());
    }
}
