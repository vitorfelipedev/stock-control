package dev.vitor.stock_control.entity;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority {
    ADMIN,
    OPERATOR;


    @Override
    public @Nullable String getAuthority() {
        return "ROLE_"+ name();
    }
}
