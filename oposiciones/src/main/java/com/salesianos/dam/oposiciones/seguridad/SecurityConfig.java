package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.seguridad.error.JwtAccessDeniedHandler;
import com.salesianos.dam.oposiciones.seguridad.error.JwtAuthenticationEntryPoint;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        // Preflight, errores y rutas públicas
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/register", "/auth/register").permitAll()
                        .requestMatchers("/api/jwt/**").permitAll()

                        // Perfil propio: cualquier usuario autenticado (USER o ADMIN)
                        .requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/usuarios/me").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/usuarios/me/password").authenticated()
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/usuarios/me/password").authenticated()

                        // Solo ADMIN: gestión de usuarios, etiquetas y banco de preguntas
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/etiquetas").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/etiquetas/**").hasRole("ADMIN")
                        .requestMatchers("/preguntas/**").hasRole("ADMIN")

                        // Tests: lectura de catálogo, detalle y preguntas del test para USER y ADMIN; resto solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/tests", "/tests/*", "/tests/*/preguntas").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/tests/*/realizaciones").hasAnyRole("USER", "ADMIN")
                        // Simulacro personal: cualquier usuario autenticado puede generar el suyo
                        .requestMatchers(HttpMethod.POST, "/tests/simulacro").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/tests/**").hasRole("ADMIN")

                        // Realizaciones / exámenes: accesibles para USER y ADMIN
                        .requestMatchers("/realizaciones/**").hasAnyRole("USER", "ADMIN")

                        // Resto de peticiones requieren autenticación
                        .anyRequest().authenticated()
                )
                .exceptionHandling(excep ->
                        excep
                                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                                .accessDeniedHandler(jwtAccessDeniedHandler)
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}