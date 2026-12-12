
package com.airtribe.trustdesk.auth.controller;

import com.airtribe.trustdesk.auth.dto.LoginRequest;
import com.airtribe.trustdesk.auth.dto.LoginResponse;
import com.airtribe.trustdesk.auth.security.DemoTokenService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final DemoTokenService demoTokenService;

    public AuthController(DemoTokenService demoTokenService) {
        this.demoTokenService = demoTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        String token = demoTokenService.authenticate(
                request.username(),
                request.password()
        );

        if (token == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password");
        }

        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                "Login successful"
        );

        return ResponseEntity.ok(response);
    }
}
