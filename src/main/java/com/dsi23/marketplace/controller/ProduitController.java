package com.dsi23.marketplace.controller;

import com.dsi23.entity.Produit;
import com.dsi23.entity.Vendeur;
import com.dsi23.marketplace.config.JwtService;
import com.dsi23.marketplace.repository.UtilisateurRepository;
import com.dsi23.marketplace.service.ProduitService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@CrossOrigin(origins = "*")
public class ProduitController {

    @Autowired
    private ProduitService produitService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UtilisateurRepository utilisateurRepo;

    // ── GET tous les produits ─────────────────────────────────────────────
    @GetMapping
    public List<Produit> getTous() {
        return produitService.getTous();
    }

    // ── GET produit par ID ────────────────────────────────────────────────
    @GetMapping("/{id}")
    public Produit getParId(@PathVariable Long id) {
        return produitService.getParId(id);
    }

    // ── GET recherche ─────────────────────────────────────────────────────
    @GetMapping("/rechercher")
    public List<Produit> rechercher(@RequestParam String q) {
        return produitService.rechercher(q);
    }

    // ── POST créer produit (vendeur authentifié) ──────────────────────────
    @PostMapping
    public ResponseEntity<?> creer(
            @RequestBody Produit p,
            @RequestHeader("Authorization") String authHeader) {
        try {
            // Extraire l'email depuis le token JWT
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtService.parserToken(token);
            String email = claims.get("email", String.class);

            // Trouver le vendeur dans la base
            Vendeur vendeur = (Vendeur) utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendeur introuvable"));

            // Associer le vendeur au produit
            p.setVendeur(vendeur);

            Produit sauvegarde = produitService.creer(p);
            return ResponseEntity.status(201).body(sauvegarde);

        } catch (ClassCastException e) {
            return ResponseEntity.status(403)
                .body("Seuls les vendeurs peuvent ajouter des produits");
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body("Erreur : " + e.getMessage());
        }
    }

    // ── PUT modifier produit ──────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable Long id,
            @RequestBody Produit p,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtService.parserToken(token);
            String email = claims.get("email", String.class);

            Vendeur vendeur = (Vendeur) utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendeur introuvable"));

            Produit existant = produitService.getParId(id);
            if (!existant.getVendeur().getId().equals(vendeur.getId())) {
                return ResponseEntity.status(403).body("Ce produit ne vous appartient pas");
            }

            return ResponseEntity.ok(produitService.modifier(id, p));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur : " + e.getMessage());
        }
    }

    // ── DELETE supprimer produit ──────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtService.parserToken(token);
            String email = claims.get("email", String.class);

            Vendeur vendeur = (Vendeur) utilisateurRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendeur introuvable"));

            Produit existant = produitService.getParId(id);
            if (!existant.getVendeur().getId().equals(vendeur.getId())) {
                return ResponseEntity.status(403).body("Ce produit ne vous appartient pas");
            }

            produitService.supprimer(id);
            return ResponseEntity.ok("Produit supprimé");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur : " + e.getMessage());
        }
    }
}