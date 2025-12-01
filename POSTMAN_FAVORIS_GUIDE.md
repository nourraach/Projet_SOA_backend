# 🧪 Guide Postman - Test des API Favoris

## 📋 Table des matières
1. [Configuration initiale](#configuration-initiale)
2. [Authentification](#authentification)
3. [Tests des endpoints Favoris](#tests-des-endpoints-favoris)
4. [Scénarios de test complets](#scénarios-de-test-complets)

---

## 🔧 Configuration initiale

### Étape 1 : Créer une nouvelle Collection
1. Ouvrir Postman
2. Cliquer sur "New" → "Collection"
3. Nommer la collection : "E-Commerce API - Favoris"

### Étape 2 : Configurer les variables d'environnement
1. Cliquer sur "Environments" → "Create Environment"
2. Nommer : "E-Commerce Local"
3. Ajouter les variables suivantes :

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| base_url | http://localhost:9104 | http://localhost:9104 |
| token | | (sera rempli automatiquement) |
| user_id | | (sera rempli après login) |
| produit_id | 1 | 1 |

4. Sauvegarder l'environnement
5. Sélectionner cet environnement dans le menu déroulant en haut à droite

---

## 🔐 Authentification

### Étape 1 : Inscription (si nécessaire)

**Requête :**
```
POST {{base_url}}/api/auth/register
```

**Headers :**
```
Content-Type: application/json
```

**Body (raw JSON) :**
```json
{
  "nom": "Dupont",
  "prenom": "Marie",
  "email": "marie.dupont@example.com",
  "password": "MotDePasse123",
  "numTel": "0612345678",
  "dateNaissance": "1995-03-20"
}
```

**Tests (onglet Tests) :**
```javascript
// Sauvegarder le token automatiquement
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
    console.log("Token sauvegardé:", jsonData.token);
}
```

---

### Étape 2 : Connexion

**Requête :**
```
POST {{base_url}}/api/auth/login
```

**Headers :**
```
Content-Type: application/json
```

**Body (raw JSON) :**
```json
{
  "email": "marie.dupont@example.com",
  "password": "MotDePasse123"
}
```

**Tests (onglet Tests) :**
```javascript
// Sauvegarder le token et l'ID utilisateur automatiquement
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
    
    // Pour obtenir l'ID utilisateur, vous devrez faire une requête GET /api/users
    // ou le récupérer depuis votre base de données
    console.log("Token sauvegardé:", jsonData.token);
    console.log("Email:", jsonData.email);
}
```

**Réponse attendue (200 OK) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "marie.dupont@example.com",
  "nom": "Dupont",
  "prenom": "Marie",
  "role": "USER"
}
```

---

### Étape 3 : Récupérer l'ID utilisateur

**Option A : Via la base de données**
- Connectez-vous à PostgreSQL et exécutez :
```sql
SELECT id FROM users WHERE email = 'marie.dupont@example.com';
```
- Copiez l'ID et mettez-le dans la variable `user_id` de Postman

**Option B : Créer un endpoint pour récupérer l'utilisateur connecté**
```
GET {{base_url}}/api/users/me
```
(Si cet endpoint existe dans votre API)

---

## 🧪 Tests des endpoints Favoris

### 1️⃣ Ajouter un produit aux favoris

**Requête :**
```
POST {{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}
```

**Headers :**
```
Authorization: Bearer {{token}}
Content-Type: application/json
```

**Paramètres :**
- `user_id` : ID de l'utilisateur connecté (ex: 1)
- `produit_id` : ID du produit à ajouter (ex: 1)

**Exemple concret :**
```
POST http://localhost:9104/api/favoris/user/1/produit/1
```


**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "userId": 1,
  "produitId": 1,
  "produitNom": "Nom du produit",
  "produitPrix": 29.99,
  "produitImage": "image.jpg",
  "dateAjout": "2024-01-15T10:30:00"
}
```

**Erreurs possibles :**
- **400 Bad Request** : "Produit déjà dans les favoris"
- **403 Forbidden** : "Vous ne pouvez pas modifier les favoris d'un autre utilisateur"
- **404 Not Found** : "Utilisateur non trouvé" ou "Produit non trouvé"

**Tests Postman (onglet Tests) :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has favori data", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('id');
    pm.expect(jsonData).to.have.property('produitNom');
});
```

---

### 2️⃣ Obtenir tous les favoris d'un utilisateur

**Requête :**
```
GET {{base_url}}/api/favoris/user/{{user_id}}
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
GET http://localhost:9104/api/favoris/user/1
```

**Réponse attendue (200 OK) :**
```json
[
  {
    "id": 1,
    "userId": 1,
    "produitId": 1,
    "produitNom": "Produit 1",
    "produitPrix": 29.99,
    "produitImage": "image1.jpg",
    "dateAjout": "2024-01-15T10:30:00"
  },
  {
    "id": 2,
    "userId": 1,
    "produitId": 3,
    "produitNom": "Produit 3",
    "produitPrix": 49.99,
    "produitImage": "image3.jpg",
    "dateAjout": "2024-01-15T11:00:00"
  }
]
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response is an array", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.be.an('array');
});

