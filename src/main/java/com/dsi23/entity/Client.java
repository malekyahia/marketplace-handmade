package com.dsi23.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("CLIENT")
@Data @NoArgsConstructor @EqualsAndHashCode(callSuper = true)
public class Client extends Utilisateur {

    @OneToOne(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnore  // ✅ évite Client → Panier → Client
    private Panier panier;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL)
    @JsonIgnore  // ✅ évite Client → Commande → Client
    private List<Commande> commandes = new ArrayList<>();
}