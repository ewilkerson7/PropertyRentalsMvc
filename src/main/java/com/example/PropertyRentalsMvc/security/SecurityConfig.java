package com.example.PropertyRentalsMvc.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
      //  new BCryptPasswordEncoder().encode("password123")
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Static resources & WebJars (Bootstrap, jQuery, DataTables)
                        .requestMatchers("/webjars/**", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                        // Public Web/Mobile Views for Prospective Tenants
                        .requestMatchers(HttpMethod.GET, "/", "/properties", "/properties/search", "/properties/{id}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/inquiries/property/{propertyId}").permitAll()
                        .requestMatchers("/staff/login").permitAll()

                        // Public REST API Endpoints (Read properties & submit inquiries)
                        .requestMatchers(HttpMethod.GET, "/api/properties", "/api/properties/search", "/api/properties/{id}", "/api/features").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/inquiries/property/{propertyId}").permitAll()

                        // Office Staff / Admin Protected Routes
                        .requestMatchers("/properties/new", "/properties/*/edit", "/properties/*/delete",
                                "/properties/*/features/**", "/properties/*/photos/**").hasAnyRole("OFFICE_STAFF", "ADMIN")
                        .requestMatchers("/features/**", "/inquiries/**").hasAnyRole("OFFICE_STAFF", "ADMIN")
                        .requestMatchers("/staff/**").hasRole("ADMIN")

                        // Protected REST API Mutations
                        .requestMatchers("/api/properties/**", "/api/features/**", "/api/inquiries/**").hasAnyRole("OFFICE_STAFF", "ADMIN")
                        .requestMatchers("/api/staff/**").hasRole("ADMIN")

                        // Any other request requires authentication
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/staff/login")
                        .loginProcessingUrl("/staff/login")
                        .defaultSuccessUrl("/properties", true)
                        .failureUrl("/staff/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/staff/logout")
                        .logoutSuccessUrl("/properties?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}