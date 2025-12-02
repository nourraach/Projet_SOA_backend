package com.project.api.controllers;

import com.project.api.model.Role;
import com.project.api.model.User;
import com.project.api.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserService userService;

    // ========== ENDPOINTS ADMIN ==========
    
    /**
     * Lister tous les utilisateurs (ADMIN uniquement)
     * GET /api/users
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            // Ne pas retourner les mots de passe
            users.forEach(user -> user.setPassword(null));
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Créer un utilisateur (ADMIN uniquement)
     * POST /api/users
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            createdUser.setPassword(null);
            return ResponseEntity.ok(createdUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Mettre à jour un utilisateur (ADMIN uniquement)
     * PUT /api/users/{id}/admin
     */
    @PutMapping("/{id}/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUserByAdmin(@PathVariable Long id, @RequestBody User user) {
        try {
            User updatedUser = userService.updateUser(id, user);
            updatedUser.setPassword(null);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Supprimer un utilisateur (ADMIN uniquement)
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ========== ENDPOINTS UTILISATEUR ==========
    
    /**
     * Récupérer les informations de l'utilisateur connecté
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            
            // Ne pas retourner le mot de passe
            user.setPassword(null);
            
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Promouvoir l'utilisateur actuel en admin (TEMPORAIRE pour tests)
     * POST /api/users/make-me-admin
     */
    @PostMapping("/make-me-admin")
    public ResponseEntity<?> makeMeAdmin(Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            
            // Promouvoir en admin
            user.setRole(Role.ADMIN);
            userService.updateUser(user.getId(), user);
            
            // Ne pas retourner le mot de passe
            user.setPassword(null);
            
            return ResponseEntity.ok(Map.of(
                "message", "Utilisateur promu en admin avec succès",
                "user", user
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Mettre à jour le profil utilisateur (nom et email)
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @RequestBody Map<String, String> updates,
            Authentication authentication) {
        try {
            // Vérifier que l'utilisateur modifie son propre profil
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            
            if (!currentUser.getId().equals(id)) {
                return ResponseEntity.status(403)
                    .body(Map.of("message", "Non autorisé à modifier ce profil"));
            }

            // Mettre à jour le profil
            User updatedUser = userService.updateProfile(
                id, 
                updates.get("nom"), 
                updates.get("email")
            );
            
            // Ne pas retourner le mot de passe
            updatedUser.setPassword(null);
            
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Changer le mot de passe
     * PUT /api/users/{id}/password
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<?> changePassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> passwords,
            Authentication authentication) {
        try {
            // Vérifier que l'utilisateur modifie son propre mot de passe
            String email = authentication.getName();
            User currentUser = userService.findByEmail(email);
            
            if (!currentUser.getId().equals(id)) {
                return ResponseEntity.status(403)
                    .body(Map.of("message", "Non autorisé à modifier ce mot de passe"));
            }

            // Changer le mot de passe
            userService.changePassword(
                id, 
                passwords.get("currentPassword"), 
                passwords.get("newPassword")
            );
            
            return ResponseEntity.ok(Map.of("message", "Mot de passe modifié avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        }
    }
}
