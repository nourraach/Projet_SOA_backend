# API d'Authentification

## Endpoints disponibles

### 1. Inscription (Register)

**URL:** `POST /api/auth/register`

**Description:** Permet à un nouvel utilisateur de s'inscrire. Par défaut, l'utilisateur aura le rôle USER.

**Body (JSON):**
```json
{
  "nom": "Dupont",
  "prenom": "Jean",
  "email": "jean.dupont@example.com",
  "password": "motdepasse123",
  "numTel": "0612345678",
  "dateNaissance": "1990-05-15"
}
```

**Réponse (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "jean.dupont@example.com",
  "nom": "Dupont",
  "prenom": "Jean",
  "role": "USER"
}
```

**Erreurs possibles:**
- 400 BAD REQUEST: "Email déjà utilisé"

---

### 2. Connexion (Login)

**URL:** `POST /api/auth/login`

**Description:** Permet à un utilisateur existant de se connecter.

**Body (JSON):**
```json
{
  "email": "jean.dupont@example.com",
  "password": "motdepasse123"
}
```

**Réponse (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "jean.dupont@example.com",
  "nom": "Dupont",
  "prenom": "Jean",
  "role": "USER"
}
```

**Erreurs possibles:**
- 401 UNAUTHORIZED: "Email ou mot de passe incorrect"

---

## Utilisation du Token JWT

Après l'inscription ou la connexion, vous recevez un token JWT. Ce token doit être inclus dans l'en-tête `Authorization` de toutes les requêtes protégées :

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Exemple avec curl:**
```bash
curl -X GET http://localhost:9104/api/produits \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Exemple avec JavaScript (fetch):**
```javascript
fetch('http://localhost:9104/api/produits', {
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
```

---

## Modèle User

Le modèle User contient les champs suivants :

- `id` (Long) - Généré automatiquement
- `nom` (String) - Nom de famille
- `prenom` (String) - Prénom
- `email` (String) - Email unique (utilisé pour la connexion)
- `password` (String) - Mot de passe hashé
- `numTel` (String) - Numéro de téléphone
- `dateNaissance` (LocalDate) - Date de naissance
- `role` (Role) - Rôle de l'utilisateur (USER ou ADMIN)

---

## Rôles

- **USER** : Rôle par défaut attribué lors de l'inscription
- **ADMIN** : Rôle administrateur (doit être attribué manuellement en base de données)

---

## Configuration

Le token JWT expire après 24 heures (86400000 ms). Vous pouvez modifier cette durée dans `application.properties` :

```properties
jwt.expiration=86400000
```

---

## Sécurité

- Les mots de passe sont hashés avec BCrypt
- Les endpoints `/api/auth/**` sont publics
- Tous les autres endpoints nécessitent une authentification JWT
- Le token doit être envoyé dans l'en-tête Authorization avec le préfixe "Bearer "
