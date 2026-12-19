package dev.vitor.stock_control.security;

import dev.vitor.stock_control.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class ValidateActiveOAuth2TokenValidator implements OAuth2TokenValidator<Jwt> {
    private final UserRepository userRepository;

    public ValidateActiveOAuth2TokenValidator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        Long id = token.getClaim("userId");
        if(id != null && userRepository.existsByIdAndActiveTrue(id)){
            return OAuth2TokenValidatorResult.success();
        };

        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Usuário não possui acesso.",null ));
    }
}