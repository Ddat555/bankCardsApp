package com.example.bankcards.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    public static final List<String> publicGetUrl = List.of("/openAPI/generate");

    public static final List<String> SWAGGER_PATHS = List.of(
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-resources/**",
            "/webjars/**",
            "/swagger-ui.html",
            "/swagger-ui/index.html",
            "/favicon.ico",
            "/error",
            "/static/**",
            "/resources/**",
            "/META-INF/resources/**"
    );
    public static final List<String> publicPostUrl = List.of("/api/v1/user/login","/api/v1/user");

    public static final List<String> adminUrl = List.of(
            "/api/v1/user/admin",
            "/api/v1/user/admin/**",
            "/api/v1/card/admin",
            "/api/v1/card/admin/**");
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity, JwtFilter jwtFilter) throws Exception {
        return httpSecurity
                .authorizeHttpRequests(request -> request
                        .requestMatchers(SWAGGER_PATHS.toArray(new String[0])).permitAll()
                        .requestMatchers(publicGetUrl.toArray(new String[0])).permitAll()
                        .requestMatchers(publicPostUrl.toArray(new String[0])).permitAll()
                        .requestMatchers(adminUrl.toArray(new String[0])).hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .formLogin(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable).build();
    }
}
