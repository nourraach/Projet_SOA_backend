package com.project.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
    @Modifying
    @Transactional
    void deleteByUserAndProduit(User user, Produit produit);
    @Modifying
    @Transactional
    void deleteByUserIdAndProduitIdProduit(Long userId, Long produitId);
    @Modifying
    @Transactional
    @Query("DELETE FROM Favori f WHERE f.produit.idProduit = :produitId")
    void deleteByProduitIdProduit(@Param("produitId") Long produitId);
}
