package com.dsi23.marketplace.controller;

import com.dsi23.entity.Client;
import com.dsi23.entity.Commande;
import com.dsi23.entity.Utilisateur;
import com.dsi23.marketplace.config.JwtService;
import com.dsi23.marketplace.repository.UtilisateurRepository;
import com.dsi23.marketplace.service.CommandeService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commandes")
@CrossOrigin(origins = "*")
public class Commandecontroller {

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    // ── Passer une commande ───────────────────────
    @PostMapping
    public ResponseEntity<?> passerCommande(
            @RequestBody Map<String, Object> body,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Extraire l'email depuis le token JWT
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtService.parserToken(token);
            String email = claims.get("email", String.class);

            // Trouver l'utilisateur
            Utilisateur u = utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            // Vérifier que c'est un client
            if (!(u instanceof Client)) {
                return ResponseEntity.status(403)
                    .body(Map.of("message", "Seuls les clients peuvent passer des commandes"));
            }

            Client client = (Client) u;

            // Récupérer le sessionId du panier
            String sessionId = body.containsKey("sessionId") && body.get("sessionId") != null
                ? body.get("sessionId").toString()
                : null;

            if (sessionId == null || sessionId.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Session panier introuvable"));
            }

            Commande commande = commandeService.passerCommande(client, sessionId);
            return ResponseEntity.status(201).body(commande);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("message", "Erreur serveur : " + e.getMessage()));
        }
    }

    // ── Mes commandes ─────────────────────────────
    @GetMapping
    public ResponseEntity<?> getMesCommandes(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtService.parserToken(token);
            String email = claims.get("email", String.class);

            Utilisateur u = utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

            if (!(u instanceof Client)) {
                return ResponseEntity.ok(List.of()); // vendeur → liste vide
            }

            List<Commande> commandes = commandeService.getMesCommandes(u.getId());
            return ResponseEntity.ok(commandes);

        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("message", "Erreur : " + e.getMessage()));
        }
    }

    // ── Détail commande ───────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getCommande(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        try {
            Commande commande = commandeService.getCommandeById(id);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.status(404)
                .body(Map.of("message", "Commande introuvable"));
        }
    }
}