package com.project.api.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.api.dto.FavoriResponse;
import com.project.api.model.User;
import com.project.api.services.FavoriService;

@RestController
@RequestMapping("/api/favoris")
@CrossOrigin(origins = "*")
public class FavoriController {

    @Autowired
    private FavoriService favoriService;

    // Ajouter un produit aux favoris
    @PostMapping("/produit/{produitId}")
    public ResponseEntity<?> ajouterAuxFavoris(
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long userId = currentUser.getId();

            FavoriResponse favori = favoriService.ajouterAuxFavoris(userId, produitId);
            return ResponseEntity.ok(favori);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    // ANCIEN ENDPOINT - Gardé pour compatibilité
    @PostMapping("/user/{userId}/produit/{produitId}")
    public ResponseEntity<?> ajouterAuxFavorisAvecUserId(
            @PathVariable Long userId,
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Vous ne pouvez pas modifier les favoris d'un autre utilisateur");
            }

            FavoriResponse favori = favoriService.ajouterAuxFavoris(userId, produitId);
            return ResponseEntity.ok(favori);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Retirer un produit des favoris
    @DeleteMapping("/produit/{produitId}")
    public ResponseEntity<?> retirerDesFavoris(
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long userId = currentUser.getId();

            favoriService.retirerDesFavoris(userId, produitId);
            return ResponseEntity.ok("Produit retiré des favoris avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    // ANCIEN ENDPOINT - Gardé pour compatibilité
    @DeleteMapping("/user/{userId}/produit/{produitId}")
    public ResponseEntity<?> retirerDesFavorisAvecUserId(
            @PathVariable Long userId,
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Vous ne pouvez pas modifier les favoris d'un autre utilisateur");
            }

            favoriService.retirerDesFavoris(userId, produitId);
            return ResponseEntity.ok("Produit retiré des favoris avec succès");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Obtenir tous les favoris de l'utilisateur connecté
    @GetMapping
    public ResponseEntity<?> getMesFavoris(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long userId = currentUser.getId();

            List<FavoriResponse> favoris = favoriService.getFavorisByUser(userId);
            return ResponseEntity.ok(favoris);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    // ANCIEN ENDPOINT - Gardé pour compatibilité
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getFavorisByUser(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Vous ne pouvez pas voir les favoris d'un autre utilisateur");
            }

            List<FavoriResponse> favoris = favoriService.getFavorisByUser(userId);
            return ResponseEntity.ok(favoris);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Vérifier si un produit est dans les favoris
    @GetMapping("/produit/{produitId}/check")
    public ResponseEntity<?> estDansFavoris(
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long userId = currentUser.getId();

            boolean estFavori = favoriService.estDansFavoris(userId, produitId);
            return ResponseEntity.ok(new FavoriCheckResponse(estFavori));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    // ANCIEN ENDPOINT - Gardé pour compatibilité
    @GetMapping("/user/{userId}/produit/{produitId}/check")
    public ResponseEntity<?> estDansFavorisAvecUserId(
            @PathVariable Long userId,
            @PathVariable Long produitId,
            Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Vous ne pouvez pas vérifier les favoris d'un autre utilisateur");
            }

            boolean estFavori = favoriService.estDansFavoris(userId, produitId);
            return ResponseEntity.ok(new FavoriCheckResponse(estFavori));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Obtenir le nombre de favoris
    @GetMapping("/count")
    public ResponseEntity<?> getNombreFavoris(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long userId = currentUser.getId();

            long count = favoriService.getNombreFavoris(userId);
            return ResponseEntity.ok(new FavoriCountResponse(count));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    
    // ANCIEN ENDPOINT - Gardé pour compatibilité
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<?> getNombreFavorisAvecUserId(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            if (!currentUser.getId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Vous ne pouvez pas voir le nombre de favoris d'un autre utilisateur");
            }

            long count = favoriService.getNombreFavoris(userId);
            return ResponseEntity.ok(new FavoriCountResponse(count));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // Classes internes pour les réponses
    static class FavoriCheckResponse {
        private boolean estFavori;

        public FavoriCheckResponse(boolean estFavori) {
            this.estFavori = estFavori;
        }

        public boolean isEstFavori() {
            return estFavori;
        }

        public void setEstFavori(boolean estFavori) {
            this.estFavori = estFavori;
        }
    }

    static class FavoriCountResponse {
        private long count;

        public FavoriCountResponse(long count) {
            this.count = count;
        }

        public long getCount() {
            return count;
        }

        public void setCount(long count) {
            this.count = count;
        }
    }
}
