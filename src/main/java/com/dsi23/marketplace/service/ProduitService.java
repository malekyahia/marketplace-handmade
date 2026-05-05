package com.dsi23.marketplace.service;

import com.dsi23.entity.Produit;
import com.dsi23.marketplace.repository.PanierRepository;
import com.dsi23.marketplace.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProduitService {

	 @Autowired
	    private PanierRepository panierRepo;

	    @Autowired
	    private ProduitRepository produitRepo;
	    
    public List<Produit> getTous() {
        return produitRepo.findAll();
    }

    public Produit getParId(Long id) {
        return produitRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Produit introuvable"));
    }

    public List<Produit> rechercher(String mot) {
        return produitRepo.findByNomContainingIgnoreCase(mot);
    }

    public Produit creer(Produit p) {
        return produitRepo.save(p);
    }

    public Produit modifier(Long id, Produit updated) {
        Produit p = getParId(id);
        p.setNom(updated.getNom());
        p.setDescription(updated.getDescription());
        p.setPrix(updated.getPrix());
        p.setStock(updated.getStock());
        p.setCategorie(updated.getCategorie());
        return produitRepo.save(p);
    }

    public void supprimer(Long id) {
        produitRepo.deleteById(id);
    }
}