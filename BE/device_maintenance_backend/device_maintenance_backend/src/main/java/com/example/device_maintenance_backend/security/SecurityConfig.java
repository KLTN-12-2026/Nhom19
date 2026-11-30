package com.example.device_maintenance_backend.security;

import com.example.device_maintenance_backend.api.ApiPaths;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:3000,http://127.0.0.1:3000}") List<String> origins) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type", "Authorization", "Accept"));
        cors.setExposedHeaders(List.of("Content-Disposition"));
        cors.setMaxAge(3600L);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(ApiPaths.V1 + "/**", cors);
        return source;
    }
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    AuthenticationManager authenticationManager(DatabaseUserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(encoder);
        return new ProviderManager(provider);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception {
        var adminUsers = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.ADMIN_USERS + "/**");
        var roleRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/roles/**");
        var devicesRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/devices/**");
        var deviceWrites = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/devices/**");
        var categoryRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/categories/**");
        var categoryWrites = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/categories/**");
        var locationRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/locations/**");
        var locationWrites = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/locations/**");
        var equipmentMove = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.PATCH, ApiPaths.V1 + "/equipment/{id}/location");
        var equipmentRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/equipment/**");
        var auditRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/audit-logs/**");
        var maintenanceRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/maintenance-requests/**");
        var scheduleReads = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/maintenance-schedules/**");
        var scheduleRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/maintenance-schedules/**");
        var technicianRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/technicians/**");
        var costRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/maintenance-costs/**");
        var notificationRoutes = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/notifications/**");
        var me = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/auth/me/**");
        var avatarRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/accounts/{id}/avatar");
        var dashboardRead = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET,ApiPaths.V1+"/dashboard");
        var logout = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, ApiPaths.V1 + "/auth/logout");
        var createAiSession = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, ApiPaths.V1 + "/ai/sessions");
        var aiSessionReads = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, ApiPaths.V1 + "/ai/sessions/**");
        var aiWorkflow = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, ApiPaths.V1 + "/ai/sessions/{sessionId}/*");
        var aiAttachments = PathPatternRequestMatcher.withDefaults().matcher(ApiPaths.V1 + "/ai/sessions/{sessionId}/attachments/**");
        var sendAiMessage = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, ApiPaths.V1 + "/ai/sessions/{sessionId}/messages");
        var bearerChallenge = new BearerTokenAuthenticationEntryPoint();
        AuthenticationEntryPoint unauthorized = (request, response, exception) -> {
            bearerChallenge.commence(request, response, exception);
            exceptionResolver.resolveException(request, response, null,
                    new InsufficientAuthenticationException("Valid access token required"));
        };

        var jwtAuthentication = new JwtAuthenticationConverter();
        jwtAuthentication.setJwtGrantedAuthoritiesConverter(jwt ->
                switch (String.valueOf(jwt.getClaims().get("roleId"))) {
                    case "1" -> List.of(new SimpleGrantedAuthority("ROLE_USER"));
                    case "2" -> List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    case "3" -> List.of(new SimpleGrantedAuthority("ROLE_TECHNICIAN"));
                    default -> List.of();
                });

        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.ignoringRequestMatchers(ApiPaths.V1 + "/auth/login", ApiPaths.V1 + "/auth/password-reset/**", ApiPaths.V1 + "/auth/me/**", ApiPaths.ADMIN_USERS + "/**",
                        ApiPaths.V1 + "/devices/**",
                        ApiPaths.V1 + "/categories/**",
                        ApiPaths.V1 + "/locations/**", ApiPaths.V1 + "/equipment/{id}/location",
                        ApiPaths.V1 + "/equipment/**",
                        ApiPaths.V1 + "/maintenance-requests/**",
                        ApiPaths.V1 + "/maintenance-schedules/**",
                        ApiPaths.V1 + "/technicians/**",
                        ApiPaths.V1 + "/maintenance-costs/**",
                        ApiPaths.V1 + "/notifications/**",
                        ApiPaths.V1 + "/ai/sessions",
                        ApiPaths.V1 + "/ai/sessions/{sessionId}/messages",
                        ApiPaths.V1 + "/ai/sessions/{sessionId}/attachments/**",
                        ApiPaths.V1 + "/ai/sessions/{sessionId}/diagnosis", ApiPaths.V1 + "/ai/sessions/{sessionId}/self-resolve", ApiPaths.V1 + "/ai/sessions/{sessionId}/repair-request",
                        ApiPaths.V1 + "/auth/logout"))
                .exceptionHandling(errors -> errors
                        .accessDeniedHandler((request, response, exception) ->
                                exceptionResolver.resolveException(request, response, null, exception))
                        .authenticationEntryPoint((request, response, exception) -> {
                            if (adminUsers.matches(request) || roleRead.matches(request) || deviceWrites.matches(request)
                                    || categoryWrites.matches(request)
                                    || locationWrites.matches(request) || equipmentMove.matches(request)
                                    || equipmentRoutes.matches(request)
                                    || auditRoutes.matches(request)
                                    || maintenanceRoutes.matches(request)
                                    || scheduleRoutes.matches(request)
                                    || technicianRoutes.matches(request)
                                    || costRoutes.matches(request)
                                    || notificationRoutes.matches(request)
                                    || createAiSession.matches(request)
                                    || aiSessionReads.matches(request)
                                    || aiWorkflow.matches(request) || aiAttachments.matches(request)
                                    || sendAiMessage.matches(request)
                                    || me.matches(request) || avatarRead.matches(request) || dashboardRead.matches(request) || logout.matches(request)) {
                                unauthorized.commence(request, response, exception);
                            } else {
                                exceptionResolver.resolveException(request, response, null,
                                        new AccessDeniedException("Forbidden", exception));
                            }
                        }))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(unauthorized)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthentication)))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/auth/password-reset/request",
                                ApiPaths.V1 + "/auth/password-reset/verify", ApiPaths.V1 + "/auth/password-reset/complete").permitAll()
                        .requestMatchers(avatarRead).authenticated()
                        .requestMatchers(createAiSession).hasAnyRole("USER", "TECHNICIAN")
                        .requestMatchers(aiSessionReads).hasAnyRole("USER", "TECHNICIAN")
                        .requestMatchers(aiWorkflow).hasAnyRole("USER", "TECHNICIAN")
                        .requestMatchers(aiAttachments).hasAnyRole("USER", "TECHNICIAN")
                        .requestMatchers(sendAiMessage).hasAnyRole("USER", "TECHNICIAN")
                        .requestMatchers(auditRoutes).hasRole("ADMIN")
                        .requestMatchers(dashboardRead).hasAnyRole("ADMIN","USER","TECHNICIAN")
                        .requestMatchers(adminUsers).hasRole("ADMIN")
                        .requestMatchers(notificationRoutes).hasAnyRole("ADMIN", "USER", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/equipment/{id}/cost-summary",
                                ApiPaths.V1 + "/devices/{id}/cost-summary").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/maintenance-requests/{id}/confirm-with-feedback").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/maintenance-requests/{id}/feedback").hasRole("USER")
                        .requestMatchers(HttpMethod.PUT, ApiPaths.V1 + "/maintenance-requests/{id}/feedback").hasRole("USER")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/maintenance-requests/{id}/costs").hasAnyRole("ADMIN", "TECHNICIAN")
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/maintenance-requests/{id}/costs").hasRole("TECHNICIAN")
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/maintenance-costs/{id}/approve",
                                ApiPaths.V1 + "/maintenance-costs/{id}/reject").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, ApiPaths.V1 + "/maintenance-costs/{id}").hasRole("TECHNICIAN")
                        .requestMatchers(costRoutes).hasAnyRole("ADMIN", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/technicians", ApiPaths.V1 + "/technicians/available",ApiPaths.V1+"/technicians/daily-capacity").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, ApiPaths.V1 + "/technicians/{id}/specializations").hasRole("ADMIN")
                        .requestMatchers(technicianRoutes).hasAnyRole("ADMIN", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET,ApiPaths.V1+"/maintenance-requests/creation-availability").hasRole("USER")
                        .requestMatchers(maintenanceRoutes).hasAnyRole("ADMIN", "USER", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET,ApiPaths.V1+"/maintenance-schedules/calendar").hasAnyRole("USER","TECHNICIAN")
                        .requestMatchers(scheduleReads).hasAnyRole("ADMIN", "TECHNICIAN")
                        .requestMatchers(scheduleRoutes).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/devices/{id}/maintenance-history")
                                .hasAnyRole("ADMIN", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/equipment/{id}/qr-code",
                                ApiPaths.V1 + "/devices/{id}/qr-code").hasAnyRole("ADMIN", "TECHNICIAN", "USER")
                        .requestMatchers(HttpMethod.POST, ApiPaths.V1 + "/equipment/{id}/qr-code",
                                ApiPaths.V1 + "/equipment/qr-codes/batch").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/equipment/code/{code}", ApiPaths.V1 + "/equipment/code",
                                ApiPaths.V1 + "/devices/code/{code}", ApiPaths.V1 + "/devices/code")
                                .hasAnyRole("ADMIN", "USER", "TECHNICIAN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/devices").hasAnyRole("ADMIN", "USER")
                        .requestMatchers(me, logout, roleRead, devicesRead).authenticated()
                        .requestMatchers(deviceWrites).hasRole("ADMIN")
                        .requestMatchers(categoryRead).hasAnyRole("ADMIN", "USER")
                        .requestMatchers(categoryWrites).hasRole("ADMIN")
                        .requestMatchers(locationRead).hasAnyRole("ADMIN", "USER", "TECHNICIAN")
                        .requestMatchers(locationWrites, equipmentMove).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, ApiPaths.V1 + "/hello").permitAll()
                        .anyRequest().denyAll())
                .build();
    }
}
