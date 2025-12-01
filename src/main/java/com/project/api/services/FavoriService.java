package com.project.api.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.dto.FavoriResponse;
import com.project.api.model.Favori;
import com.project.api.model.Produit;
import com.project.api.model.User;
import com.project.api.repository.FavoriRepository;
import com.project.api.repository.ProduitRepository;
import com.project.api.repository.UserRepository;

@Service
public class FavoriService {

    @Autowired
    private FavoriRepository favoriRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProduitRepository produitRepository;

    // Ajouter un produit aux favoris
    @Transactional
    public FavoriResponse ajouterAuxFavoris(Long userId, Long produitId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        // Vérifier si le produit est déjà dans les favoris
        if (favoriRepository.existsByUserAndProduit(user, produit)) {
            throw new RuntimeException("Ce produit est déjà dans vos favoris");
        }

        Favori favori = new Favori(user, produit);
        Favori savedFavori = favoriRepository.save(favori);

        return new FavoriResponse(savedFavori.getId(), savedFavori.getProduit(), savedFavori.getDateAjout());
    }

    // Retirer un produit des favoris
    @Transactional
    public void retirerDesFavoris(Long userId, Long produitId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        Favori favori = favoriRepository.findByUserAndProduit(user, produit)
                .orElseThrow(() -> new RuntimeException("Ce produit n'est pas dans vos favoris"));

        favoriRepository.delete(favori);
    }

    // Obtenir tous les favoris d'un utilisateur
    public List<FavoriResponse> getFavorisByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        List<Favori> favoris = favoriRepository.findByUser(user);

        return favoris.stream()
                .map(f -> new FavoriResponse(f.getId(), f.getProduit(), f.getDateAjout()))
                .collect(Collectors.toList());
    }

    // Vérifier si un produit est dans les favoris
    public boolean estDansFavoris(Long userId, Long produitId) {
        return favoriRepository.existsByUserIdAndProduitIdProduit(userId, produitId);
    }

    // Obtenir le nombre de favoris d'un utilisateur
    public long getNombreFavoris(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return favoriRepository.findByUser(user).size();
    }
}
