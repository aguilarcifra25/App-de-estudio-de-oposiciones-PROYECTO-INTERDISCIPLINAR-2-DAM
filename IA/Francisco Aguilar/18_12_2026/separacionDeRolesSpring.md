Hecho. Ahora toma el rol de un programador experto en Spring y Spring Security y ayudame a aplicar los mismo cambios que se aplicaron en Angular. Si necesitas archivos o ayuda para tomar decisiones hazmelo saber

Como experto en Spring y Spring Security, el objetivo ahora es replicar en el backend exactamente la misma matriz de permisos que ya tienes en Angular, aplicando el principio de defensa en profundidad (nunca confiar solo en ocultar rutas/botones en el cliente).

En tu cuaderno ya tengo tu SecurityConfig, TestController y los endpoints de UsuarioController (GET /usuarios/me, GET /usuarios, GET /usuarios/{id}), además de saber que las autoridades llegan como ROLE_ADMIN y ROLE_USER.

Paso 1: Replicar la matriz de roles en SecurityConfig
Lo más limpio y centralizado en tu caso es definir las reglas por URL y método HTTP en SecurityConfig.securityFilterChain(...) (sin duplicar innecesariamente @PreAuthorize salvo que quieras doble capa en el futuro).

Java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Opcional, por si luego añades @PreAuthorize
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
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                        .requestMatchers("/api/jwt/**").permitAll()

                        // Perfil propio: cualquier usuario autenticado (USER o ADMIN)
                        // ¡IMPORTANTE! Debe ir ANTES de "/usuarios/**"
                        .requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()

                        // Solo ADMIN: gestión de usuarios, etiquetas y banco de preguntas
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/etiquetas/**").hasRole("ADMIN")
                        .requestMatchers("/preguntas/**").hasRole("ADMIN")

                        // Tests: lectura para USER y ADMIN; creación/edición/borrado/gestión solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/tests", "/tests/*").hasAnyRole("USER", "ADMIN")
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
    // ... resto de beans (corsConfigurationSource, authenticationManager) ...
}
Puntos críticos de esta configuración
Orden de las reglas: En Spring Security gana la primera regla que coincida. Por eso GET /usuarios/me va antes de /usuarios/**, y GET /tests, GET /tests/* van antes de /tests/**.

Uso de hasRole("ADMIN"): Como tu Granted Authorities es [ROLE_ADMIN], hasRole("ADMIN") añade automáticamente el prefijo ROLE_. Nunca pongas hasRole("ROLE_ADMIN").

Ojo con GET /tests/{id}/preguntas: Con requestMatchers(HttpMethod.GET, "/tests", "/tests/*"), un USER solo puede ver el catálogo y el detalle del test, pero no la subruta de gestión /tests/{id}/preguntas (que cae en /tests/** y exige ADMIN).

Paso 2: Qué necesito conocer para no bloquear nada por error
Antes de que des por cerrada la issue, confírmame estos 3 detalles (o pásame las clases si prefieres que las revise):

Rutas exactas de tus controladores de Etiqueta, Pregunta y Realización/Examen:

En el SecurityConfig de arriba he supuesto /etiquetas/**, /preguntas/** y /realizaciones/**. ¿Alguno usa otro prefijo (por ejemplo /api/etiquetas, /examenes, /intentos) o se llama en singular?

¿Necesita el USER hacer GET /etiquetas para filtrar en el catálogo de Tests?

En tu TestController.listarCatalogo tienes @RequestParam(required = false) Long etiquetaId. Si en la página de catálogo de Tests (/test en Angular) un USER tiene un desplegable para filtrar por etiquetas, y protegemos todo /etiquetas/** solo para ADMIN, al USER le dará 403 al cargar ese filtro.

Si es el caso, bastaría con abrir solo lectura: .requestMatchers(HttpMethod.GET, "/etiquetas").hasAnyRole("USER", "ADMIN") y dejar POST/PUT/DELETE y /{id} solo para ADMIN.

Ruta exacta del endpoint de registro:

En Angular tienes /register, así que en SecurityConfig añadí POST /auth/register como público. Confírmame si tu controlador de registro usa /auth/register u otra URL.

Pásame esos 3 datos (y si tienes alguna anotación @PreAuthorize ya puesta en algún controlador) y te dejo el SecurityConfig 100% clavado a tu proyecto.

Aun no tengo ningun preauthorize, no los voy a usar de momento. Las rutas en principio estan bien.

Perfecto. Con lo confirmado, aquí tienes tu SecurityConfig.java final, limpio (sin @EnableMethodSecurity ni @PreAuthorize ya que no los usarás de momento) y manteniendo intactos tu CORS, JWT, handlers y el resto de tu configuración.

Java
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

                        // Solo ADMIN: gestión de usuarios, etiquetas y banco de preguntas
                        .requestMatchers("/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/etiquetas/**").hasRole("ADMIN")
                        .requestMatchers("/preguntas/**").hasRole("ADMIN")

                        // Tests: lectura de catálogo y detalle para USER y ADMIN; resto solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/tests", "/tests/*").hasAnyRole("USER", "ADMIN")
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
Checklist rápido para probarlo
Como ADMIN: podrás entrar sin problemas a GET/POST/PUT/DELETE en /usuarios, /etiquetas, /preguntas y /tests.

Como USER:

GET /usuarios/me, GET /tests, GET /tests/{id} y /realizaciones/** → 200 OK.

GET /usuarios, GET /etiquetas, GET /preguntas, POST /tests, PUT /tests/{id} o GET /tests/{id}/preguntas → 403 Forbidden.

Un único detalle a vigilar: en tu jwtInterceptor de Angular recuerda excluir /register (además de /auth/login) para no enviar un token antiguo si alguien se registra con una sesión previa.

Si al probar el catálogo de tests con un usuario USER te salta un 403 por algún filtro de etiquetas, bastará con añadir .requestMatchers(HttpMethod.GET, "/etiquetas").hasAnyRole("USER", "ADMIN") justo antes de .requestMatchers("/etiquetas/**").hasRole("ADMIN").

return next(authReq).pipe(

catchError((error: HttpErrorResponse) => {

if (error.status === 401 && !req.url.includes('/auth/login')) {

authService.logout();

router.navigate(['/login']);

}

return throwError(() => error);

})

);

Ese fragmento es de tu jwtInterceptor (src/app/interceptors/jwt.interceptor.ts). Como mencionamos antes, conviene actualizarlo para que no cierre sesión ni redirija si el error 401 viene de /register (o /auth/register).

Déjalo así:

TypeScript
return next(authReq).pipe(
  catchError((error: HttpErrorResponse) => {
    const esRutaAuth =
      req.url.includes('/auth/login') ||
      req.url.includes('/auth/register') ||
      req.url.includes('/register');

    if (error.status === 401 && !esRutaAuth) {
      authService.logout();
      router.navigate(['/login']);
    }
    return throwError(() => error);
  })
);
(Nota: si en tu jwtInterceptor también tienes una comprobación arriba para no adjuntar el token Authorization: Bearer ... en la petición, aplica la misma condición esRutaAuth para no enviar un token viejo al registrarse.)