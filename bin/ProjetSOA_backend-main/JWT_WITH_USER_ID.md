# ✅ JWT avec ID Utilisateur - Modifications Appliquées

## 🎯 Objectif

Inclure l'ID utilisateur dans le token JWT et dans la réponse d'authentification pour faciliter l'utilisation des API.

---

## 🔧 Modifications Effectuées

### 1. JwtUtil.java - Ajout de l'ID dans le token

**Ajout de la méthode `extractUserId` :**
```java
public Long extractUserId(String token) {
    return extractClaim(token, claims -> claims.get("userId", Long.class));
}
```

**Modification de `generateToken` pour inclure l'ID :**
```java
public String generateToken(UserDetails userDetails) {
    Map<String, Object> claims = new HashMap<>();
    // Ajouter l'ID utilisateur dans les claims
    if (userDetails instanceof com.project.api.model.User) {
        com.project.api.model.User user = (com.project.api.model.User) userDetails;
        claims.put("userId", user.getId());
    }
    return createToken(claims, userDetails.getUsername());
}
```

---

### 2. AuthResponse.java - Ajout du champ ID

**Avant :**
```java
public class AuthResponse {
    private String token;
    private String email;
    private String nom;
    private String prenom;
    private Role role;
}
```

**Après :**
```java
public class AuthResponse {
    private String token;
    private Long id;        // ✅ Nouveau champ
    private String email;
    private String nom;
    private String prenom;
    private Role role;
}
```

---

### 3. AuthService.java - Retour de l'ID dans la réponse

**Modification des méthodes `register` et `login` :**
```java
// Avant
return new AuthResponse(token, user.getEmail(), user.getNom(), user.getPrenom(), user.getRole());

// Après
return new AuthResponse(token, user.getId(), user.getEmail(), user.getNom(), user.getPrenom(), user.getRole());
```

---

## 📊 Nouvelle Réponse d'Authentification

### Inscription et Connexion

**Requête :**
```
POST http://localhost:9106/api/auth/login
Content-Type: application/json

{
  "email": "abir@example.com",
  "password": "votre_mot_de_passe"
}
```

**Réponse (200 OK) :**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJ1c2VySWQiOjIsInN1YiI6ImFiaXJAZXhhbXBsZS5jb20iLCJpYXQiOjE3NjQxODExOTAsImV4cCI6MTc2NDI2NzU5MH0...",
  "id": 2,                           // ✅ ID utilisateur maintenant inclus
  "email": "abir@example.com",
  "nom": "Nom",
  "prenom": "Prenom",
  "role": "USER"
}
```

---

## 🧪 Test avec Postman

### Étape 1 : Connexion

```
POST http://localhost:9106/api/auth/login
Content-Type: application/json

{
  "email": "abir@example.com",
  "password": "votre_mot_de_passe"
}
```

**Sauvegarder automatiquement le token ET l'ID (onglet Tests) :**
```javascript
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("token", jsonData.token);
    pm.environment.set("user_id", jsonData.id);  // ✅ Sauvegarder l'ID
    console.log("Token sauvegardé:", jsonData.token);
    console.log("User ID sauvegardé:", jsonData.id);
}
```

---

### Étape 2 : Utiliser l'ID dans les requêtes

Maintenant vous pouvez utiliser `{{user_id}}` dans vos URLs Postman :

**Ajouter aux favoris :**
```
POST http://localhost:9106/api/favoris/user/{{user_id}}/produit/1
Authorization: Bearer {{token}}
```

**Voir les favoris :**
```
GET http://localhost:9106/api/favoris/user/{{user_id}}
Authorization: Bearer {{token}}
```

**Panier :**
```
GET http://localhost:9106/cart/{{user_id}}
Authorization: Bearer {{token}}
```

---

## 🔍 Contenu du Token JWT

Le token JWT contient maintenant :

```json
{
  "userId": 2,                           // ✅ ID utilisateur
  "sub": "abir@example.com",            // Email (subject)
  "iat": 1764181190,                    // Date de création
  "exp": 1764267590                     // Date d'expiration
}
```

Vous pouvez décoder le token sur [jwt.io](https://jwt.io) pour voir son contenu.

---

## 💻 Utilisation Frontend

### JavaScript / Fetch

```javascript
// Connexion
const response = await fetch('http://localhost:9106/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email, password })
});

