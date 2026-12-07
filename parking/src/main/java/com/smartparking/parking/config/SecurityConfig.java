

package com.smartparking.parking.config;

import com.smartparking.parking.service.CustomUserDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    // PASSWORD ENCODER
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new LegacyCompatiblePasswordEncoder();
    }

    // AUTHENTICATION PROVIDER
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    // SECURITY CONFIGURATION
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // CSRF
            .csrf(csrf -> csrf.disable())

            // Authentication provider
            .authenticationProvider(authenticationProvider())

            // Authorization
            .authorizeHttpRequests(auth -> auth

                // PUBLIC PAGES - NO LOGIN REQUIRED
                .requestMatchers(
                        "/",
                        "/login",
                        "/register",
                        "/forgot-password",
                        "/verify-security",
                        "/reset-password",
                        "/error"
                ).permitAll()

                // PUBLIC STATIC RESOURCES
                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**",
                        "/favicon.ico"
                ).permitAll()

                // H2 DATABASE CONSOLE
                .requestMatchers("/h2-console/**").permitAll()

                // ADMIN PAGES
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // USER PAGES
                .requestMatchers("/user/**")
                .hasAnyRole("USER", "ADMIN")

                // ALL OTHER PAGES REQUIRE LOGIN
                .anyRequest().authenticated()
            )

            // LOGIN CONFIGURATION
            .formLogin(form -> form

                .loginPage("/login")

                .usernameParameter("username")
                .passwordParameter("password")

                .successHandler((request, response, authentication) -> {

                    boolean isAdmin = authentication.getAuthorities()
                            .stream()
                            .anyMatch(authority ->
                                    authority.getAuthority()
                                            .equals("ROLE_ADMIN"));

                    if (isAdmin) {
                        response.sendRedirect("/admin/dashboard");
                    } else {
                        response.sendRedirect("/user/slots");
                    }
                })

                .failureUrl("/login?error")

                .permitAll()
            )

            // LOGOUT
            .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                    .permitAll()
            );

        // H2 CONSOLE FRAME SUPPORT
        http.headers(headers ->
                headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}
