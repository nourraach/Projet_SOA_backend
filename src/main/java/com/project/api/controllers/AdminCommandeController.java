package com.project.api.controllers;

import com.project.api.model.Commande;
import com.project.api.services.CommandeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/commandes")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommandeController {

    @Autowired
    private CommandeService commandeService;

    /**
     * Récupérer toutes les commandes (Admin)
     */
    @GetMapping
    public ResponseEntity<?> getAllCommandes() {
        try {
            List<Commande> commandes = commandeService.getAllCommandes();
            return ResponseEntity.ok(commandes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Récupérer les commandes en attente (Admin)
     */
    @GetMapping("/en-attente")
    public ResponseEntity<?> getCommandesEnAttente() {
        try {
            List<Commande> commandes = commandeService.getCommandesEnAttente();
            return ResponseEntity.ok(commandes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Accepter une commande (Admin)
     */
    @PutMapping("/{id}/accepter")
    public ResponseEntity<?> accepterCommande(@PathVariable Long id) {
        try {
            Commande commande = commandeService.accepterCommande(id);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Refuser une commande (Admin)
     */
    @PutMapping("/{id}/refuser")
    public ResponseEntity<?> refuserCommande(
            @PathVariable Long id,
            @RequestBody Map<String, String> data) {
        try {
            String motifRefus = data.get("motifRefus");
            Commande commande = commandeService.refuserCommande(id, motifRefus);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Marquer une commande comme livrée (Admin)
     */
    @PutMapping("/{id}/livrer")
    public ResponseEntity<?> livrerCommande(@PathVariable Long id) {
        try {
            Commande commande = commandeService.livrerCommande(id);
            return ResponseEntity.ok(commande);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
