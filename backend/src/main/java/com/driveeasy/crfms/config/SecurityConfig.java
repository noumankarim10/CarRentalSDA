package com.driveeasy.crfms.config;

import com.driveeasy.crfms.repository.RevokedTokenRepository;
import com.driveeasy.crfms.security.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.Map;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwt, RevokedTokenRepository revoked,
                                    UserDetailsServiceImpl users, ObjectMapper mapper) throws Exception {
        http.csrf(c -> c.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/refresh").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/branches", "/api/categories", "/api/vehicles", "/api/vehicles/*",
                        "/api/files/vehicles/*", "/api/billing/rates").permitAll()
                .requestMatchers("/api/**").authenticated()
                .anyRequest().permitAll())           // static React build + SPA routes
            .exceptionHandling(e -> e
                .authenticationEntryPoint((req, res, ex) -> write(res, mapper, 401, "Authentication required"))
                .accessDeniedHandler((req, res, ex) -> write(res, mapper, 403, "You do not have permission to do this")))
            .addFilterBefore(new JwtAuthFilter(jwt, revoked, users), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void write(HttpServletResponse res, ObjectMapper mapper, int status, String msg) throws java.io.IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        mapper.writeValue(res.getOutputStream(), Map.of("error", msg, "status", status));
    }
}
