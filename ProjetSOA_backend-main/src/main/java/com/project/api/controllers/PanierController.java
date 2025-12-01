package com.project.api.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.api.model.Panier;
import com.project.api.model.User;
import com.project.api.services.PanierService;
@RestController
@RequestMapping("/cart")
public class PanierController {

    private final PanierService panierService;

    public PanierController(PanierService panierService) {
        this.panierService = panierService;
    }

    // NOUVEAUX ENDPOINTS SIMPLIFIÉS (utilisent l'utilisateur connecté)
    
    @GetMapping
    public Panier getMyCart(Authentication authentication) {
        // ⭐ CORRECTION : Utiliser l'ID de l'utilisateur connecté, pas un ID fixe
        User currentUser = (User) authentication.getPrincipal();
        return panierService.getOrCreateCart(currentUser.getId());
    }

    @PostMapping("/add/{produitId}")
    public Panier addProductToMyCart(
            @PathVariable Long produitId,
            @RequestParam(defaultValue = "1") int quantite,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return panierService.addProduct(currentUser.getId(), produitId, quantite);
    }

    @DeleteMapping("/remove/{produitId}")
    public Panier removeProductFromMyCart(
            @PathVariable Long produitId,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return panierService.removeProduct(currentUser.getId(), produitId);
    }

    @PostMapping("/applyPromo/{code}")
    public Panier applyPromoToMyCart(
            @PathVariable String code,
            Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return panierService.applyPromo(currentUser.getId(), code);
    }

    @DeleteMapping("/removePromo")
    public Panier removePromoFromMyCart(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return panierService.removePromo(currentUser.getId());
    }

    @DeleteMapping("/clear")
    public Panier clearMyCart(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return panierService.clearCart(currentUser.getId());
    }
}
