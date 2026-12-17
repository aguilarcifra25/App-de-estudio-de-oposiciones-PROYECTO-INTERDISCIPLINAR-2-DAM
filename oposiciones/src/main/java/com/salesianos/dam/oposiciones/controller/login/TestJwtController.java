package com.salesianos.dam.oposiciones.controller.login;

import com.salesianos.dam.oposiciones.seguridad.jwt.JwtAccessTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jwt/")
@RequiredArgsConstructor
public class TestJwtController {

    private final JwtAccessTokenService jwtAccessTokenService;

    @GetMapping("/validate/{token}")
    public ResponseEntity<String> validateToken(@PathVariable String token) {
        String result = jwtAccessTokenService
                .validateToken(token) ? "Token validated" : "Token invalidated";
        return ResponseEntity.ok(result);
    }

}
