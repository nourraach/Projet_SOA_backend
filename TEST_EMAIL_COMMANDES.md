# 🧪 Guide de Test - Emails de Commandes

## Prérequis
- Serveur backend démarré sur port 9104 ✅
- Configuration email Gmail fonctionnelle ✅
- Utilisateur avec email valide dans la base de données
- Token admin valide

## Étapes de Test

### 1. Créer une Commande de Test

**En tant qu'utilisateur normal :**
```http
POST http://localhost:9104/api/commandes/checkout
Authorization: Bearer {user_jwt_token}
Content-Type: application/json

{
  "adresse": "123 Rue de Test, 75001 Paris",
  "telephone": "0123456789",
  "modePaiement": "CARTE_BANCAIRE",
  "commentaire": "Commande de test pour vérifier les emails"
}
```

### 2. Tester l'Acceptation de Commande

**En tant qu'admin :**
```http
PUT http://localhost:9104/api/admin/commandes/{id}/accepter
Authorization: Bearer {admin_jwt_token}
```

**Résultat attendu :**
- ✅ Statut de la commande passe à "ACCEPTEE"
- ✅ Email de confirmation envoyé à l'utilisateur
- ✅ Email contient tous les détails de la commande

### 3. Tester le Refus de Commande

**En tant qu'admin :**
```http
PUT http://localhost:9104/api/admin/commandes/{id}/refuser
Authorization: Bearer {admin_jwt_token}
Content-Type: application/json

{
  "motifRefus": "Stock insuffisant pour certains produits"
}
```

**Résultat attendu :**
- ✅ Statut de la commande passe à "REFUSEE"
- ✅ Email de refus envoyé à l'utilisateur
- ✅ Email contient le motif du refus

### 4. Tester la Livraison de Commande

**En tant qu'admin :**
```http
PUT http://localhost:9104/api/admin/commandes/{id}/livrer
Authorization: Bearer {admin_jwt_token}
```

**Résultat attendu :**
- ✅ Statut de la commande passe à "LIVREE"
- ✅ Email de livraison envoyé à l'utilisateur
- ✅ Email de félicitations pour la livraison

## Vérification des Emails

### Contenu Email d'Acceptation
- **Sujet :** "Confirmation de votre commande #[ID]"
- **Couleur :** Vert (#28a745)
- **Contenu :**
  - Salutation personnalisée
  - Numéro de commande
  - Date de commande
  - Statut "ACCEPTÉE"
  - Tableau des produits commandés
  - Récapitulatif des prix
  - Adresse de livraison
  - Mode de paiement

### Contenu Email de Refus
- **Sujet :** "Commande #[ID] - Refusée"
- **Couleur :** Rouge (#dc3545)
- **Contenu :**
  - Message d'excuse
  - Motif du refus
  - Détails de la commande
  - Invitation à repasser commande

### Contenu Email de Livraison
- **Sujet :** "Commande #[ID] - Livrée !"
- **Couleur :** Bleu (#17a2b8)
- **Contenu :**
  - Message de félicitations
  - Confirmation de livraison
  - Remerciements

## Dépannage

### Si les emails ne sont pas reçus :

1. **Vérifier les logs du serveur :**
   ```bash
   # Chercher les erreurs d'email dans les logs
   ```

2. **Vérifier la configuration SMTP :**
   - Host : smtp.gmail.com
   - Port : 587
   - Username : springproject6@gmail.com
   - Password : configuré dans application.properties

3. **Vérifier l'email de l'utilisateur :**
   ```sql
   SELECT email FROM users WHERE id = [user_id];
   ```

4. **Tester l'envoi d'email simple :**
   ```java
   emailService.envoyerEmailSimple("test@example.com", "Test", "Contenu de test");
   ```

## Endpoints Admin pour Tests

### Lister toutes les commandes
```http
GET http://localhost:9104/api/admin/commandes
Authorization: Bearer {admin_jwt_token}
```

### Lister les commandes en attente
```http
GET http://localhost:9104/api/admin/commandes/en-attente
Authorization: Bearer {admin_jwt_token}
```

## Sécurité des Produits

**Mise à jour :** Les endpoints de produits sont maintenant sécurisés :
- ✅ GET `/api/produits/**` - Public (lecture)
- 🔒 POST `/api/produits/**` - Admin seulement
- 🔒 PUT `/api/produits/**` - Admin seulement  
- 🔒 DELETE `/api/produits/**` - Admin seulement

Cela résout l'erreur 403 précédente lors de la suppression de produits.

## Notes Importantes

- Les erreurs d'envoi d'email ne font pas échouer les opérations de commande
- Les emails sont envoyés de manière asynchrone
- Le contenu HTML est responsive et professionnel
- Tous les emails incluent un footer avec mentions légales