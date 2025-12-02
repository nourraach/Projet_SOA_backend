package com.project.api.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.api.model.Commande;
import com.project.api.model.LigneCommande;
import com.project.api.model.LignePanier;
import com.project.api.model.ModePaiement;
import com.project.api.model.Panier;
import com.project.api.model.StatutCommande;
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
    private final EmailService emailService;

    public CommandeService(CommandeRepository commandeRepository,
                           PanierRepository panierRepository,
                           UserRepository userRepository,
                           EmailService emailService) {
        this.commandeRepository = commandeRepository;
        this.panierRepository = panierRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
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

    // Nouvelles méthodes pour le système de validation

    public Commande createCommandeFromPanier(String email, String adresse, String tel, 
                                             String modePaiement, String commentaire) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Panier panier = panierRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Panier vide"));

        if (panier.getLignes().isEmpty()) {
            throw new RuntimeException("Panier vide");
        }

        Commande commande = new Commande();
        commande.setUser(user);
        commande.setTotal(panier.getTotal());
        commande.setRemise(panier.getRemise());
        commande.setTotalFinal(panier.getTotalFinal());
        commande.setDateCmd(LocalDateTime.now());
        commande.setStatut(StatutCommande.EN_ATTENTE);
        commande.setAdresseLivraison(adresse);
        commande.setTelephone(tel);
        commande.setModePaiement(ModePaiement.valueOf(modePaiement));
        commande.setCommentaire(commentaire);

        // Copier les lignes du panier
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

    public List<Commande> getCommandesByUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return commandeRepository.findByUserOrderByDateCmdDesc(user);
    }

    public Commande getCommandeById(Long id, String email) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        if (!commande.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Non autorisé à voir cette commande");
        }
        
        return commande;
    }

    public List<Commande> getAllCommandes() {
        return commandeRepository.findAll();
    }

    public List<Commande> getCommandesEnAttente() {
        return commandeRepository.findByStatut(StatutCommande.EN_ATTENTE);
    }

    public Commande accepterCommande(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        commande.setStatut(StatutCommande.ACCEPTEE);
        Commande commandeSauvegardee = commandeRepository.save(commande);
        
        // Envoyer l'email de confirmation à l'utilisateur
        try {
            emailService.envoyerEmailConfirmationCommande(commandeSauvegardee);
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer la transaction
            System.err.println("Erreur lors de l'envoi de l'email de confirmation: " + e.getMessage());
        }
        
        return commandeSauvegardee;
    }

    public Commande refuserCommande(Long id, String motif) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        commande.setStatut(StatutCommande.REFUSEE);
        commande.setMotifRefus(motif);
        Commande commandeSauvegardee = commandeRepository.save(commande);
        
        // Envoyer l'email de refus à l'utilisateur
        try {
            emailService.envoyerEmailRefusCommande(commandeSauvegardee);
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer la transaction
            System.err.println("Erreur lors de l'envoi de l'email de refus: " + e.getMessage());
        }
        
        return commandeSauvegardee;
    }

    public Commande livrerCommande(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Commande non trouvée"));
        commande.setStatut(StatutCommande.LIVREE);
        Commande commandeSauvegardee = commandeRepository.save(commande);
        
        // Envoyer l'email de livraison à l'utilisateur
        try {
            emailService.envoyerEmailLivraisonCommande(commandeSauvegardee);
        } catch (Exception e) {
            // Log l'erreur mais ne pas faire échouer la transaction
            System.err.println("Erreur lors de l'envoi de l'email de livraison: " + e.getMessage());
        }
        
        return commandeSauvegardee;
    }
}
