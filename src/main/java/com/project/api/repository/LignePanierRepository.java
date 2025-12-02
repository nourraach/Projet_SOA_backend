package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.LignePanier;

public interface LignePanierRepository extends JpaRepository<LignePanier, Long> {
    
    @Modifying
    @Transactional
    @Query("DELETE FROM LignePanier lp WHERE lp.produit.idProduit = :produitId")
    void deleteByProduitIdProduit(@Param("produitId") Long produitId);
}