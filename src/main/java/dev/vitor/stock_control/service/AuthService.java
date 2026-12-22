package dev.vitor.stock_control.service;

import dev.vitor.stock_control.dto.AuthResponseDTO;
import dev.vitor.stock_control.dto.LoginRequestDTO;
import dev.vitor.stock_control.dto.RegisterRequestDTO;
import dev.vitor.stock_control.entity.Role;
import dev.vitor.stock_control.entity.User;
import dev.vitor.stock_control.exception.EmailAlreadyExistsException;
import dev.vitor.stock_control.repository.UserRepository;
import dev.vitor.stock_control.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO dto){
        return registerWithRole(dto, Role.OPERATOR);
    }

    @Transactional
    public AuthResponseDTO registerAdmin(RegisterRequestDTO dto){
        return registerWithRole(dto, Role.ADMIN);
    }

    private AuthResponseDTO registerWithRole(RegisterRequestDTO dto, Role role){
        String normalizedEmail = normalizeEmail(dto.email());
        if(userRepository.existsByEmail(normalizedEmail)){
            throw new EmailAlreadyExistsException("Email já está cadastrado");
        }
        User user = new User();

        user.setName(dto.name());
        user.setEmail(normalizedEmail);
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(dto.password()));

        User savedUser = userRepository.save(user);
        String token = tokenService.generateToken(savedUser);
        return new AuthResponseDTO(token, "Bearer", tokenService.getExpirationSeconds(), role);
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO dto){
        String normalizedEmail = normalizeEmail(dto.email());
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(normalizedEmail, dto.password());
        Authentication authentication =  authenticationManager.authenticate(usernamePasswordAuthenticationToken);
        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new AuthenticationServiceException("Falha ao recuperar os dados do usuário autenticado");
        }
        String token = tokenService.generateToken(user);
        return new AuthResponseDTO(token, "Bearer", tokenService.getExpirationSeconds(), user.getRole());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}