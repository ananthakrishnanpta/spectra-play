package com.qshop.ecommerce.security;

import com.qshop.ecommerce.rbac.AppPermission;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtService jwtService,
            ShopUserDetailsService userDetailsService) {
        return new JwtAuthenticationFilter(jwtService, userDetailsService);
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost:43123",
                "http://127.0.0.1:43123"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * The original product controller is left unchanged. Its writes are gated here
     * by permission, and new endpoints repeat the same rules with method security.
     */
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            RestAuthenticationEntryPoint entryPoint,
            RestAccessDeniedHandler deniedHandler) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error", "/test", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**", "/uploads/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/products").hasAuthority(AppPermission.PRODUCT_WRITE.key())
                        .requestMatchers(HttpMethod.PUT, "/api/products/**").hasAuthority(AppPermission.PRODUCT_WRITE.key())
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasAuthority(AppPermission.PRODUCT_DELETE.key())
                        .requestMatchers(HttpMethod.POST, "/api/products/*/image").hasAuthority(AppPermission.PRODUCT_WRITE.key())
                        .requestMatchers(HttpMethod.PATCH, "/api/products/*/profile").hasAuthority(AppPermission.PRODUCT_WRITE.key())
                        .requestMatchers("/api/payments/**").hasAuthority(AppPermission.PAYMENT_CREATE.key())
                        .requestMatchers(HttpMethod.GET, "/api/orders/**").hasAuthority(AppPermission.ORDER_READ.key())
                        .requestMatchers("/api/account/**").hasAuthority(AppPermission.ACCOUNT_READ.key())
                        .requestMatchers(HttpMethod.GET, "/api/admin/users").hasAuthority(AppPermission.USER_READ.key())
                        .requestMatchers("/api/admin/**").hasAuthority(AppPermission.USER_MANAGE.key())
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
