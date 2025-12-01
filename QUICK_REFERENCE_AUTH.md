# 🚀 Référence Rapide - Authentification

## 📊 Résumé des Données

### Formulaire d'Inscription

| Champ | Type | Requis | Format/Validation |
|-------|------|--------|-------------------|
| nom | string | ✅ | Min 2 caractères |
| prenom | string | ✅ | Min 2 caractères |
| email | string | ✅ | Format email valide |
| password | string | ✅ | Min 8 caractères |
| numTel | string | ✅ | 10 chiffres (ex: 0612345678) |
| dateNaissance | date | ✅ | Format YYYY-MM-DD |

**Rôle par défaut:** USER

---

### Formulaire de Connexion

| Champ | Type | Requis |
|-------|------|--------|
| email | string | ✅ |
| password | string | ✅ |

---

## 🔗 Endpoints

### Inscription
```
POST http://localhost:9104/api/auth/register
Content-Type: application/json

Body:
{
  "nom": "Dupont",
  "prenom": "Marie",
  "email": "marie@example.com",
  "password": "MotDePasse123",
  "numTel": "0612345678",
  "dateNaissance": "1995-03-20"
}

Réponse (200):
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "marie@example.com",
  "nom": "Dupont",
  "prenom": "Marie",
  "role": "USER"
}
```

### Connexion
```
POST http://localhost:9104/api/auth/login
Content-Type: application/json

Body:
{
  "email": "marie@example.com",
  "password": "MotDePasse123"
}

Réponse (200):
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "marie@example.com",
  "nom": "Dupont",
  "prenom": "Marie",
  "role": "USER"
}
```

---

## 💾 Stockage Local

Après inscription/connexion, sauvegarder :

```javascript
localStorage.setItem('token', response.token);
localStorage.setItem('user', JSON.stringify({
  email: response.email,
  nom: response.nom,
  prenom: response.prenom,
  role: response.role
}));
```

---

## 🔐 Utilisation du Token

Pour toutes les requêtes protégées :

```javascript
headers: {
  'Authorization': `Bearer ${localStorage.getItem('token')}`,
  'Content-Type': 'application/json'
}
```

---

## ⚡ Code Minimal - JavaScript

### Inscription
```javascript
async function register(formData) {
  const response = await fetch('http://localhost:9104/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(formData)
  });
  
  if (!response.ok) throw new Error(await response.text());
  
  const data = await response.json();
  localStorage.setItem('token', data.token);
  localStorage.setItem('user', JSON.stringify(data));
  return data;
}
```

### Connexion
```javascript
async function login(email, password) {
  const response = await fetch('http://localhost:9104/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password })
  });
  
  if (!response.ok) throw new Error('Email ou mot de passe incorrect');
  
  const data = await response.json();
  localStorage.setItem('token', data.token);
  localStorage.setItem('user', JSON.stringify(data));
  return data;
}
```

### Déconnexion
```javascript
function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  window.location.href = '/login';
}
```

### Vérifier l'authentification
```javascript
function isAuthenticated() {
  return !!localStorage.getItem('token');
}
```

---

## 🎯 HTML Minimal

### Formulaire d'Inscription
```html
<form id="registerForm">
  <input type="text" name="nom" placeholder="Nom" required>
  <input type="text" name="prenom" placeholder="Prénom" required>
  <input type="email" name="email" placeholder="Email" required>
  <input type="password" name="password" placeholder="Mot de passe" required>
  <input type="tel" name="numTel" placeholder="Téléphone" required>
  <input type="date" name="dateNaissance" required>
  <button type="submit">S'inscrire</button>
</form>

<script>
document.getElementById('registerForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  const formData = {
    nom: e.target.nom.value,
    prenom: e.target.prenom.value,
    email: e.target.email.value,
    password: e.target.password.value,
    numTel: e.target.numTel.value,
    dateNaissance: e.target.dateNaissance.value
  };
  
  try {
    await register(formData);
    window.location.href = '/home';
  } catch (error) {
    alert(error.message);
  }
});
</script>
```

