package com.salesianos.dam.oposiciones.seguridad;

import com.salesianos.dam.oposiciones.dto.login.LoginRequest;
import com.salesianos.dam.oposiciones.dto.login.LoginResponse;
import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtAccessTokenService jwtAccessTokenService;

    public LoginResponse doLogin(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.username(), loginRequest.password()
                )
        );

        // Aquí crearemos el token.
        String accessToken = jwtAccessTokenService.generateAccessToken(authentication);
        return new LoginResponse(accessToken);

    }



}