const data = await response.json();

// Sauvegarder le token ET l'ID
localStorage.setItem('token', data.token);
localStorage.setItem('userId', data.id);  // ✅ Sauvegarder l'ID

// Utiliser l'ID dans les requêtes
const userId = localStorage.getItem('userId');
const favorisResponse = await fetch(`http://localhost:9106/api/favoris/user/${userId}`, {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('token')}`
  }
});
```

---

### React

```jsx
// authService.js
async login(email, password) {
  const response = await axios.post(`${API_URL}/login`, { email, password });
  
  if (response.data.token) {
    localStorage.setItem('token', response.data.token);
    localStorage.setItem('userId', response.data.id);  // ✅ Sauvegarder l'ID
    localStorage.setItem('user', JSON.stringify(response.data));
  }
  
  return response.data;
}

getUserId() {
  return localStorage.getItem('userId');
}

// Utilisation dans un composant
const userId = authService.getUserId();
const response = await axios.get(`/api/favoris/user/${userId}`);
```

---

### Angular

```typescript
// auth.service.ts
login(email: string, password: string): Observable<AuthResponse> {
  return this.http.post<AuthResponse>(`${this.apiUrl}/login`, { email, password })
    .pipe(
      tap(response => {
        localStorage.setItem('token', response.token);
        localStorage.setItem('userId', response.id.toString());  // ✅ Sauvegarder l'ID
        localStorage.setItem('user', JSON.stringify(response));
      })
    );
}

getUserId(): number {
  return parseInt(localStorage.getItem('userId') || '0');
}
```

---

## 📝 Avantages

✅ **Plus besoin de faire une requête supplémentaire** pour récupérer l'ID utilisateur  
✅ **L'ID est disponible immédiatement** après la connexion  
✅ **L'ID est aussi dans le token JWT** pour une validation côté serveur  
✅ **Simplifie le code frontend** - pas besoin de parser le token  
✅ **Meilleure expérience développeur** - tout est dans la réponse d'authentification

---

## 🔄 Migration

Si vous avez déjà des utilisateurs connectés avec l'ancien token :

1. **Ils devront se reconnecter** pour obtenir un nouveau token avec l'ID
2. Ou vous pouvez ajouter une vérification dans le code pour gérer les deux cas :

```javascript
// Frontend - Gestion de la migration
let userId = localStorage.getItem('userId');

if (!userId) {
  // Ancien token sans ID - forcer la reconnexion
  // ou faire une requête à /api/users/me
  const response = await fetch('/api/users/me', {
    headers: { 'Authorization': `Bearer ${token}` }
  });
  const user = await response.json();
  userId = user.id;
  localStorage.setItem('userId', userId);
}
```

---

## ✅ Checklist

- [x] JwtUtil modifié pour inclure l'ID dans le token
- [x] JwtUtil avec méthode `extractUserId` pour extraire l'ID
- [x] AuthResponse modifié pour inclure le champ `id`
- [x] AuthService mis à jour pour retourner l'ID
- [x] Compilation réussie
- [x] Documentation mise à jour

---

## 🧪 Test Complet

### 1. Déconnectez-vous et reconnectez-vous

Pour obtenir un nouveau token avec l'ID :

```
POST http://localhost:9106/api/auth/login
Content-Type: application/json

{
  "email": "abir@example.com",
  "password": "votre_mot_de_passe"
}
```

### 2. Vérifiez la réponse

Vous devriez voir :
```json
{
  "token": "...",
  "id": 2,           // ✅ L'ID est maintenant présent
  "email": "...",
  "nom": "...",
  "prenom": "...",
  "role": "USER"
}
```

### 3. Utilisez l'ID directement

```
POST http://localhost:9106/api/favoris/user/2/produit/1
Authorization: Bearer {nouveau_token}
```

**Résultat attendu :** ✅ 200 OK (plus de 403 Forbidden)

---

## 🎉 Résultat

Vous pouvez maintenant utiliser l'ID utilisateur directement depuis la réponse de connexion, sans avoir besoin de faire une requête supplémentaire à `/api/users/me` !
