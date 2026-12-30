package com.oosd.childstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/", "/css/**", "/js/**", "/images/**", "/error", "/error/**",
                                "/login", "/login/**").permitAll()
                        .requestMatchers("/products/**").hasRole("MANAGER")
                        .requestMatchers("/inventory/import", "/inventory/import/**",
                                "/inventory/imports", "/inventory/imports/**",
                                "/inventory/alerts", "/inventory/alerts/**")
                        .hasRole("MANAGER")
                        .requestMatchers("/inventory/**").hasAnyRole("MANAGER", "STAFF")
                        .requestMatchers("/catalog/**", "/pos/**", "/orders/**")
                        .hasAnyRole("MANAGER", "STAFF")
                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/error/403"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) ->
                                response.sendRedirect("/"))
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID"))
                .sessionManagement(session -> session
                        .sessionFixation(fixation -> fixation.newSession())
                        .sessionConcurrency(concurrency -> concurrency
                                .maximumSessions(1)))
                .build();
    }
}
