package com.project.api.services;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.Categorie;
import com.project.api.model.Produit;
import com.project.api.repository.CategorieRepository;
import com.project.api.repository.FavoriRepository;
import com.project.api.repository.LigneCommandeRepository;
import com.project.api.repository.LignePanierRepository;
import com.project.api.repository.ProduitRepository;
@Service
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository;
    private final FavoriRepository favoriRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final LignePanierRepository lignePanierRepository;

    public ProduitServiceImpl(ProduitRepository produitRepository, CategorieRepository categorieRepository, 
                             FavoriRepository favoriRepository, LigneCommandeRepository ligneCommandeRepository,
                             LignePanierRepository lignePanierRepository) {
        this.produitRepository = produitRepository;
        this.categorieRepository = categorieRepository;
        this.favoriRepository = favoriRepository;
        this.ligneCommandeRepository = ligneCommandeRepository;
        this.lignePanierRepository = lignePanierRepository;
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
    @Transactional
    public void deleteProduit(Long id) {
        try {
            if (!produitRepository.existsById(id)) {
                throw new RuntimeException("Produit avec l'ID " + id + " n'existe pas");
            }
            
            System.out.println("🗑️ Début suppression produit ID: " + id);
            
            // 1. Supprimer les favoris liés à ce produit
            try {
                favoriRepository.deleteByProduitIdProduit(id);
                System.out.println("✅ Favoris supprimés pour produit " + id);
            } catch (Exception e) {
                System.out.println("⚠️ Erreur suppression favoris: " + e.getMessage());
            }
            
            // 2. Supprimer les lignes de panier liées à ce produit
            try {
                lignePanierRepository.deleteByProduitIdProduit(id);
                System.out.println("✅ Lignes de panier supprimées pour produit " + id);
            } catch (Exception e) {
                System.out.println("⚠️ Erreur suppression lignes panier: " + e.getMessage());
            }
            
            // 3. Supprimer les lignes de commande liées à ce produit
            try {
                ligneCommandeRepository.deleteByProduitIdProduit(id);
                System.out.println("✅ Lignes de commande supprimées pour produit " + id);
            } catch (Exception e) {
                System.out.println("⚠️ Erreur suppression lignes commande: " + e.getMessage());
            }
            
            // 4. Supprimer le produit
            produitRepository.deleteById(id);
            System.out.println("✅ Produit " + id + " supprimé avec succès");
            
        } catch (Exception e) {
            System.out.println("❌ Erreur lors de la suppression du produit " + id + ": " + e.getMessage());
            throw new RuntimeException("Erreur lors de la suppression du produit: " + e.getMessage(), e);
        }
    }
}
