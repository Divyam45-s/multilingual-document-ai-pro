package com.documentai.config;

import com.documentai.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

 @Bean
 public PasswordEncoder passwordEncoder() {
  return new BCryptPasswordEncoder();
 }

 @Bean
 public SecurityFilterChain filterChain(
         HttpSecurity http,
         JwtAuthFilter jwt,
         @Value("${app.cors.origins}") String origins
 ) throws Exception {

  http
          .csrf(csrf -> csrf.disable())

          .cors(cors -> cors.configurationSource(request -> {
           CorsConfiguration config = new CorsConfiguration();

           config.setAllowedOrigins(
                   Arrays.asList(origins.split(","))
           );

           config.setAllowedMethods(
                   List.of("GET", "POST", "PUT", "PATCH",
                           "DELETE", "OPTIONS")
           );

           config.setAllowedHeaders(List.of("*"));
           config.setAllowCredentials(true);

           return config;
          }))

          .sessionManagement(session ->
                  session.sessionCreationPolicy(
                          SessionCreationPolicy.STATELESS
                  )
          )

          .authorizeHttpRequests(auth -> auth
                  .requestMatchers(
                          "/api/auth/**",
                          "/swagger-ui/**",
                          "/swagger-ui.html",
                          "/v3/api-docs/**",
                          "/actuator/health"
                  ).permitAll()

                  .anyRequest().authenticated()
          )

          .addFilterBefore(
                  jwt,
                  UsernamePasswordAuthenticationFilter.class
          );

  return http.build();
 }

 @Bean
 public UserDetailsService userDetailsService() {
  return username -> {
   throw new UsernameNotFoundException("Use application JWT authentication");
  };
 }
}