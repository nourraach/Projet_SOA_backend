# 🧪 Guide Postman - Test des API Panier

## 📋 Table des matières
1. [Configuration initiale](#configuration-initiale)
2. [Authentification](#authentification)
3. [Tests des endpoints Panier](#tests-des-endpoints-panier)
4. [Scénarios de test complets](#scénarios-de-test-complets)

---

## 🔧 Configuration initiale

### Étape 1 : Créer une Collection
1. Ouvrir Postman
2. Cliquer sur "New" → "Collection"
3. Nommer : "E-Commerce API - Panier"

### Étape 2 : Variables d'environnement
1. Cliquer sur "Environments" → "Create Environment"
2. Nommer : "E-Commerce Local"
3. Ajouter les variables :

| Variable | Initial Value | Current Value |
|----------|---------------|---------------|
| base_url | http://localhost:9108 | http://localhost:9108 |
| token | | (sera rempli après login) |
| produit_id | 1 | 1 |

4. Sauvegarder et sélectionner cet environnement

---

## 🔐 Authentification

### Connexion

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
  "email": "abir@example.com",
  "password": "votre_mot_de_passe"
}
```

**Tests (onglet Tests) :**
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
    pm.environment.set("user_id", jsonData.id);
    console.log("Token sauvegardé:", jsonData.token);
    console.log("User ID:", jsonData.id);
}
```

**Réponse attendue (200 OK) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "id": 2,
  "email": "abir@example.com",
  "nom": "Nom",
  "prenom": "Prenom",
  "role": "USER"
}
```

---

## 🛒 Tests des endpoints Panier

### 1️⃣ Voir mon panier

**Requête :**
```
GET {{base_url}}/cart
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
GET http://localhost:9108/cart
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom",
    "email": "abir@example.com"
  },
  "lignesPanier": [],
  "codePromo": null,
  "total": 0.0,
  "totalAvecPromo": 0.0
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has panier data", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('id');
    pm.expect(jsonData).to.have.property('lignesPanier');
    pm.expect(jsonData).to.have.property('total');
});
```

---

### 2️⃣ Ajouter un produit au panier

**Requête :**
```
POST {{base_url}}/cart/add/{{produit_id}}?quantite=2
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Paramètres :**
- `produit_id` : ID du produit à ajouter (ex: 1)
- `quantite` : Quantité (optionnel, défaut: 1)

**Exemple concret :**
```
POST http://localhost:9108/cart/add/1?quantite=2
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom"
  },
  "lignesPanier": [
    {
      "id": 1,
      "produit": {
        "id": 1,
        "nom": "Produit 1",
        "prix": 29.99,
        "description": "Description du produit"
      },
      "quantite": 2,
      "sousTotal": 59.98
    }
  ],
  "total": 59.98,
  "totalAvecPromo": 59.98
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Product added to cart", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.lignesPanier).to.be.an('array');
    pm.expect(jsonData.lignesPanier.length).to.be.greaterThan(0);
    pm.expect(jsonData.total).to.be.greaterThan(0);
});
```

---

### 3️⃣ Retirer un produit du panier

**Requête :**
```
DELETE {{base_url}}/cart/remove/{{produit_id}}
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
DELETE http://localhost:9108/cart/remove/1
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom"
  },
  "lignesPanier": [],
  "total": 0.0,
  "totalAvecPromo": 0.0
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Product removed from cart", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('lignesPanier');
});
```

---

### 4️⃣ Appliquer un code promo

**Requête :**
```
POST {{base_url}}/cart/applyPromo/PROMO2024
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
POST http://localhost:9108/cart/applyPromo/PROMO2024
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom"
  },
  "lignesPanier": [
    {
      "id": 1,
      "produit": {
        "id": 1,
        "nom": "Produit 1",
        "prix": 29.99
      },
      "quantite": 2,
      "sousTotal": 59.98
    }
  ],
  "codePromo": {
    "id": 1,
    "code": "PROMO2024",
    "pourcentageReduction": 10.0
  },
  "total": 59.98,
  "totalAvecPromo": 53.98
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Promo code applied", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.codePromo).to.not.be.null;
    pm.expect(jsonData.totalAvecPromo).to.be.lessThan(jsonData.total);
});
```

