package com.example.last_project.config;

import com.example.last_project.security.JwtAuthenticationFilter;
import com.example.last_project.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService,
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder builder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        builder.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
        return builder.build();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .sessionManagement()
                // для веб-части сессия, для API — JWT (фильтр отдельно)
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .and()
                .authorizeRequests()

                // публичные страницы и статика
                .antMatchers("/", "/calculator", "/converter",
                        "/login", "/register",
                        "/css/**", "/js/**").permitAll()

                // Swagger / OpenAPI
                .antMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // JWT-логин (REST)
                .antMatchers("/api/auth/**").permitAll()

                // публичное чтение каталога (REST)
                .antMatchers(HttpMethod.GET, "/api/books/**").permitAll()

                // изменение каталога книг по API — только ADMIN
                .antMatchers("/api/books/**").hasRole("ADMIN")

                // асинхронный отчёт — как хочешь, пока оставим публичным
                .antMatchers("/api/report/**").permitAll()

                // ===== РАЗДЕЛЕНИЕ ПРАВ ДЛЯ ВЕБ-ИНТЕРФЕЙСА =====

                // управление ролями и пользователями — только ADMIN
                .antMatchers("/admin/roles/**", "/admin/users/**")
                .hasRole("ADMIN")

                // библиотечный функционал — ADMIN + LIBRARIAN
                .antMatchers("/admin/books/**",
                        "/admin/copies/**",
                        "/admin/loans/**",
                        "/admin/fines/**",
                        "/admin/authors/**",
                        "/admin/genres/**")
                .hasAnyRole("ADMIN", "LIBRARIAN")

                // дашборды:
                // /admin/** — если что-то ещё добавишь чисто для админа
                .antMatchers("/admin/**").hasRole("ADMIN")

                // дашборд/страницы библиотекаря
                .antMatchers("/librarian/**").hasAnyRole("ADMIN", "LIBRARIAN")

                // страницы читателя
                .antMatchers("/reader/**").hasRole("READER")

                // всё остальное — только для авторизованных
                .anyRequest().authenticated()
                .and()
                .formLogin(Customizer.withDefaults())
                .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout");

        // JWT фильтр перед стандартным UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}