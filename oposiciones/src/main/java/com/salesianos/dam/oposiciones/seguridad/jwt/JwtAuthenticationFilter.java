package com.salesianos.dam.oposiciones.seguridad.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtAccessTokenService jwtAccessTokenService;
    private final UserDetailsService userDetailsService;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver exceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        /*
            TAREAS DEL FILTRO
            - Extraer el token del encabezado
            - Validarlo
            - Extraer los claims, entre ellos el sub
            - Obtener el usuario a partir del sub
            - Guardarlo en el contexto de seguridad

         */

        String token = getJwtAccessTokenFromRequest(request);

        try {

            if (StringUtils.hasText(token) && jwtAccessTokenService.validateToken(token)) {

                // Extraer los claims, entre ellos el sub
                String username = jwtAccessTokenService.getUsernameFromToken(token);

                // Obtener el usuario a partir del sub
                UserDetails user = userDetailsService.loadUserByUsername(username);

                // Guardarlo en el contexto de seguridad
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                user.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetails(request));

                // Guardamos al usuario autenticado en el contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authentication);


            }


            filterChain.doFilter(request, response);

        } catch (JwtException ex) {

            exceptionResolver.resolveException(request, response, null, ex);

        }


    }

    private String getJwtAccessTokenFromRequest(HttpServletRequest request) {

        String bearerToken = request.getHeader(JwtAccessTokenService.TOKEN_HEADER);

        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(JwtAccessTokenService.TOKEN_PREFIX)) {

            return bearerToken.substring(JwtAccessTokenService.TOKEN_PREFIX.length());

        }

        return null;
    }


}