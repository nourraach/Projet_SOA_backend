package com.project.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.api.model.Favori;
import com.project.api.model.Produit;
import com.project.api.model.User;

@Repository
public interface FavoriRepository extends JpaRepository<Favori, Long> {
    List<Favori> findByUser(User user);
    List<Favori> findByUserId(Long userId);
    Optional<Favori> findByUserAndProduit(User user, Produit produit);
    Optional<Favori> findByUserIdAndProduitIdProduit(Long userId, Long produitId);
    boolean existsByUserAndProduit(User user, Produit produit);
    boolean existsByUserIdAndProduitIdProduit(Long userId, Long produitId);
    void deleteByUserAndProduit(User user, Produit produit);
    void deleteByUserIdAndProduitIdProduit(Long userId, Long produitId);
}