pm.test("Each favori has required fields", function () {
    var jsonData = pm.response.json();
    if (jsonData.length > 0) {
        pm.expect(jsonData[0]).to.have.property('produitNom');
        pm.expect(jsonData[0]).to.have.property('produitPrix');
    }
});
```

---

### 3️⃣ Vérifier si un produit est dans les favoris

**Requête :**
```
GET {{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}/check
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
GET http://localhost:9104/api/favoris/user/1/produit/1/check
```

**Réponse attendue (200 OK) :**
```json
{
  "estFavori": true
}
```
ou
```json
{
  "estFavori": false
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has estFavori property", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('estFavori');
    pm.expect(jsonData.estFavori).to.be.a('boolean');
});
```

---

### 4️⃣ Obtenir le nombre de favoris

**Requête :**
```
GET {{base_url}}/api/favoris/user/{{user_id}}/count
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
GET http://localhost:9104/api/favoris/user/1/count
```

**Réponse attendue (200 OK) :**
```json
{
  "count": 5
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has count property", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('count');
    pm.expect(jsonData.count).to.be.a('number');
    pm.expect(jsonData.count).to.be.at.least(0);
});
```

---

### 5️⃣ Retirer un produit des favoris

**Requête :**
```
DELETE {{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
DELETE http://localhost:9104/api/favoris/user/1/produit/1
```

**Réponse attendue (200 OK) :**
```json
"Produit retiré des favoris avec succès"
```

**Erreurs possibles :**
- **400 Bad Request** : "Favori non trouvé"
- **403 Forbidden** : "Vous ne pouvez pas modifier les favoris d'un autre utilisateur"

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Success message received", function () {
    pm.expect(pm.response.text()).to.include("succès");
});
```

---

## 🎯 Scénarios de test complets

### Scénario 1 : Cycle complet d'ajout et suppression

**Ordre des requêtes :**

1. **Connexion**
   ```
   POST {{base_url}}/api/auth/login
   ```

2. **Vérifier le nombre initial de favoris**
   ```
   GET {{base_url}}/api/favoris/user/1/count
   ```
   Résultat attendu : `{"count": 0}`

3. **Ajouter un produit aux favoris**
   ```
   POST {{base_url}}/api/favoris/user/1/produit/1
   ```
   Résultat attendu : 200 OK avec les détails du favori

4. **Vérifier que le produit est bien dans les favoris**
   ```
   GET {{base_url}}/api/favoris/user/1/produit/1/check
   ```
   Résultat attendu : `{"estFavori": true}`

5. **Vérifier le nouveau nombre de favoris**
   ```
   GET {{base_url}}/api/favoris/user/1/count
   ```
   Résultat attendu : `{"count": 1}`

6. **Obtenir la liste des favoris**
   ```
   GET {{base_url}}/api/favoris/user/1
   ```
   Résultat attendu : Array avec 1 élément

7. **Retirer le produit des favoris**
   ```
   DELETE {{base_url}}/api/favoris/user/1/produit/1
   ```
   Résultat attendu : Message de succès

8. **Vérifier que le produit n'est plus dans les favoris**
   ```
   GET {{base_url}}/api/favoris/user/1/produit/1/check
   ```
   Résultat attendu : `{"estFavori": false}`

---

### Scénario 2 : Test des erreurs

**Test 1 : Ajouter deux fois le même produit**
```
POST {{base_url}}/api/favoris/user/1/produit/1
POST {{base_url}}/api/favoris/user/1/produit/1  (devrait échouer)
```
Résultat attendu : 400 Bad Request "Produit déjà dans les favoris"

**Test 2 : Accéder aux favoris d'un autre utilisateur**
```
GET {{base_url}}/api/favoris/user/999
```
Résultat attendu : 403 Forbidden

**Test 3 : Ajouter un produit inexistant**
```
POST {{base_url}}/api/favoris/user/1/produit/99999
```
Résultat attendu : 400 Bad Request "Produit non trouvé"

**Test 4 : Requête sans token**
```
GET {{base_url}}/api/favoris/user/1
(sans header Authorization)
```
Résultat attendu : 401 Unauthorized

---

## 📦 Collection Postman prête à l'emploi

### Importer cette collection JSON dans Postman :

```json
{
  "info": {
    "name": "E-Commerce API - Favoris",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Auth",
      "item": [
        {
          "name": "Login",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "if (pm.response.code === 200) {",
                  "    var jsonData = pm.response.json();",
                  "    pm.environment.set('token', jsonData.token);",
                  "    console.log('Token sauvegardé');",
                  "}"
                ]
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"email\": \"marie.dupont@example.com\",\n  \"password\": \"MotDePasse123\"\n}"
            },
            "url": {
              "raw": "{{base_url}}/api/auth/login",
              "host": ["{{base_url}}"],
              "path": ["api", "auth", "login"]
            }
          }
        }
      ]
    },
    {
      "name": "Favoris",
      "item": [
        {
          "name": "Ajouter aux favoris",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}",
              "host": ["{{base_url}}"],
              "path": ["api", "favoris", "user", "{{user_id}}", "produit", "{{produit_id}}"]
            }
          }
        },
        {
          "name": "Obtenir tous les favoris",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/api/favoris/user/{{user_id}}",
              "host": ["{{base_url}}"],
              "path": ["api", "favoris", "user", "{{user_id}}"]
            }
          }
        },
        {
          "name": "Vérifier si favori",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}/check",
              "host": ["{{base_url}}"],
              "path": ["api", "favoris", "user", "{{user_id}}", "produit", "{{produit_id}}", "check"]
            }
          }
        },
        {
          "name": "Nombre de favoris",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/api/favoris/user/{{user_id}}/count",
              "host": ["{{base_url}}"],
              "path": ["api", "favoris", "user", "{{user_id}}", "count"]
            }
          }
        },
        {
          "name": "Retirer des favoris",
          "request": {
            "method": "DELETE",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/api/favoris/user/{{user_id}}/produit/{{produit_id}}",
              "host": ["{{base_url}}"],
              "path": ["api", "favoris", "user", "{{user_id}}", "produit", "{{produit_id}}"]
            }
          }
        }
      ]
    }
  ]
}
```

---

## ⚡ Raccourcis et Astuces Postman

### 1. Utiliser les variables d'environnement
- `{{base_url}}` au lieu de `http://localhost:9104`
- `{{token}}` pour le token JWT
- `{{user_id}}` pour l'ID utilisateur

### 2. Sauvegarder automatiquement le token
Dans l'onglet "Tests" de la requête Login :
```javascript
if (pm.response.code === 200) {
    pm.environment.set("token", pm.response.json().token);
}
```

### 3. Créer des tests automatiques
```javascript
pm.test("Status code is 200", () => {
    pm.response.to.have.status(200);
});
```

### 4. Exécuter toute la collection
- Cliquer sur les "..." à côté du nom de la collection
- Sélectionner "Run collection"
- Voir tous les tests s'exécuter automatiquement

---

## 🐛 Dépannage

### Erreur 401 Unauthorized
- Vérifier que le token est bien dans le header Authorization
- Vérifier que le token n'a pas expiré (24h)
- Se reconnecter pour obtenir un nouveau token

### Erreur 403 Forbidden
- Vérifier que le `user_id` dans l'URL correspond à l'utilisateur connecté
- Vous ne pouvez accéder qu'à vos propres favoris

### Erreur 404 Not Found
- Vérifier que l'URL est correcte
- Vérifier que le serveur est démarré sur le port 9104
- Vérifier que le produit existe dans la base de données

### Pas de réponse
- Vérifier que le serveur Spring Boot est démarré
- Vérifier l'URL : `http://localhost:9104`
- Vérifier les logs du serveur pour voir les erreurs

---

## 📊 Résumé des Endpoints

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| POST | `/api/favoris/user/{userId}/produit/{produitId}` | Ajouter aux favoris | ✅ |
| GET | `/api/favoris/user/{userId}` | Liste des favoris | ✅ |
| GET | `/api/favoris/user/{userId}/produit/{produitId}/check` | Vérifier si favori | ✅ |
| GET | `/api/favoris/user/{userId}/count` | Nombre de favoris | ✅ |
| DELETE | `/api/favoris/user/{userId}/produit/{produitId}` | Retirer des favoris | ✅ |

**Note :** Tous les endpoints nécessitent le header `Authorization: Bearer {token}`
