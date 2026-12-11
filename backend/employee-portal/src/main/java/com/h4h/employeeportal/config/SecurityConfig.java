package com.h4h.employeeportal.config;

import com.h4h.employeeportal.employee.core.enumeration.UserStatusEnum;
import com.h4h.employeeportal.employee.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.*;
import org.springframework.web.cors.*;

import java.util.*;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserRepository users;

    @org.springframework.beans.factory.annotation.Value(
            "${portal.cors-origins:http://localhost:5173,http://127.0.0.1:5173}")
    private String[] trustedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public HttpSessionSecurityContextRepository contextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return name -> {
            var u = users.findByUsername(name)
                    .filter(v -> v.getStatus() == UserStatusEnum.ACTIVE)
                    .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
            var roles = new HashSet<>(u.getAdditionalRoles());
            roles.add(u.getRole());
            return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
                    .password(u.getPassword())
                    .roles(roles.stream().map(Enum::name).toArray(String[]::new))
                    .build();
        };
    }

    @Bean
    public org.springframework.security.authentication.AuthenticationManager authenticationManager(
            UserDetailsService details, PasswordEncoder encoder) {
        var provider = new org.springframework.security.authentication.dao.DaoAuthenticationProvider(details);
        provider.setPasswordEncoder(encoder);
        return new org.springframework.security.authentication.ProviderManager(provider);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        var c = new CorsConfiguration();
        c.setAllowedOrigins(Arrays.asList(trustedOrigins));
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        c.setAllowCredentials(true);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", c);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http, HttpSessionSecurityContextRepository repository, UserDetailsService details)
            throws Exception {
        http.cors(c -> {})
                .csrf(c -> c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .securityContext(c -> c.securityContextRepository(repository))
                .authorizeHttpRequests(a -> a.requestMatchers("/auth/csrf", "/auth/login", "/error")
                        .permitAll()
                        .requestMatchers("/core/user/**")
                        .hasRole("ADMIN")
                        .requestMatchers(org.springframework.http.HttpMethod.PATCH, "/core/absence/*/max-days")
                        .hasRole("ADMIN")
                        .requestMatchers("/core/**")
                        .hasAnyRole("ADMIN", "HR")
                        .requestMatchers("/portal/**", "/auth/**")
                        .authenticated()
                        .anyRequest()
                        .denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint((q, r, x) -> r.sendError(401, "Please sign in."))
                        .accessDeniedHandler((q, r, x) -> r.sendError(403, "Access denied.")))
                .logout(l -> l.logoutUrl("/auth/logout").logoutSuccessHandler((q, r, a) -> r.setStatus(204)))
                .addFilterAfter(
                        new org.springframework.web.filter.OncePerRequestFilter() {
                            @Override
                            protected void doFilterInternal(
                                    jakarta.servlet.http.HttpServletRequest request,
                                    jakarta.servlet.http.HttpServletResponse response,
                                    jakarta.servlet.FilterChain chain)
                                    throws java.io.IOException, jakarta.servlet.ServletException {
                                var context =
                                        org.springframework.security.core.context.SecurityContextHolder.getContext();
                                var auth = context.getAuthentication();
                                if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                                    try {
                                        var fresh = details.loadUserByUsername(auth.getName());
                                        context.setAuthentication(
                                                new org.springframework.security.authentication
                                                        .UsernamePasswordAuthenticationToken(
                                                        fresh, null, fresh.getAuthorities()));
                                    } catch (UsernameNotFoundException e) {
                                        context.setAuthentication(null);
                                        if (request.getSession(false) != null)
                                            request.getSession(false).invalidate();
                                    }
                                }
                                chain.doFilter(request, response);
                            }
                        },
                        org.springframework.security.web.context.SecurityContextHolderFilter.class);
        return http.build();
    }
}
