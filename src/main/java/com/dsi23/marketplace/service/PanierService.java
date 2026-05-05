package com.dsi23.marketplace.service;

import com.dsi23.entity.*;
import com.dsi23.marketplace.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PanierService {

    @Autowired
    private PanierRepository panierRepo;

    @Autowired                         
    private ProduitRepository produitRepo;

    // ── Récupérer ou créer un panier ──────────────
    public Panier getOuCreer(String sessionId) {
        return panierRepo.findBySessionId(sessionId).orElseGet(() -> {
            Panier nouveau = new Panier();
            nouveau.setSessionId(sessionId);
            return panierRepo.save(nouveau);
        });
    }

    // ── Ajouter un article ────────────────────────
    @Transactional
    public Panier ajouterArticle(String sessionId, Long produitId, int quantite) {
        Panier panier = getOuCreer(sessionId);
        Produit produit = produitRepo.findById(produitId)
            .orElseThrow(() -> new RuntimeException("Produit introuvable"));

        boolean existe = false;
        for (LignePanier ligne : panier.getLignes()) {
            if (ligne.getProduit().getId().equals(produitId)) {
                ligne.setQuantite(ligne.getQuantite() + quantite);
                existe = true;
                break;
            }
        }

        if (!existe) {
            LignePanier nouvelleLigne = new LignePanier();
            nouvelleLigne.setPanier(panier);
            nouvelleLigne.setProduit(produit);
            nouvelleLigne.setQuantite(quantite);
            panier.getLignes().add(nouvelleLigne);
        }

        return panierRepo.save(panier);
    }

    // ── Modifier la quantité ──────────────────────
    @Transactional
    public Panier modifierQuantite(String sessionId, Long ligneId, int quantite) {
        Panier panier = getOuCreer(sessionId);
        if (quantite <= 0) {
            panier.getLignes().removeIf(l -> l.getId().equals(ligneId));
        } else {
            for (LignePanier ligne : panier.getLignes()) {
                if (ligne.getId().equals(ligneId)) {
                    ligne.setQuantite(quantite);
                    break;
                }
            }
        }
        return panierRepo.save(panier);
    }

    // ── Supprimer un article ──────────────────────
    @Transactional
    public Panier supprimerArticle(String sessionId, Long ligneId) {
        Panier panier = getOuCreer(sessionId);
        panier.getLignes().removeIf(l -> l.getId().equals(ligneId));
        return panierRepo.save(panier);
    }

    // ── Vider le panier ───────────────────────────
    @Transactional
    public void viderPanier(String sessionId) {
        Panier panier = getOuCreer(sessionId);
        panier.vider();
        panierRepo.save(panier);
    }
}