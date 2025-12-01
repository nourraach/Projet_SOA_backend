# 📚 API CRUD Utilisateurs - Documentation Complète

## 🎯 Vue d'ensemble

L'API utilisateurs offre deux niveaux d'accès :
- **Utilisateur connecté** : Peut consulter et modifier son propre profil
- **Admin** : Peut gérer tous les utilisateurs (CRUD complet)

---

## 👤 Endpoints Utilisateur (Authentifié)

### 1. Obtenir son profil

**Requête :**
```
GET http://localhost:9107/api/users/me
Authorization: Bearer {token}
```

**Réponse (200 OK) :**
```json
{
  "id": 2,
  "nom": "Dupont",
  "prenom": "Marie",
  "email": "marie@example.com",
  "numTel": "0612345678",
  "dateNaissance": "1995-03-20",
  "role": "USER"
}
```

---

### 2. Mettre à jour son profil

**Requête :**
```
PUT http://localhost:9107/api/users/me
Authorization: Bearer {token}
Content-Type: application/json
```

**Body :**
```json
{
  "nom": "Nouveau Nom",
  "prenom": "Nouveau Prénom",
  "email": "nouveau.email@example.com",
  "password": "NouveauMotDePasse123",
  "numTel": "0698765432",
  "dateNaissance": "1995-03-20"
}
```

**Notes :**
- Tous les champs sont optionnels
- Le mot de passe sera automatiquement hashé
- L'email doit être unique
- Le rôle ne peut pas être modifié par l'utilisateur lui-même

**Réponse (200 OK) :**
```json
{
  "id": 2,
  "nom": "Nouveau Nom",
  "prenom": "Nouveau Prénom",
  "email": "nouveau.email@example.com",
  "numTel": "0698765432",
  "dateNaissance": "1995-03-20",
  "role": "USER"
}
```

---

## 👑 Endpoints Admin (ADMIN uniquement)

### 1. Obtenir tous les utilisateurs

**Requête :**
```
GET http://localhost:9107/api/users
Authorization: Bearer {admin_token}
```

**Réponse (200 OK) :**
```json
[
  {
    "id": 1,
    "nom": "Admin",
    "prenom": "Super",
    "email": "admin@example.com",
    "numTel": "0612345678",
    "dateNaissance": "1990-01-01",
    "role": "ADMIN"
  },
  {
    "id": 2,
    "nom": "Dupont",
    "prenom": "Marie",
    "email": "marie@example.com",
    "numTel": "0698765432",
    "dateNaissance": "1995-03-20",
    "role": "USER"
  }
]
```

---

### 2. Obtenir un utilisateur par ID

**Requête :**
```
GET http://localhost:9107/api/users/5
Authorization: Bearer {admin_token}
```

**Réponse (200 OK) :**
```json
{
  "id": 5,
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean@example.com",
  "numTel": "0612345678",
  "dateNaissance": "1990-05-15",
  "role": "USER"
}
```

**Erreur (404 NOT FOUND) :**
```
"Utilisateur non trouvé avec l'ID: 5"
```

---

### 3. Créer un utilisateur

**Requête :**
```
POST http://localhost:9107/api/users
Authorization: Bearer {admin_token}
Content-Type: application/json
```

**Body :**
```json
{
  "nom": "Martin",
  "prenom": "Sophie",
  "email": "sophie.martin@example.com",
  "password": "MotDePasse123",
  "numTel": "0612345678",
  "dateNaissance": "1992-08-10",
  "role": "USER"
}
```

**Notes :**
- Le mot de passe sera automatiquement hashé
- Si le rôle n'est pas spécifié, il sera défini sur USER par défaut
- L'email doit être unique

**Réponse (201 CREATED) :**
```json
{
  "id": 6,
  "nom": "Martin",
  "prenom": "Sophie",
  "email": "sophie.martin@example.com",
  "numTel": "0612345678",
  "dateNaissance": "1992-08-10",
  "role": "USER"
}
```

**Erreur (400 BAD REQUEST) :**
```
"Email déjà utilisé"
```

---

### 4. Mettre à jour un utilisateur

**Requête :**
```
PUT http://localhost:9107/api/users/6
Authorization: Bearer {admin_token}
Content-Type: application/json
```

