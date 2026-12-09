package org.ims.inventory.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ims.inventory.security.AccountPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    /**
     * Перевірка JWT-токена під час обробки вхідного HTTP-запиту.
     * У разі успішної перевірки токена формується об'єкт автентифікації
     * та встановлюється в SecurityContext для подальшої авторизації запиту.
     *
     * @param request вхідний HTTP-запит
     * @param response HTTP-відповідь
     * @param filterChain ланцюг фільтрів
     * @throws ServletException у разі помилки обробки фільтра
     * @throws IOException у разі помилки введення-виведення
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims claims = jwtService.extractAllClaims(authHeader.substring(7));
                String accountId = claims.getSubject();

                String role = claims.get("role", String.class);
                Collection<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));

                AccountPrincipal principal = new AccountPrincipal(
                        Integer.valueOf(accountId),
                        null,
                        authorities,
                        true
                );

                var auth = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        authorities
                );

                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException e) {
                log.warn("JWT відхилено: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
