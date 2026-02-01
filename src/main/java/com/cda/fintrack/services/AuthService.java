package com.cda.fintrack.services;

import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import com.cda.fintrack.dtos.AuthRequestDTO;
import com.cda.fintrack.dtos.AuthResponseDTO;
import com.cda.fintrack.entites.AuditAction;
import com.cda.fintrack.entites.AuditEntityType;
import com.cda.fintrack.security.UserDetailsServiceImpl;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;
    private final AuditLogService auditLogService;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserDetailsServiceImpl userDetailsService,
                       AuditLogService auditLogService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.auditLogService = auditLogService;
    }

    public AuthResponseDTO login(AuthRequestDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            UserDetails userDetails = userDetailsService.loadUserByUsername(authentication.getName());
            String token = jwtService.generateToken(userDetails, Map.of("role", userDetails.getAuthorities()));
            auditLogService.logByEmail(
                    request.email(),
                    AuditAction.LOGIN_SUCCESS,
                    AuditEntityType.AUTH,
                    null,
                    "Login success");
            return new AuthResponseDTO(token);
        } catch (AuthenticationException ex) {
            auditLogService.logByEmail(
                    request.email(),
                    AuditAction.LOGIN_FAILED,
                    AuditEntityType.AUTH,
                    null,
                    "Login failed");
            throw ex;
        }
    }
}
