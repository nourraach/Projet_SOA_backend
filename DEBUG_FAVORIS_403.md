# 🔍 Résolution du problème 403 Forbidden sur les Favoris

## ❌ Problème

Vous recevez une erreur **403 Forbidden** quand vous essayez d'accéder à :
```
POST http://localhost:9106/api/favoris/user/1/produit/1
```

## 🎯 Cause

Le contrôleur `FavoriController` vérifie que l'ID de l'utilisateur connecté (extrait du token JWT) correspond à l'ID dans l'URL. 

Votre token contient l'email `abir@example.com`, mais vous essayez d'accéder aux favoris de l'utilisateur avec l'ID `1`. Il y a probablement un décalage entre votre vrai ID et celui que vous utilisez.

## ✅ Solution en 3 étapes

### Étape 1 : Trouver votre vrai ID utilisateur

**Méthode A : Via l'API (Recommandé)**

Faites cette requête dans Postman :

```
GET http://localhost:9106/api/users/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhYmlyQGV4YW1wbGUuY29tIiwiaWF0IjoxNzY0MTgxMTkwLCJleHAiOjE3NjQyNjc1OTB9.sP5-WZzXfhNx_vsXEndHsJTsDaoccR_hnmi8nS2cC2M
```

La réponse vous donnera votre ID :
```json
{
  "id": 2,  // ← Votre vrai ID
  "nom": "...",
  "prenom": "...",
  "email": "abir@example.com",
  "role": "USER"
}
```

**Méthode B : Via la base de données**

Connectez-vous à PostgreSQL et exécutez :
```sql
SELECT id, email FROM users WHERE email = 'abir@example.com';
```

---

### Étape 2 : Utiliser le bon ID dans vos requêtes

Une fois que vous connaissez votre ID (par exemple, si c'est `2`), utilisez-le dans l'URL :

```
POST http://localhost:9106/api/favoris/user/2/produit/1
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhYmlyQGV4YW1wbGUuY29tIiwiaWF0IjoxNzY0MTgxMTkwLCJleHAiOjE3NjQyNjc1OTB9.sP5-WZzXfhNx_vsXEndHsJTsDaoccR_hnmi8nS2cC2M
```

---

### Étape 3 : Vérifier que le produit existe

Assurez-vous que le produit avec l'ID `1` existe dans votre base de données :

```sql
SELECT id, nom FROM produit WHERE id = 1;
```

Ou via l'API :
```
GET http://localhost:9106/api/produits/1
```

---

## 🧪 Test Complet dans Postman

### 1. Connexion
```
POST http://localhost:9106/api/auth/login
Content-Type: application/json

{
  "email": "abir@example.com",
  "password": "votre_mot_de_passe"
}
```

**Réponse :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "abir@example.com",
  "nom": "...",
  "prenom": "...",
  "role": "USER"
}
```

→ Copiez le token

---

### 2. Récupérer votre ID
```
GET http://localhost:9106/api/users/me
Authorization: Bearer {votre_token}
```

**Réponse :**
```json
{
  "id": 2,  // ← Notez cet ID
  "email": "abir@example.com",
  ...
}
```

---

### 3. Ajouter un produit aux favoris
```
POST http://localhost:9106/api/favoris/user/2/produit/1
Authorization: Bearer {votre_token}
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "userId": 2,
  "produitId": 1,
  "produitNom": "Nom du produit",
  "produitPrix": 29.99,
  "dateAjout": "2024-01-15T10:30:00"
}
```

---

## 🔧 Alternative : Simplifier l'API (Recommandé)

Pour éviter ce problème à l'avenir, vous pouvez modifier le contrôleur pour qu'il utilise automatiquement l'ID de l'utilisateur connecté au lieu de le demander dans l'URL.

### Nouvelle version du FavoriController (optionnel)

```java
// Au lieu de : POST /api/favoris/user/{userId}/produit/{produitId}
// Utiliser : POST /api/favoris/produit/{produitId}

@PostMapping("/produit/{produitId}")
public ResponseEntity<?> ajouterAuxFavoris(
        @PathVariable Long produitId,
        Authentication authentication) {
    try {
        User currentUser = (User) authentication.getPrincipal();
        Long userId = currentUser.getId();
        
        FavoriResponse favori = favoriService.ajouterAuxFavoris(userId, produitId);
        return ResponseEntity.ok(favori);
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
    }
}
```

Avec cette modification, vous n'auriez plus besoin de spécifier l'ID utilisateur dans l'URL :
```
POST http://localhost:9106/api/favoris/produit/1
Authorization: Bearer {token}
```

---

## 📝 Checklist de débogage

- [ ] J'ai testé `/api/users/me` pour récupérer mon ID
- [ ] J'utilise le bon ID dans l'URL des favoris
- [ ] Mon token JWT est valide (pas expiré)
- [ ] Le header Authorization est bien formaté : `Bearer {token}` (avec un espace)
- [ ] Le produit avec l'ID spécifié existe dans la base de données
- [ ] Le serveur est bien démarré sur le port 9106

---

## 🐛 Messages d'erreur possibles

| Code | Message | Solution |
|------|---------|----------|
| 403 | "Vous ne pouvez pas modifier les favoris d'un autre utilisateur" | Utilisez votre vrai ID utilisateur |
| 401 | Unauthorized | Token manquant ou invalide |
| 400 | "Utilisateur non trouvé" | L'ID utilisateur n'existe pas |
| 400 | "Produit non trouvé" | L'ID produit n'existe pas |
| 400 | "Produit déjà dans les favoris" | Le produit est déjà favori |

---

## 💡 Astuce Postman

Créez une variable d'environnement `user_id` dans Postman et mettez-la à jour automatiquement après le login :

**Dans l'onglet Tests de la requête `/api/users/me` :**
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("user_id", jsonData.id);
    console.log("User ID sauvegardé:", jsonData.id);
}
```

Ensuite, utilisez `{{user_id}}` dans vos URLs :
```
POST http://localhost:9106/api/favoris/user/{{user_id}}/produit/1
```
