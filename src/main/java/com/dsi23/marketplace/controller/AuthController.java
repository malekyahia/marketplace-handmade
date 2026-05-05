package com.dsi23.marketplace.controller;

import com.dsi23.marketplace.service.AuthService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")

public class AuthController {
	@Autowired
	private AuthService authService;

    @PostMapping("/inscrire")
    public ResponseEntity<?> inscrire(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> result = authService.inscrire(
                body.get("nom"),
                body.get("email"),
                body.get("motDePasse"),
                body.getOrDefault("role", "CLIENT")
            );
            return ResponseEntity.status(201).body(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/connecter")
    public ResponseEntity<?> connecter(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> result = authService.connecter(
                body.get("email"),
                body.get("motDePasse")
            );
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}