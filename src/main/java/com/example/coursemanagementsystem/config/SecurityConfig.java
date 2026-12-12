package com.example.coursemanagementsystem.config;

import com.example.coursemanagementsystem.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/css/**", "/js/**").permitAll()

                        .requestMatchers(HttpMethod.PATCH, "/api/auth/users/*/role").hasRole("ADMIN")
                        .requestMatchers("/api/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/groups").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/groups/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/groups/**").authenticated()

                        .requestMatchers("/api/enrollments/**").hasRole("STUDENT")

                        .requestMatchers(HttpMethod.POST, "/api/exams/**").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/exams/**").authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/teacher-assignments").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/teacher-assignments/me").hasRole("TEACHER")

                        .requestMatchers(HttpMethod.POST, "/api/payments", "/api/payments/top-up").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/payments/*/pay").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/payments/me").hasRole("STUDENT")

                        .requestMatchers(HttpMethod.POST, "/api/attendance/absences").hasRole("TEACHER")
                        .requestMatchers(HttpMethod.GET, "/api/attendance/me").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/attendance/groups/**").hasRole("TEACHER")

                        .requestMatchers(HttpMethod.POST, "/api/certificates").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/certificates/me").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/api/certificates/verify/*").authenticated()

                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e)
                                -> writeError(res, 401, "Unauthorized"))
                        .accessDeniedHandler((req, res, e)
                                -> writeError(res, 403, "Access denied")))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void writeError(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(
                "{\"success\":false,\"message\":\"" + message + "\",\"data\":null,\"errors\":null}");
    }
}
