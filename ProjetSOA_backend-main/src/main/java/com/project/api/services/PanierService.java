package com.project.api.services;


import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.CodePromo;
import com.project.api.model.LignePanier;
import com.project.api.model.Panier;
import com.project.api.model.Produit;
import com.project.api.model.User;
import com.project.api.repository.CodePromoRepository;
import com.project.api.repository.LignePanierRepository;
import com.project.api.repository.PanierRepository;
import com.project.api.repository.ProduitRepository;
import com.project.api.repository.UserRepository;

@Service
@Transactional
public class PanierService {

    private final PanierRepository panierRepository;
    private final LignePanierRepository lignePanierRepository;
    private final ProduitRepository produitRepository;
    private final UserRepository userRepository;
    private final CodePromoRepository codePromoRepository;

    public PanierService(PanierRepository panierRepository,
                         LignePanierRepository lignePanierRepository,
                         ProduitRepository produitRepository,
                         UserRepository userRepository,
                         CodePromoRepository codePromoRepository) {
        this.panierRepository = panierRepository;
        this.lignePanierRepository = lignePanierRepository;
        this.produitRepository = produitRepository;
        this.userRepository = userRepository;
        this.codePromoRepository = codePromoRepository;
    }

    public Panier getOrCreateCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return panierRepository.findByUser(user).orElseGet(() -> {
            Panier p = new Panier(user);
            p.setTotal(0);
            p.setRemise(0);
            p.setTotalFinal(0);
            return panierRepository.save(p);
        });
    }

    public Panier addProduct(Long userId, Long produitId, int quantite) {
        if (quantite == 0) {
            throw new RuntimeException("Quantité invalide");
        }

        Panier panier = getOrCreateCart(userId);
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit not found"));

        Optional<LignePanier> ligneOpt = panier.getLignes().stream()
                .filter(l -> l.getProduit().getIdProduit().equals(produitId))
                .findFirst();

        LignePanier ligne;

        if (ligneOpt.isPresent()) {
            ligne = ligneOpt.get();

            int newQte = ligne.getQuantite() + quantite;

            if (newQte <= 0) {
                panier.getLignes().remove(ligne); // supprime la ligne
            } else {
                ligne.setQuantite(newQte);
                ligne.setSousTotal(newQte * produit.getPrix_unitaires());
            }
        } else {
            if (quantite <= 0) {
                throw new RuntimeException("Quantité invalide pour nouvel ajout.");
            }

            ligne = new LignePanier(panier, produit, quantite, produit.getPrix_unitaires() * quantite);
            panier.getLignes().add(ligne);
        }

        panierRepository.save(panier);
        calculateTotals(panier);

        return panier;
    }

    public Panier removeProduct(Long userId, Long produitId) {
        Panier panier = getOrCreateCart(userId);
        panier.getLignes().removeIf(l -> l.getProduit().getIdProduit().equals(produitId));
        panierRepository.save(panier);
        calculateTotals(panier);
        return panier;
    }

    public Panier applyPromo(Long userId, String code) {
        Panier panier = getOrCreateCart(userId);
        CodePromo promo = codePromoRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Code promo invalide"));
        if (!promo.isActif()) throw new RuntimeException("Code promo désactivé");
        panier.setCodePromo(promo);
        calculateTotals(panier);
        return panier;
    }

    public Panier removePromo(Long userId) {
        Panier panier = getOrCreateCart(userId);
        panier.setCodePromo(null);
        calculateTotals(panier);
        return panier;
    }

    public void calculateTotals(Panier panier) {
        double total = panier.getLignes().stream()
                .mapToDouble(LignePanier::getSousTotal).sum();
        panier.setTotal(total);

        double remise = 0;
        if (panier.getCodePromo() != null) {
            CodePromo cp = panier.getCodePromo();
            if (cp.getPourcentage() != null) remise = total * (cp.getPourcentage() / 100);
            else if (cp.getMontantFixe() != null) remise = cp.getMontantFixe();
        }
        panier.setRemise(remise);
        panier.setTotalFinal(total - remise);
        panierRepository.save(panier);
    }

    public Panier clearCart(Long userId) {
        Panier panier = getOrCreateCart(userId);
        panier.getLignes().clear();
        panier.setTotal(0);
        panier.setRemise(0);
        panier.setTotalFinal(0);
        panier.setCodePromo(null);
        panierRepository.save(panier);
        return panier;
    }
}
