package com.project.api.controllers;

import com.project.api.model.Commande;
import com.project.api.services.CommandeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commandes")
@CrossOrigin(origins = "http://localhost:4200")
public class CommandeController {

    @Autowired
    private CommandeService commandeService;

    /**
     * Créer une commande depuis le panier
     */
    @PostMapping("/create")
    public ResponseEntity<?> createCommande(
            @RequestBody Map<String, String> commandeData,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            Commande commande = commandeService.createCommandeFromPanier(
                email,
                commandeData.get("adresseLivraison"),
                commandeData.get("telephone"),
                commandeData.get("modePaiement"),
                commandeData.get("commentaire")
            );
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Récupérer mes commandes
     */
    @GetMapping("/mes-commandes")
    public ResponseEntity<?> getMesCommandes(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<Commande> commandes = commandeService.getCommandesByUser(email);
            return ResponseEntity.ok(commandes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Récupérer une commande par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getCommande(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String email = authentication.getName();
            Commande commande = commandeService.getCommandeById(id, email);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
