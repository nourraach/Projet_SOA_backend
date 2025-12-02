package com.project.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.LigneCommande;

public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {
    
    @Modifying
    @Transactional
    @Query("DELETE FROM LigneCommande lc WHERE lc.produit.idProduit = :produitId")
    void deleteByProduitIdProduit(@Param("produitId") Long produitId);
}