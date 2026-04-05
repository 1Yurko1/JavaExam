package ru.yurko.exam.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**", "/resume/*/step/*/autosave")

                )
                .authorizeHttpRequests(auth -> auth
                        // Публичные маршруты
                        .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**", "/api/health").permitAll()

                        // Административная часть (только ADMIN)
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // 🛠️ ИСПРАВЛЕНИЕ: дашборд доступен и USER, и ADMIN
                        .requestMatchers("/dashboard").hasAnyRole("USER", "ADMIN")

                        // Клиентская часть (только USER)
                        .requestMatchers("/resume/**", "/wizard/**", "/my-resumes/**").hasRole("USER")

                        // Всё остальное требует аутентификации
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .permitAll()
                )
                .exceptionHandling(exc -> exc
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }
}
