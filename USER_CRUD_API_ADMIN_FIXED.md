# ✅ API CRUD Utilisateurs - Endpoints Admin Ajoutés

## 🔧 Problème Résolu

L'utilisateur admin recevait une erreur **403 Forbidden** lors de l'accès à `/api/users` car les endpoints CRUD pour la gestion des utilisateurs n'existaient pas.

## 📝 Modifications Apportées

### 1. UserController.java - Endpoints Admin Ajoutés

Ajout de 4 nouveaux endpoints réservés aux administrateurs :

#### GET /api/users
- **Rôle requis**: ADMIN
- **Description**: Liste tous les utilisateurs
- **Réponse**: Tableau d'utilisateurs (sans mots de passe)

#### POST /api/users
- **Rôle requis**: ADMIN
- **Description**: Créer un nouvel utilisateur
- **Body**: 
```json
{
  "nom": "string",
  "prenom": "string",
  "email": "string",
  "password": "string",
  "role": "USER|ADMIN"
}
```

#### PUT /api/users/{id}/admin
- **Rôle requis**: ADMIN
- **Description**: Mettre à jour n'importe quel utilisateur
- **Body**: Objet User complet

#### DELETE /api/users/{id}
- **Rôle requis**: ADMIN
- **Description**: Supprimer un utilisateur

### 2. Sécurité avec @PreAuthorize

Tous les endpoints admin utilisent `@PreAuthorize("hasRole('ADMIN')")` pour garantir que seuls les administrateurs peuvent y accéder.

### 3. Distinction avec les Endpoints Utilisateur

Les endpoints existants restent inchangés :
- `GET /api/users/me` - Profil de l'utilisateur connecté
- `PUT /api/users/{id}` - Modifier son propre profil uniquement
- `PUT /api/users/{id}/password` - Changer son propre mot de passe

## 🧪 Tests

Utilisez le fichier `USER_CRUD_TEST.http` pour tester tous les endpoints.

### Test Rapide dans la Console Angular

```javascript
// 1. Récupérer le token admin
const token = localStorage.getItem('token');

// 2. Lister tous les utilisateurs
fetch('http://localhost:9104/api/users', {
  headers: { 'Authorization': `Bearer ${token}` }
})
.then(r => r.json())
.then(data => console.log('✅ Utilisateurs:', data))
.catch(err => console.error('❌ Erreur:', err));
```

## 🔑 Points Importants

1. **Autorités Spring Security**: Le modèle User retourne `ROLE_ADMIN` dans `getAuthorities()`, donc on utilise `hasRole('ADMIN')` (pas `hasAuthority('ADMIN')`)

2. **Mots de passe**: Tous les endpoints suppriment le mot de passe avant de retourner les données utilisateur

3. **Validation**: Le UserService valide déjà les emails uniques et encode les mots de passe

4. **CORS**: Le contrôleur a déjà `@CrossOrigin` configuré pour Angular

## 📊 Résumé des Endpoints

| Méthode | Endpoint | Rôle | Description |
|---------|----------|------|-------------|
| GET | /api/users | ADMIN | Liste tous les utilisateurs |
| POST | /api/users | ADMIN | Créer un utilisateur |
| PUT | /api/users/{id}/admin | ADMIN | Modifier n'importe quel utilisateur |
| DELETE | /api/users/{id} | ADMIN | Supprimer un utilisateur |
| GET | /api/users/me | USER/ADMIN | Profil de l'utilisateur connecté |
| PUT | /api/users/{id} | USER/ADMIN | Modifier son propre profil |
| PUT | /api/users/{id}/password | USER/ADMIN | Changer son propre mot de passe |

## ✅ Statut

Le backend est maintenant prêt pour la gestion complète des utilisateurs par les administrateurs.
