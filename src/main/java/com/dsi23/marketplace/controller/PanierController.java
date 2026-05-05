package com.dsi23.marketplace.controller;

import com.dsi23.entity.Panier;
import com.dsi23.marketplace.service.PanierService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/panier")
@CrossOrigin(origins = "*")
public class PanierController {

    @Autowired
    private PanierService panierService;

    @GetMapping
    public Panier getPanier(@RequestParam(required = false) String sessionId,
                             HttpSession session) {
        String id = (sessionId != null && !sessionId.isEmpty()) ? sessionId : session.getId();
        return panierService.getOuCreer(id);
    }

    @PostMapping("/ajouter")
    public Panier ajouter(@RequestBody Map<String, Object> body, HttpSession session) {
        Long produitId = Long.valueOf(body.get("produitId").toString());
        int quantite   = Integer.parseInt(body.get("quantite").toString());
        String sessionId = body.containsKey("sessionId") && body.get("sessionId") != null
            ? body.get("sessionId").toString() : session.getId();
        return panierService.ajouterArticle(sessionId, produitId, quantite);
    }

    @PutMapping("/article/{ligneId}")
    public Panier modifier(@PathVariable Long ligneId,
                           @RequestParam int quantite,
                           @RequestParam(required = false) String sessionId,
                           HttpSession session) {
        String id = (sessionId != null && !sessionId.isEmpty()) ? sessionId : session.getId();
        return panierService.modifierQuantite(id, ligneId, quantite);
    }

    @DeleteMapping("/article/{ligneId}")
    public Panier supprimer(@PathVariable Long ligneId,
                            @RequestParam(required = false) String sessionId,
                            HttpSession session) {
        String id = (sessionId != null && !sessionId.isEmpty()) ? sessionId : session.getId();
        return panierService.supprimerArticle(id, ligneId);
    }

    @DeleteMapping("/vider")
    public void vider(@RequestParam(required = false) String sessionId, HttpSession session) {
        String id = (sessionId != null && !sessionId.isEmpty()) ? sessionId : session.getId();
        panierService.viderPanier(id);
    }
}