**Body :**
```json
{
  "nom": "Martin-Dubois",
  "prenom": "Sophie",
  "email": "sophie.martin@example.com",
  "numTel": "0698765432",
  "dateNaissance": "1992-08-10",
  "role": "ADMIN"
}
```

**Notes :**
- Tous les champs sont optionnels
- L'admin peut modifier le rôle d'un utilisateur
- Si le mot de passe est fourni, il sera hashé

**Réponse (200 OK) :**
```json
{
  "id": 6,
  "nom": "Martin-Dubois",
  "prenom": "Sophie",
  "email": "sophie.martin@example.com",
  "numTel": "0698765432",
  "dateNaissance": "1992-08-10",
  "role": "ADMIN"
}
```

---

### 5. Supprimer un utilisateur

**Requête :**
```
DELETE http://localhost:9107/api/users/6
Authorization: Bearer {admin_token}
```

**Réponse (200 OK) :**
```
"Utilisateur supprimé avec succès"
```

**Erreur (404 NOT FOUND) :**
```
"Utilisateur non trouvé avec l'ID: 6"
```

---

### 6. Compter les utilisateurs

**Requête :**
```
GET http://localhost:9107/api/users/count
Authorization: Bearer {admin_token}
```

**Réponse (200 OK) :**
```json
15
```

---

### 7. Obtenir les utilisateurs par rôle

**Requête :**
```
GET http://localhost:9107/api/users/role/USER
Authorization: Bearer {admin_token}
```

ou

```
GET http://localhost:9107/api/users/role/ADMIN
Authorization: Bearer {admin_token}
```

**Réponse (200 OK) :**
```json
[
  {
    "id": 2,
    "nom": "Dupont",
    "prenom": "Marie",
    "email": "marie@example.com",
    "role": "USER"
  },
  {
    "id": 3,
    "nom": "Martin",
    "prenom": "Jean",
    "email": "jean@example.com",
    "role": "USER"
  }
]
```

---

## 🔐 Sécurité et Autorisations

### Endpoints Publics
- Aucun endpoint utilisateur n'est public
- Utilisez `/api/auth/register` pour créer un compte

### Endpoints Authentifiés (USER)
- `GET /api/users/me` - Voir son profil
- `PUT /api/users/me` - Modifier son profil

### Endpoints Admin (ADMIN uniquement)
- `GET /api/users` - Liste tous les utilisateurs
- `GET /api/users/{id}` - Voir un utilisateur
- `POST /api/users` - Créer un utilisateur
- `PUT /api/users/{id}` - Modifier un utilisateur
- `DELETE /api/users/{id}` - Supprimer un utilisateur
- `GET /api/users/count` - Compter les utilisateurs
- `GET /api/users/role/{role}` - Filtrer par rôle

---

## 🧪 Tests Postman

### Configuration de l'environnement

Variables à créer :
- `base_url` : `http://localhost:9107`
- `token` : (sera rempli après login)
- `admin_token` : (token d'un utilisateur ADMIN)

---

### Scénario 1 : Utilisateur normal

#### 1. Connexion
```
POST {{base_url}}/api/auth/login
Content-Type: application/json

{
  "email": "marie@example.com",
  "password": "MotDePasse123"
}
```

#### 2. Voir son profil
```
GET {{base_url}}/api/users/me
Authorization: Bearer {{token}}
```

#### 3. Modifier son profil
```
PUT {{base_url}}/api/users/me
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "nom": "Nouveau Nom",
  "numTel": "0698765432"
}
```

#### 4. Essayer d'accéder à la liste (devrait échouer)
```
GET {{base_url}}/api/users
Authorization: Bearer {{token}}
```
→ **403 Forbidden** (normal, pas admin)

---

### Scénario 2 : Administrateur

#### 1. Connexion Admin
```
POST {{base_url}}/api/auth/login
Content-Type: application/json

{
  "email": "admin@example.com",
  "password": "AdminPassword123"
}
```

#### 2. Voir tous les utilisateurs
```
GET {{base_url}}/api/users
Authorization: Bearer {{admin_token}}
```

#### 3. Créer un utilisateur
```
POST {{base_url}}/api/users
Authorization: Bearer {{admin_token}}
Content-Type: application/json

{
  "nom": "Test",
  "prenom": "User",
  "email": "test@example.com",
  "password": "Test123",
  "numTel": "0612345678",
  "dateNaissance": "1995-01-01",
  "role": "USER"
}
```

#### 4. Modifier un utilisateur
```
PUT {{base_url}}/api/users/2
Authorization: Bearer {{admin_token}}
Content-Type: application/json

{
  "role": "ADMIN"
}
```

#### 5. Supprimer un utilisateur
```
DELETE {{base_url}}/api/users/5
Authorization: Bearer {{admin_token}}
```

---

## 💻 Exemples Frontend

### JavaScript / Fetch

```javascript
// Voir son profil
async function getMyProfile() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:9107/api/users/me', {
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  return await response.json();
}

// Modifier son profil
async function updateMyProfile(userData) {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:9107/api/users/me', {
    method: 'PUT',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(userData)
  });
  return await response.json();
}

// ADMIN - Obtenir tous les utilisateurs
async function getAllUsers() {
  const token = localStorage.getItem('token');
  const response = await fetch('http://localhost:9107/api/users', {
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  return await response.json();
}

// ADMIN - Supprimer un utilisateur
async function deleteUser(userId) {
  const token = localStorage.getItem('token');
  const response = await fetch(`http://localhost:9107/api/users/${userId}`, {
    method: 'DELETE',
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  return await response.text();
}
```

---

### React

```jsx
// userService.js
import axios from 'axios';

