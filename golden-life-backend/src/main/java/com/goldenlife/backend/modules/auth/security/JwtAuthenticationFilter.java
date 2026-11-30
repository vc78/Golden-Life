package com.goldenlife.backend.modules.auth.security;

import com.goldenlife.backend.modules.auth.constants.AuthConstants;
import com.goldenlife.backend.modules.auth.exception.InvalidTokenException;
import com.goldenlife.backend.modules.auth.exception.TokenExpiredException;
import com.goldenlife.backend.modules.auth.principal.GoldenLifeUserPrincipal;
import com.goldenlife.backend.modules.auth.repository.UserSessionRepository;
import com.goldenlife.backend.modules.auth.token.JwtClaims;
import com.goldenlife.backend.modules.auth.token.JwtTokenService;
import com.goldenlife.backend.modules.user.dto.response.AuthUserSnapshot;
import com.goldenlife.backend.modules.user.entity.UserStatus;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Validates Bearer JWT access tokens and verifies active session state when a session ID claim is present.
 * Global servlet registration is disabled via FilterRegistrationBean so it executes strictly inside
 * Spring Security's SecurityFilterChain once wired in SecurityConfig.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = AuthConstants.TOKEN_TYPE_BEARER + " ";

    private final JwtTokenService jwtTokenService;
    private final UserAuthIntegrationService userAuthIntegrationService;
    private final UserSessionRepository userSessionRepository;

    public JwtAuthenticationFilter(
            JwtTokenService jwtTokenService,
            UserAuthIntegrationService userAuthIntegrationService,
            UserSessionRepository userSessionRepository
    ) {
        this.jwtTokenService = jwtTokenService;
        this.userAuthIntegrationService = userAuthIntegrationService;
        this.userSessionRepository = userSessionRepository;
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            JwtClaims claims = jwtTokenService.parseAndValidateAccessToken(token);
            if (claims.sessionId() != null
                    && !userSessionRepository.existsBySessionIdAndRevokedAtIsNullAndExpiresAtAfter(
                    claims.sessionId(),
                    LocalDateTime.now())) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();
            if (existingAuth == null || existingAuth instanceof AnonymousAuthenticationToken) {
                AuthUserSnapshot snapshot = userAuthIntegrationService.findByUserId(claims.userId())
                        .orElse(null);

                if (snapshot != null && snapshot.accountStatus() != UserStatus.BLOCKED
                        && snapshot.accountStatus() != UserStatus.INACTIVE) {
                    GoldenLifeUserPrincipal principal = GoldenLifeUserPrincipal.fromSnapshot(snapshot, claims.sessionId());
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (TokenExpiredException | InvalidTokenException ex) {
            log.debug("Rejected Bearer token on URI {}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
