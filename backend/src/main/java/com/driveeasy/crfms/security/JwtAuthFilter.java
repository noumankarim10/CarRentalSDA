package com.driveeasy.crfms.security;

import com.driveeasy.crfms.repository.RevokedTokenRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * Reads "Authorization: Bearer <jwt>", rejects tokens on the server-side deny-list (logout) and
 * populates the SecurityContext. Created inside SecurityConfig (not a @Component) so it only runs in the security chain.
 */
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtUtil jwt; private final RevokedTokenRepository revoked; private final UserDetailsServiceImpl users;

    public JwtAuthFilter(JwtUtil jwt, RevokedTokenRepository revoked, UserDetailsServiceImpl users) {
        this.jwt = jwt; this.revoked = revoked; this.users = users;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims c = jwt.parse(h.substring(7));
                if (!revoked.existsByJti(c.getId())) {
                    AppPrincipal p = (AppPrincipal) users.loadUserByUsername(c.getSubject());
                    if (p.isEnabled()) {
                        var auth = new UsernamePasswordAuthenticationToken(p, null, p.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception ignored) {
                // invalid / expired / unknown user: continue unauthenticated -> 401 from the entry point
            }
        }
        chain.doFilter(req, res);
    }
}
