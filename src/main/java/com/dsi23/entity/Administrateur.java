package com.dsi23.entity;




import jakarta.persistence.*;
import lombok.*;

@Entity
@DiscriminatorValue("ADMIN")
@Data @NoArgsConstructor @EqualsAndHashCode(callSuper = true)
public class Administrateur extends Utilisateur {
    // pas d'attributs supplémentaires pour l'instant
}