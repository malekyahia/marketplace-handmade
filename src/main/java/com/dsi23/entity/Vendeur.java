package com.dsi23.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("VENDEUR")
@Data @NoArgsConstructor @EqualsAndHashCode(callSuper = true)
public class Vendeur extends Utilisateur {

    private String nomBoutique;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "vendeur", cascade = CascadeType.ALL)
    @JsonIgnore  // ✅ évite Vendeur → Produit → Vendeur
    private List<Produit> produits = new ArrayList<>();

    public String getNomBoutique() { return nomBoutique; }
    public void setNomBoutique(String nomBoutique) { this.nomBoutique = nomBoutique; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Produit> getProduits() { return produits; }
    public void setProduits(List<Produit> produits) { this.produits = produits; }
}