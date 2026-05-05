package com.dsi23.marketplace.service;

import com.dsi23.entity.*;
import com.dsi23.marketplace.config.JwtService;
import com.dsi23.marketplace.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    // ── Inscription ──────────────────────────────────────────────────────────
    public Map<String, String> inscrire(String nom, String email, String mdp, String role) {

        if (utilisateurRepo.existsByEmail(email))
            throw new RuntimeException("Cet email est déjà utilisé");

        Utilisateur u;
        if ("VENDEUR".equals(role)) {
            Vendeur v = new Vendeur();
            v.setNomBoutique(nom + "'s Shop");
            u = v;
        } else {
            u = new Client();
        }

        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(passwordEncoder.encode(mdp));
        utilisateurRepo.save(u);

        String token = jwtService.genererToken(u);

        // ✅ Renvoyer token + nom + role pour le frontend
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("nom", nom);
        response.put("role", role.toUpperCase());
        return response;
    }

    // ── Connexion ────────────────────────────────────────────────────────────
    public Map<String, String> connecter(String email, String mdp) {

        Utilisateur u = utilisateurRepo.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Email ou mot de passe incorrect"));

        if (!passwordEncoder.matches(mdp, u.getMotDePasse()))
            throw new RuntimeException("Email ou mot de passe incorrect");

        String token = jwtService.genererToken(u);

        // ✅ Détecter le rôle depuis le type de l'entité
        String role;
        if (u instanceof Vendeur) {
            role = "VENDEUR";
        } else if (u instanceof com.dsi23.entity.Administrateur) {
            role = "ADMIN";
        } else {
            role = "CLIENT";
        }

        // ✅ Renvoyer token + nom + role pour le frontend
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("nom", u.getNom());
        response.put("role", role);
        return response;
    }
}