---

### 5️⃣ Retirer le code promo

**Requête :**
```
DELETE {{base_url}}/cart/removePromo
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
DELETE http://localhost:9108/cart/removePromo
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom"
  },
  "lignesPanier": [
    {
      "id": 1,
      "produit": {
        "id": 1,
        "nom": "Produit 1",
        "prix": 29.99
      },
      "quantite": 2,
      "sousTotal": 59.98
    }
  ],
  "codePromo": null,
  "total": 59.98,
  "totalAvecPromo": 59.98
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Promo code removed", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.codePromo).to.be.null;
    pm.expect(jsonData.totalAvecPromo).to.equal(jsonData.total);
});
```

---

### 6️⃣ Vider le panier

**Requête :**
```
DELETE {{base_url}}/cart/clear
```

**Headers :**
```
Authorization: Bearer {{token}}
```

**Exemple concret :**
```
DELETE http://localhost:9108/cart/clear
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "user": {
    "id": 2,
    "nom": "Nom",
    "prenom": "Prenom"
  },
  "lignesPanier": [],
  "codePromo": null,
  "total": 0.0,
  "totalAvecPromo": 0.0
}
```

**Tests Postman :**
```javascript
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Cart is empty", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.lignesPanier).to.be.an('array').that.is.empty;
    pm.expect(jsonData.total).to.equal(0);
});
```

---

## 🎯 Scénarios de test complets

### Scénario 1 : Cycle complet d'achat

**Ordre des requêtes :**

1. **Connexion**
   ```
   POST {{base_url}}/api/auth/login
   ```

2. **Voir le panier (vide au départ)**
   ```
   GET {{base_url}}/cart
   ```
   Résultat attendu : Panier vide, total = 0

3. **Ajouter le produit 1 (quantité 2)**
   ```
   POST {{base_url}}/cart/add/1?quantite=2
   ```
   Résultat attendu : 1 ligne dans le panier, total = 59.98

4. **Ajouter le produit 2 (quantité 1)**
   ```
   POST {{base_url}}/cart/add/2?quantite=1
   ```
   Résultat attendu : 2 lignes dans le panier

5. **Voir le panier mis à jour**
   ```
   GET {{base_url}}/cart
   ```
   Résultat attendu : 2 produits dans le panier

6. **Appliquer un code promo**
   ```
   POST {{base_url}}/cart/applyPromo/PROMO2024
   ```
   Résultat attendu : totalAvecPromo < total

7. **Retirer le produit 1**
   ```
   DELETE {{base_url}}/cart/remove/1
   ```
   Résultat attendu : 1 seul produit dans le panier

8. **Vider le panier**
   ```
   DELETE {{base_url}}/cart/clear
   ```
   Résultat attendu : Panier vide

---

### Scénario 2 : Test des erreurs

**Test 1 : Ajouter un produit inexistant**
```
POST {{base_url}}/cart/add/99999?quantite=1
Authorization: Bearer {{token}}
```
Résultat attendu : 400 Bad Request "Produit non trouvé"

**Test 2 : Appliquer un code promo invalide**
```
POST {{base_url}}/cart/applyPromo/INVALID_CODE
Authorization: Bearer {{token}}
```
Résultat attendu : 400 Bad Request "Code promo invalide"

**Test 3 : Requête sans token**
```
GET {{base_url}}/cart
(sans header Authorization)
```
Résultat attendu : 401 Unauthorized

**Test 4 : Token expiré**
```
GET {{base_url}}/cart
Authorization: Bearer ancien_token_expiré
```
Résultat attendu : 401 Unauthorized

---

## 📦 Collection Postman JSON

Importez cette collection dans Postman :

