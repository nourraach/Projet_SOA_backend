package com.project.api.services;
import java.util.List;

import com.project.api.model.Produit;

public interface ProduitService {
    Produit saveProduit(Produit produit, Long idCat);
    List<Produit> getAllProduits();
    Produit getProduitById(Long id);
    Produit updateProduit(Long id, Produit produit);
    void deleteProduit(Long id);
}
