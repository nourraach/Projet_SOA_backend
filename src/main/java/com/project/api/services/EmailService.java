package com.project.api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.project.api.model.Commande;
import com.project.api.model.LigneCommande;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.properties.mail.from}")
    private String fromEmail;

    /**
     * Envoyer un email de confirmation d'acceptation de commande
     */
    public void envoyerEmailConfirmationCommande(Commande commande) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(commande.getUser().getEmail());
            helper.setSubject("Confirmation de votre commande #" + commande.getIdCommande());

            String htmlContent = construireEmailConfirmation(commande);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de confirmation", e);
        }
    }

    /**
     * Construire le contenu HTML de l'email de confirmation
     */
    private String construireEmailConfirmation(Commande commande) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f4f4f4; }");
        html.append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
        html.append(".header { background-color: #28a745; color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; margin: -20px -20px 20px -20px; }");
        html.append(".order-info { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".product-table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        html.append(".product-table th, .product-table td { border: 1px solid #ddd; padding: 12px; text-align: left; }");
        html.append(".product-table th { background-color: #f8f9fa; font-weight: bold; }");
        html.append(".total-section { background-color: #e9ecef; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #666; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>✅ Commande Acceptée !</h1>");
        html.append("</div>");
        
        // Salutation
        html.append("<p>Bonjour <strong>").append(commande.getUser().getNom()).append("</strong>,</p>");
        html.append("<p>Nous avons le plaisir de vous informer que votre commande a été <strong>acceptée</strong> et est en cours de préparation.</p>");
        
        // Informations de la commande
        html.append("<div class='order-info'>");
        html.append("<h3>📋 Détails de votre commande</h3>");
        html.append("<p><strong>Numéro de commande :</strong> #").append(commande.getIdCommande()).append("</p>");
        html.append("<p><strong>Date de commande :</strong> ").append(commande.getDateCmd().toLocalDate()).append("</p>");
        html.append("<p><strong>Statut :</strong> <span style='color: #28a745; font-weight: bold;'>ACCEPTÉE</span></p>");
        if (commande.getAdresseLivraison() != null) {
            html.append("<p><strong>Adresse de livraison :</strong> ").append(commande.getAdresseLivraison()).append("</p>");
        }
        if (commande.getTelephone() != null) {
            html.append("<p><strong>Téléphone :</strong> ").append(commande.getTelephone()).append("</p>");
        }
        html.append("</div>");
        
        // Produits commandés
        html.append("<h3>🛍️ Produits commandés</h3>");
        html.append("<table class='product-table'>");
        html.append("<thead>");
        html.append("<tr>");
        html.append("<th>Produit</th>");
        html.append("<th>Quantité</th>");
        html.append("<th>Prix unitaire</th>");
        html.append("<th>Sous-total</th>");
        html.append("</tr>");
        html.append("</thead>");
        html.append("<tbody>");
        
        for (LigneCommande ligne : commande.getLignes()) {
            html.append("<tr>");
            html.append("<td>").append(ligne.getProduit().getLibelle()).append("</td>");
            html.append("<td>").append(ligne.getQuantite()).append("</td>");
            html.append("<td>").append(String.format("%.2f", ligne.getProduit().getPrix_unitaires())).append(" €</td>");
            html.append("<td>").append(String.format("%.2f", ligne.getSousTotal())).append(" €</td>");
            html.append("</tr>");
        }
        
        html.append("</tbody>");
        html.append("</table>");
        
        // Totaux
        html.append("<div class='total-section'>");
        html.append("<h3>💰 Récapitulatif</h3>");
        html.append("<p><strong>Sous-total :</strong> ").append(String.format("%.2f", commande.getTotal())).append(" €</p>");
        if (commande.getRemise() > 0) {
            html.append("<p><strong>Remise :</strong> -").append(String.format("%.2f", commande.getRemise())).append(" €</p>");
        }
        html.append("<p style='font-size: 18px; color: #28a745;'><strong>Total final : ").append(String.format("%.2f", commande.getTotalFinal())).append(" €</strong></p>");
        html.append("</div>");
        
        // Mode de paiement
        if (commande.getModePaiement() != null) {
            html.append("<p><strong>💳 Mode de paiement :</strong> ").append(commande.getModePaiement().toString()).append("</p>");
        }
        
        // Commentaire s'il y en a un
        if (commande.getCommentaire() != null && !commande.getCommentaire().trim().isEmpty()) {
            html.append("<div class='order-info'>");
            html.append("<h4>💬 Votre commentaire :</h4>");
            html.append("<p><em>").append(commande.getCommentaire()).append("</em></p>");
            html.append("</div>");
        }
        
        // Message de remerciement
        html.append("<p>Votre commande sera préparée dans les plus brefs délais. Vous recevrez un nouvel email dès qu'elle sera expédiée.</p>");
        html.append("<p>Merci pour votre confiance !</p>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p>---</p>");
        html.append("<p>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>");
        html.append("<p>© 2024 Notre E-Commerce - Tous droits réservés</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * Envoyer un email de refus de commande
     */
    public void envoyerEmailRefusCommande(Commande commande) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(commande.getUser().getEmail());
            helper.setSubject("Commande #" + commande.getIdCommande() + " - Refusée");

            String htmlContent = construireEmailRefus(commande);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de refus", e);
        }
    }

    /**
     * Construire le contenu HTML de l'email de refus
     */
    private String construireEmailRefus(Commande commande) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f4f4f4; }");
        html.append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
        html.append(".header { background-color: #dc3545; color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; margin: -20px -20px 20px -20px; }");
        html.append(".order-info { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".motif-section { background-color: #fff3cd; border: 1px solid #ffeaa7; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #666; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>❌ Commande Refusée</h1>");
        html.append("</div>");
        
        // Salutation
        html.append("<p>Bonjour <strong>").append(commande.getUser().getNom()).append("</strong>,</p>");
        html.append("<p>Nous sommes désolés de vous informer que votre commande n'a pas pu être acceptée.</p>");
        
        // Informations de la commande
        html.append("<div class='order-info'>");
        html.append("<h3>📋 Détails de votre commande</h3>");
        html.append("<p><strong>Numéro de commande :</strong> #").append(commande.getIdCommande()).append("</p>");
        html.append("<p><strong>Date de commande :</strong> ").append(commande.getDateCmd().toLocalDate()).append("</p>");
        html.append("<p><strong>Statut :</strong> <span style='color: #dc3545; font-weight: bold;'>REFUSÉE</span></p>");
        html.append("<p><strong>Montant :</strong> ").append(String.format("%.2f", commande.getTotalFinal())).append(" €</p>");
        html.append("</div>");
        
        // Motif du refus
        if (commande.getMotifRefus() != null && !commande.getMotifRefus().trim().isEmpty()) {
            html.append("<div class='motif-section'>");
            html.append("<h3>⚠️ Motif du refus</h3>");
            html.append("<p>").append(commande.getMotifRefus()).append("</p>");
            html.append("</div>");
        }
        
        // Message d'excuse et d'aide
        html.append("<p>Nous nous excusons pour ce désagrément. Si vous avez des questions concernant ce refus, n'hésitez pas à nous contacter.</p>");
        html.append("<p>Vous pouvez passer une nouvelle commande à tout moment sur notre site.</p>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p>---</p>");
        html.append("<p>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>");
        html.append("<p>© 2024 Notre E-Commerce - Tous droits réservés</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * Envoyer un email de livraison de commande
     */
    public void envoyerEmailLivraisonCommande(Commande commande) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(commande.getUser().getEmail());
            helper.setSubject("Commande #" + commande.getIdCommande() + " - Livrée !");

            String htmlContent = construireEmailLivraison(commande);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de livraison", e);
        }
    }

    /**
     * Construire le contenu HTML de l'email de livraison
     */
    private String construireEmailLivraison(Commande commande) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f4f4f4; }");
        html.append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
        html.append(".header { background-color: #17a2b8; color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; margin: -20px -20px 20px -20px; }");
        html.append(".order-info { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #666; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>🚚 Commande Livrée !</h1>");
        html.append("</div>");
        
        // Salutation
        html.append("<p>Bonjour <strong>").append(commande.getUser().getNom()).append("</strong>,</p>");
        html.append("<p>Excellente nouvelle ! Votre commande a été <strong>livrée avec succès</strong> !</p>");
        
        // Informations de la commande
        html.append("<div class='order-info'>");
        html.append("<h3>📋 Détails de votre commande</h3>");
        html.append("<p><strong>Numéro de commande :</strong> #").append(commande.getIdCommande()).append("</p>");
        html.append("<p><strong>Date de commande :</strong> ").append(commande.getDateCmd().toLocalDate()).append("</p>");
        html.append("<p><strong>Statut :</strong> <span style='color: #17a2b8; font-weight: bold;'>LIVRÉE</span></p>");
        html.append("<p><strong>Montant :</strong> ").append(String.format("%.2f", commande.getTotalFinal())).append(" €</p>");
        if (commande.getAdresseLivraison() != null) {
            html.append("<p><strong>Adresse de livraison :</strong> ").append(commande.getAdresseLivraison()).append("</p>");
        }
        html.append("</div>");
        
        // Message de remerciement
        html.append("<p>🎉 Nous espérons que vous êtes satisfait(e) de votre achat !</p>");
        html.append("<p>Si vous avez des questions ou des préoccupations concernant votre commande, n'hésitez pas à nous contacter.</p>");
        html.append("<p>Merci de nous avoir fait confiance pour votre achat. Nous espérons vous revoir bientôt !</p>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p>---</p>");
        html.append("<p>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>");
        html.append("<p>© 2024 Notre E-Commerce - Tous droits réservés</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * Envoyer un email de réinitialisation de mot de passe
     */
    public void sendPasswordResetEmail(String email, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(email);
            helper.setSubject("Réinitialisation de votre mot de passe");

            String resetUrl = "http://localhost:4200/reset-password?token=" + token;
            
            String htmlContent = construireEmailResetPassword(resetUrl);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email de réinitialisation", e);
        }
    }

    /**
     * Construire le contenu HTML de l'email de réinitialisation
     */
    private String construireEmailResetPassword(String resetUrl) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 0; padding: 20px; background-color: #f4f4f4; }");
        html.append(".container { max-width: 600px; margin: 0 auto; background-color: white; padding: 20px; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }");
        html.append(".header { background-color: #007bff; color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; margin: -20px -20px 20px -20px; }");
        html.append(".button { display: inline-block; padding: 12px 24px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }");
        html.append(".footer { text-align: center; margin-top: 30px; color: #666; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");
        
        html.append("<div class='container'>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>🔐 Réinitialisation de mot de passe</h1>");
        html.append("</div>");
        
        // Contenu
        html.append("<p>Bonjour,</p>");
        html.append("<p>Vous avez demandé la réinitialisation de votre mot de passe.</p>");
        html.append("<p>Cliquez sur le bouton ci-dessous pour créer un nouveau mot de passe :</p>");
        
        html.append("<div style='text-align: center;'>");
        html.append("<a href='").append(resetUrl).append("' class='button'>Réinitialiser mon mot de passe</a>");
        html.append("</div>");
        
        html.append("<p>Si le bouton ne fonctionne pas, copiez et collez ce lien dans votre navigateur :</p>");
        html.append("<p><a href='").append(resetUrl).append("'>").append(resetUrl).append("</a></p>");
        
        html.append("<p><strong>Important :</strong> Ce lien expire dans 1 heure pour des raisons de sécurité.</p>");
        html.append("<p>Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.</p>");
        
        // Footer
        html.append("<div class='footer'>");
        html.append("<p>---</p>");
        html.append("<p>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>");
        html.append("<p>© 2024 Notre E-Commerce - Tous droits réservés</p>");
        html.append("</div>");
        
        html.append("</div>");
        html.append("</body>");
        html.append("</html>");
        
        return html.toString();
    }

    /**
     * Envoyer un email simple (pour d'autres usages)
     */
    public void envoyerEmailSimple(String destinataire, String sujet, String contenu) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(contenu);
            
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email", e);
        }
    }
}