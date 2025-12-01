package com.project.api.services;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.api.model.Categorie;
import com.project.api.model.Produit;
import com.project.api.repository.CategorieRepository;
import com.project.api.repository.ProduitRepository;
@Service
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;

    public ProduitServiceImpl(ProduitRepository produitRepository, CategorieRepository categorieRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
    }

    @Override
    public Produit saveProduit(Produit produit, Long idCat) {

        // On attache la catégorie
        Categorie cat = categorieRepository.findById(idCat).orElse(null);
        if (cat != null) {
            produit.setCategorie(cat);
        }

        return produitRepository.save(produit);
    }

    @Override
    public List<Produit> getAllProduits() {
        return produitRepository.findAllWithCategories();
        }

    @Override
    public Produit getProduitById(Long id) {
        return produitRepository.findById(id).orElse(null);
    }

    @Override
    public Produit updateProduit(Long id, Produit produit) {

        Produit existing = getProduitById(id);
        if (existing != null) {

            // Champs simples
            existing.setLibelle(produit.getLibelle());
            existing.setPrix_unitaires(produit.getPrix_unitaires());
            existing.setImage(produit.getImage());

            // Nouveaux champs
            existing.setDescriptionCourte(produit.getDescriptionCourte());
            existing.setDescriptionLongue(produit.getDescriptionLongue());
            existing.setMarque(produit.getMarque());
            existing.setTypePeau(produit.getTypePeau());
            existing.setPaysOrigine(produit.getPaysOrigine());
            existing.setHypoallergenique(produit.isHypoallergenique());
            existing.setNote(produit.getNote());
            existing.setIngredients(produit.getIngredients());

            // Gestion de la catégorie (si fournie)
            if (produit.getCategorie() != null) {
                Long idCat = produit.getCategorie().getIdCat();
                Categorie newCat = categorieRepository.findById(idCat).orElse(null);
                if (newCat != null) {
                    existing.setCategorie(newCat);
                }
            }

            return produitRepository.save(existing);
        }

        return null;
    }

    @Override
    public void deleteProduit(Long id) {
        produitRepository.deleteById(id);
    }
}
