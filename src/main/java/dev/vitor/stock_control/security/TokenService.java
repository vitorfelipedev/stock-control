package dev.vitor.stock_control.security;

import dev.vitor.stock_control.entity.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public TokenService(JwtEncoder jwtEncoder, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(User user){
        JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

        Instant now = Instant.now();
        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder().subject(user.getEmail()).issuer("stock-control").issuedAt(now).expiresAt(now.plusSeconds(jwtProperties.expirationSeconds())).claim("userId", user.getId()).claim("name", user.getName()).claim("role", user.getRole().name()).build();

        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(jwsHeader, jwtClaimsSet);
        return jwtEncoder.encode(jwtEncoderParameters).getTokenValue();
    }

    public Integer getExpirationSeconds(){
        return jwtProperties.expirationSeconds();
    }
}