```json
{
  "info": {
    "name": "E-Commerce API - Panier",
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
                  "    pm.environment.set('user_id', jsonData.id);",
                  "    console.log('Token et User ID sauvegardés');",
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
              "raw": "{\n  \"email\": \"abir@example.com\",\n  \"password\": \"votre_mot_de_passe\"\n}"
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
      "name": "Panier",
      "item": [
        {
          "name": "Voir mon panier",
          "request": {
            "method": "GET",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart",
              "host": ["{{base_url}}"],
              "path": ["cart"]
            }
          }
        },
        {
          "name": "Ajouter au panier",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart/add/{{produit_id}}?quantite=1",
              "host": ["{{base_url}}"],
              "path": ["cart", "add", "{{produit_id}}"],
              "query": [
                {
                  "key": "quantite",
                  "value": "1"
                }
              ]
            }
          }
        },
        {
          "name": "Retirer du panier",
          "request": {
            "method": "DELETE",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart/remove/{{produit_id}}",
              "host": ["{{base_url}}"],
              "path": ["cart", "remove", "{{produit_id}}"]
            }
          }
        },
        {
          "name": "Appliquer code promo",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart/applyPromo/PROMO2024",
              "host": ["{{base_url}}"],
              "path": ["cart", "applyPromo", "PROMO2024"]
            }
          }
        },
        {
          "name": "Retirer code promo",
          "request": {
            "method": "DELETE",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart/removePromo",
              "host": ["{{base_url}}"],
              "path": ["cart", "removePromo"]
            }
          }
        },
        {
          "name": "Vider le panier",
          "request": {
            "method": "DELETE",
            "header": [
              {
                "key": "Authorization",
                "value": "Bearer {{token}}"
              }
            ],
            "url": {
              "raw": "{{base_url}}/cart/clear",
              "host": ["{{base_url}}"],
              "path": ["cart", "clear"]
            }
          }
        }
      ]
    }
  ]
}
```

---

## 📊 Résumé des Endpoints

| Méthode | Endpoint | Description | Auth |
|---------|----------|-------------|------|
| GET | `/cart` | Voir mon panier | ✅ |
| POST | `/cart/add/{produitId}?quantite={n}` | Ajouter au panier | ✅ |
| DELETE | `/cart/remove/{produitId}` | Retirer du panier | ✅ |
| POST | `/cart/applyPromo/{code}` | Appliquer code promo | ✅ |
| DELETE | `/cart/removePromo` | Retirer code promo | ✅ |
| DELETE | `/cart/clear` | Vider le panier | ✅ |

**Note :** Tous les endpoints nécessitent le header `Authorization: Bearer {token}`

---

## ⚡ Raccourcis Postman

### Sauvegarder automatiquement le token

Dans l'onglet "Tests" de la requête Login :
```javascript
if (pm.response.code === 200) {
    pm.environment.set("token", pm.response.json().token);
    pm.environment.set("user_id", pm.response.json().id);
}
```

### Créer des tests automatiques

```javascript
pm.test("Status code is 200", () => {
    pm.response.to.have.status(200);
});

pm.test("Response has required fields", () => {
    var jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('id');
    pm.expect(jsonData).to.have.property('total');
});
```

---

## 🐛 Dépannage

### Erreur 401 Unauthorized
- Vérifier que le token est dans le header Authorization
- Vérifier que le token n'a pas expiré (24h)
- Se reconnecter pour obtenir un nouveau token

### Erreur 403 Forbidden
- Vérifier que vous êtes bien connecté
- Vérifier que le serveur est redémarré avec les dernières modifications

### Erreur 400 Bad Request
- "Produit non trouvé" : Vérifier que le produit existe
- "Code promo invalide" : Vérifier le code promo dans la base de données

### Pas de réponse
- Vérifier que le serveur tourne sur le port 9108
- Vérifier l'URL : `http://localhost:9108`

---

## 🎉 Conclusion

Vous avez maintenant tous les outils pour tester l'API Panier avec Postman !

**Ordre recommandé des tests :**
1. Login
2. Voir le panier (vide)
3. Ajouter des produits
4. Appliquer un code promo
5. Retirer des produits
6. Vider le panier

Bon test ! 🚀