### Formulaire de Connexion
```html
<form id="loginForm">
  <input type="email" name="email" placeholder="Email" required>
  <input type="password" name="password" placeholder="Mot de passe" required>
  <button type="submit">Se connecter</button>
</form>

<script>
document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  
  try {
    await login(e.target.email.value, e.target.password.value);
    window.location.href = '/home';
  } catch (error) {
    alert(error.message);
  }
});
</script>
```

---

## 🎨 CSS Minimal

```css
form {
  max-width: 400px;
  margin: 50px auto;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
}

input {
  width: 100%;
  padding: 10px;
  margin: 10px 0;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

button {
  width: 100%;
  padding: 12px;
  background: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

button:hover {
  background: #45a049;
}
```

---

## ❌ Gestion des Erreurs

| Code | Message | Action |
|------|---------|--------|
| 400 | "Email déjà utilisé" | Demander un autre email |
| 401 | "Email ou mot de passe incorrect" | Vérifier les identifiants |
| 500 | Erreur serveur | Réessayer plus tard |

---

## 🔄 Flux d'Authentification

```
1. Utilisateur remplit le formulaire
   ↓
2. Validation côté client
   ↓
3. Envoi POST à /api/auth/register ou /api/auth/login
   ↓
4. Réception du token JWT
   ↓
5. Sauvegarde dans localStorage
   ↓
6. Redirection vers la page d'accueil
   ↓
7. Ajout du token dans les headers des requêtes suivantes
```

---

## 🛡️ Sécurité

✅ **À faire:**
- Utiliser HTTPS en production
- Valider les données côté client ET serveur
- Ne jamais stocker le mot de passe en clair
- Expirer le token après 24h
- Déconnecter l'utilisateur si le token est invalide

❌ **À ne pas faire:**
- Stocker le mot de passe dans localStorage
- Envoyer le token dans l'URL
- Partager le token entre utilisateurs

---

## 📞 Test avec cURL

### Inscription
```bash
curl -X POST http://localhost:9104/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nom": "Dupont",
    "prenom": "Marie",
    "email": "marie@example.com",
    "password": "MotDePasse123",
    "numTel": "0612345678",
    "dateNaissance": "1995-03-20"
  }'
```

### Connexion
```bash
curl -X POST http://localhost:9104/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "marie@example.com",
    "password": "MotDePasse123"
  }'
```

### Requête protégée
```bash
curl -X GET http://localhost:9104/api/produits \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

---

## 📋 Checklist Rapide

- [ ] Créer formulaire inscription (6 champs)
- [ ] Créer formulaire connexion (2 champs)
- [ ] Appel API POST /api/auth/register
- [ ] Appel API POST /api/auth/login
- [ ] Sauvegarder token dans localStorage
- [ ] Ajouter token dans headers (Authorization: Bearer ...)
- [ ] Bouton déconnexion
- [ ] Redirection si non authentifié
- [ ] Affichage des erreurs
- [ ] Style CSS

---

## 🎓 Informations Utilisateur

Après connexion, récupérer les infos :

```javascript
const user = JSON.parse(localStorage.getItem('user'));
console.log(user.nom);      // "Dupont"
console.log(user.prenom);   // "Marie"
console.log(user.email);    // "marie@example.com"
console.log(user.role);     // "USER" ou "ADMIN"
```

Afficher dans l'interface :
```javascript
document.getElementById('userName').textContent = `${user.prenom} ${user.nom}`;
```

---

## 🔍 Vérification du Rôle

```javascript
function isAdmin() {
  const user = JSON.parse(localStorage.getItem('user'));
  return user && user.role === 'ADMIN';
}

// Afficher/masquer des éléments selon le rôle
if (isAdmin()) {
  document.getElementById('adminPanel').style.display = 'block';
}
```
