package com.project.api.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.Commande;
import com.project.api.model.LigneCommande;
import com.project.api.model.LignePanier;
import com.project.api.model.Panier;
import com.project.api.model.User;
import com.project.api.repository.CommandeRepository;
import com.project.api.repository.PanierRepository;
import com.project.api.repository.UserRepository;

@Service
@Transactional
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final PanierRepository panierRepository;
    private final UserRepository userRepository;

    public CommandeService(CommandeRepository commandeRepository,
                           PanierRepository panierRepository,
                           UserRepository userRepository) {
        this.commandeRepository = commandeRepository;
        this.panierRepository = panierRepository;
        this.userRepository = userRepository;
    }

    public Commande checkout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Panier panier = panierRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Panier vide"));

        if (panier.getLignes().isEmpty())
            throw new RuntimeException("Panier vide");

        Commande commande = new Commande();
        commande.setUser(user);
        commande.setTotal(panier.getTotal());
        commande.setRemise(panier.getRemise());
        commande.setTotalFinal(panier.getTotalFinal());
        commande.setDateCmd(LocalDateTime.now());

        // Copier les lignes du panier dans la commande
        for (LignePanier lp : panier.getLignes()) {
            LigneCommande lc = new LigneCommande();
            lc.setCommande(commande);
            lc.setProduit(lp.getProduit());
            lc.setQuantite(lp.getQuantite());
            lc.setSousTotal(lp.getSousTotal());
            commande.getLignes().add(lc);
        }

        commandeRepository.save(commande);

        // Vider le panier
        panier.getLignes().clear();
        panier.setTotal(0);
        panier.setRemise(0);
        panier.setTotalFinal(0);
        panier.setCodePromo(null);
        panierRepository.save(panier);

        return commande;
    }
}
