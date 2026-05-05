package com.dsi23.marketplace.service;



import com.dsi23.entity.*;
import com.dsi23.marketplace.repository.*;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommandeService {

	@Autowired
    private CommandeRepository commandeRepo;

    @Autowired
    private PanierRepository panierRepo;
    
    @Transactional
    public Commande passerCommande(Client client, String sessionId) {

        // 1. Récupérer le panier
        Panier panier = panierRepo.findBySessionId(sessionId)
            .orElseThrow(() -> new RuntimeException("Panier introuvable"));

        // 2. Vérifier que le panier n'est pas vide
        if (panier.getLignes().isEmpty()) {
            throw new RuntimeException("Panier vide");
        }

        // 3. Créer la commande
        Commande commande = new Commande(client);

        // 4. Créer les lignes de commande — sans .builder()
        for (LignePanier lp : panier.getLignes()) {
            LigneCommande lc = new LigneCommande();
            lc.setCommande(commande);
            lc.setProduit(lp.getProduit());
            lc.setQuantite(lp.getQuantite());
            lc.setPrixUnitaire(lp.getProduit().getPrix());
            commande.getLignes().add(lc);
        }

        // 5. Sauvegarder la commande
        Commande saved = commandeRepo.save(commande);

        // 6. Vider le panier
        panier.vider();
        panierRepo.save(panier);

        return saved;
    }

    public List<Commande> getMesCommandes(Long clientId) {
        return commandeRepo.findByClientIdOrderByDateCommandeDesc(clientId);
    }

    public Commande getCommandeById(Long id) {
        return commandeRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Commande introuvable"));
    }
}