const API_URL = 'http://localhost:9107/api/users';

class UserService {
  getMyProfile() {
    return axios.get(`${API_URL}/me`);
  }

  updateMyProfile(userData) {
    return axios.put(`${API_URL}/me`, userData);
  }

  // ADMIN
  getAllUsers() {
    return axios.get(API_URL);
  }

  getUserById(id) {
    return axios.get(`${API_URL}/${id}`);
  }

  createUser(userData) {
    return axios.post(API_URL, userData);
  }

  updateUser(id, userData) {
    return axios.put(`${API_URL}/${id}`, userData);
  }

  deleteUser(id) {
    return axios.delete(`${API_URL}/${id}`);
  }

  getUsersByRole(role) {
    return axios.get(`${API_URL}/role/${role}`);
  }
}

export default new UserService();
```

---

## 📊 Récapitulatif des Endpoints

| Méthode | Endpoint | Accès | Description |
|---------|----------|-------|-------------|
| GET | `/api/users/me` | USER | Voir son profil |
| PUT | `/api/users/me` | USER | Modifier son profil |
| GET | `/api/users` | ADMIN | Liste tous les utilisateurs |
| GET | `/api/users/{id}` | ADMIN | Voir un utilisateur |
| POST | `/api/users` | ADMIN | Créer un utilisateur |
| PUT | `/api/users/{id}` | ADMIN | Modifier un utilisateur |
| DELETE | `/api/users/{id}` | ADMIN | Supprimer un utilisateur |
| GET | `/api/users/count` | ADMIN | Compter les utilisateurs |
| GET | `/api/users/role/{role}` | ADMIN | Filtrer par rôle |

---

## ⚠️ Notes Importantes

1. **Mot de passe** : Toujours hashé automatiquement avec BCrypt
2. **Email unique** : Vérifié lors de la création et modification
3. **Rôle par défaut** : USER si non spécifié
4. **Sécurité** : Les endpoints admin nécessitent le rôle ADMIN
5. **Token JWT** : Doit être inclus dans toutes les requêtes

---

## 🐛 Gestion des Erreurs

| Code | Message | Cause |
|------|---------|-------|
| 400 | "Email déjà utilisé" | Email existe déjà |
| 401 | Unauthorized | Token manquant ou invalide |
| 403 | Forbidden | Pas les droits (besoin ADMIN) |
| 404 | "Utilisateur non trouvé avec l'ID: X" | ID inexistant |

---

## 🎉 Fonctionnalités

✅ CRUD complet pour les utilisateurs  
✅ Gestion des rôles (USER/ADMIN)  
✅ Modification de profil par l'utilisateur  
✅ Gestion complète par les admins  
✅ Sécurité avec Spring Security  
✅ Validation des emails uniques  
✅ Hashage automatique des mots de passe  
✅ Filtrage par rôle  
✅ Comptage des utilisateurs
