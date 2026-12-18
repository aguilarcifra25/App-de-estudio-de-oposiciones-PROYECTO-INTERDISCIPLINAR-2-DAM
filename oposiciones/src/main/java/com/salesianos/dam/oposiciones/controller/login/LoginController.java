package com.salesianos.dam.oposiciones.controller.login;

import com.salesianos.dam.oposiciones.dto.login.LoginRequest;
import com.salesianos.dam.oposiciones.dto.login.LoginResponse;
import com.salesianos.dam.oposiciones.seguridad.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

    @RestController
    @RequestMapping("/auth")
    @RequiredArgsConstructor
    public class LoginController {

        private final AuthService authService;

        @PostMapping("/login")
        public ResponseEntity<LoginResponse> doLogin(@RequestBody LoginRequest loginRequest) {
            return ResponseEntity.status(201)
                    .body(authService.doLogin(loginRequest));
        }

    }

