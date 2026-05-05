package com.dsi23.marketplace.repository;


import com.dsi23.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProduitRepository extends JpaRepository<Produit, Long> {
    List<Produit> findByVendeurId(Long vendeurId);
    List<Produit> findByNomContainingIgnoreCase(String nom);
    List<Produit> findByCategorie(String categorie);
}