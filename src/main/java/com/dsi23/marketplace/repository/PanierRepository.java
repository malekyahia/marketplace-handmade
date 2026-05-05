package com.dsi23.marketplace.repository;

import com.dsi23.entity.Panier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PanierRepository extends JpaRepository<Panier, Long> {
    Optional<Panier> findByClientId(Long clientId);
    Optional<Panier> findBySessionId(String sessionId);
}