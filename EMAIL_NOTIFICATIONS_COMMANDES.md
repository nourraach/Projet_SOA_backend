# 📧 Système de Notifications Email pour les Commandes

## Vue d'ensemble

Le système d'email automatique a été implémenté pour notifier les utilisateurs des changements de statut de leurs commandes. Chaque fois qu'un administrateur modifie le statut d'une commande, l'utilisateur concerné reçoit automatiquement un email de notification.

## Fonctionnalités Implémentées

### 1. ✅ Email de Confirmation d'Acceptation
- **Déclencheur** : Quand l'admin accepte une commande via `PUT /api/admin/commandes/{id}/accepter`
- **Destinataire** : L'utilisateur qui a passé la commande
- **Contenu** : 
  - Confirmation que la commande est acceptée
  - Détails complets de la commande
  - Liste des produits commandés
  - Récapitulatif des prix
  - Informations de livraison

### 2. ❌ Email de Refus de Commande
- **Déclencheur** : Quand l'admin refuse une commande via `PUT /api/admin/commandes/{id}/refuser`
- **Destinataire** : L'utilisateur qui a passé la commande
- **Contenu** :
  - Notification du refus
  - Motif du refus (fourni par l'admin)
  - Détails de la commande refusée
  - Message d'excuse et invitation à repasser commande

### 3. 🚚 Email de Livraison
- **Déclencheur** : Quand l'admin marque une commande comme livrée via `PUT /api/admin/commandes/{id}/livrer`
- **Destinataire** : L'utilisateur qui a passé la commande
- **Contenu** :
  - Confirmation de livraison
  - Détails de la commande livrée
  - Message de remerciement

### 4. 🔐 Email de Réinitialisation de Mot de Passe
- **Déclencheur** : Demande de réinitialisation de mot de passe
- **Contenu** : Lien sécurisé pour réinitialiser le mot de passe

## Configuration Email

### Paramètres SMTP (application.properties)
```properties
# Configuration Gmail SMTP
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=springproject6@gmail.com
spring.mail.password=rqpx wait orfw hahm
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.from=springproject6@gmail.com
```

## Architecture Technique

### Service EmailService
- **Localisation** : `src/main/java/com/project/api/services/EmailService.java`
- **Responsabilités** :
  - Envoi d'emails HTML formatés
  - Construction du contenu des emails
  - Gestion des erreurs d'envoi

### Intégration dans CommandeService
- **Localisation** : `src/main/java/com/project/api/services/CommandeService.java`
- **Modifications** :
  - Injection du `EmailService`
  - Appel automatique lors des changements de statut
  - Gestion des erreurs sans faire échouer la transaction

## Endpoints Concernés

### Admin - Gestion des Commandes
```
PUT /api/admin/commandes/{id}/accepter  → Email de confirmation
PUT /api/admin/commandes/{id}/refuser   → Email de refus
PUT /api/admin/commandes/{id}/livrer    → Email de livraison
```

## Format des Emails

### Design
- **Style** : HTML responsive avec CSS intégré
- **Couleurs** :
  - Vert (#28a745) pour les acceptations
  - Rouge (#dc3545) pour les refus
  - Bleu (#17a2b8) pour les livraisons
- **Structure** :
  - Header coloré avec icône
  - Informations de commande dans un encadré
  - Tableau des produits
  - Récapitulatif des totaux
  - Footer avec mentions légales

### Contenu Dynamique
- Nom de l'utilisateur
- Numéro de commande
- Date de commande
- Statut actuel
- Liste détaillée des produits
- Montants (sous-total, remise, total final)
- Adresse de livraison
- Mode de paiement
- Commentaires éventuels

## Gestion des Erreurs

### Stratégie de Résilience
- Les erreurs d'envoi d'email ne font pas échouer la transaction de mise à jour de commande
- Les erreurs sont loggées dans la console
- L'opération principale (changement de statut) continue même si l'email échoue

### Logs d'Erreur
```java
System.err.println("Erreur lors de l'envoi de l'email de confirmation: " + e.getMessage());
```

## Test de la Fonctionnalité

### Prérequis
1. Serveur démarré sur le port 9104
2. Base de données PostgreSQL connectée
3. Configuration email valide
4. Utilisateur avec email valide dans la base

### Scénario de Test
1. **Créer une commande** via l'interface utilisateur
2. **Se connecter en tant qu'admin**
3. **Accepter la commande** via `PUT /api/admin/commandes/{id}/accepter`
4. **Vérifier la réception de l'email** dans la boîte mail de l'utilisateur

### Exemple de Requête
```http
PUT http://localhost:9104/api/admin/commandes/1/accepter
Authorization: Bearer {admin_jwt_token}
```

## Sécurité

### Authentification
- Seuls les administrateurs peuvent modifier le statut des commandes
- Protection par JWT et rôle ADMIN
- Annotation `@PreAuthorize("hasRole('ADMIN')")`

### Données Sensibles
- Les emails ne contiennent pas d'informations de paiement sensibles
- Seules les informations de commande publiques sont incluses

## Maintenance

### Surveillance
- Surveiller les logs d'erreur d'envoi d'email
- Vérifier la validité de la configuration SMTP
- Tester périodiquement l'envoi d'emails

### Évolutions Possibles
- Ajout de templates d'email personnalisables
- Système de retry en cas d'échec d'envoi
- Notifications par SMS en complément
- Emails de suivi de livraison avec tracking